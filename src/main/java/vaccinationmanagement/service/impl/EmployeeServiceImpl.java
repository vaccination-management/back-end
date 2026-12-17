package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.config.PasswordResetProperties;
import vaccinationmanagement.dto.request.CreateEmployeeRequest;
import vaccinationmanagement.dto.request.NhanVienRequest;
import vaccinationmanagement.dto.response.NhanVienResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VaiTro;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.mail.EmployeeAccountCreatedEvent;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.RoleNames;
import vaccinationmanagement.service.EmployeeService;
import vaccinationmanagement.service.support.AccountSoftDeleter;
import vaccinationmanagement.service.support.PasswordResetLinkIssuer;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private static final List<String> SORTABLE_FIELDS = List.of("maNhanVien", "hoTen", "cmnd");
    private static final String DUPLICATE_CMND = "CMND/CCCD đã được sử dụng";

    private final NhanVienRepository nhanVienRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final VaiTroRepository vaiTroRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountSoftDeleter accountSoftDeleter;
    private final PasswordResetLinkIssuer passwordResetLinkIssuer;
    private final PasswordResetProperties passwordResetProperties;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NhanVienResponse> searchEmployees(String keyword, String vaiTro,
                                                          TrangThaiTaiKhoan trangThai, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        return PageResponse.from(nhanVienRepository
                .searchEmployees(QuerySupport.toLikePattern(keyword), QuerySupport.toUpperCaseOrNull(vaiTro),
                        trangThai, pageable)
                .map(NhanVienResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public NhanVienResponse getEmployeeById(Long maNhanVien) {
        return NhanVienResponse.fromEntity(findEmployeeById(maNhanVien));
    }

    @Override
    @Transactional
    public NhanVienResponse createEmployee(CreateEmployeeRequest request) {
        String tenDangNhap = request.tenDangNhap().trim();
        String email = QuerySupport.blankToNull(request.email());
        if (email != null) {
            email = email.toLowerCase(Locale.ROOT);
        }
        if (taiKhoanRepository.existsByTenDangNhap(tenDangNhap)) {
            throw new ConflictException("Tên đăng nhập đã tồn tại");
        }
        if (email != null && taiKhoanRepository.existsByEmail(email)) {
            throw new ConflictException("Email đã được sử dụng");
        }
        if (nhanVienRepository.existsByCmnd(request.cmnd())) {
            throw new ConflictException(DUPLICATE_CMND);
        }
        VaiTro vaiTro = vaiTroRepository.findActiveRoleById(request.maVaiTro())
                .orElseThrow(() -> new ResourceNotFoundException("vai trò", request.maVaiTro()));
        if (RoleNames.NGUOI_DUNG.equals(vaiTro.getTenVaiTro())) {
            throw new BadRequestException("Vai trò " + RoleNames.NGUOI_DUNG + " dành cho khách hàng, không gán cho nhân viên");
        }

        TaiKhoan taiKhoan = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTro)
                .tenDangNhap(tenDangNhap)
                .email(email)
                .matKhau(passwordEncoder.encode(request.matKhau()))
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());

        NhanVien nhanVien = nhanVienRepository.save(NhanVien.builder()
                .taiKhoan(taiKhoan)
                .hoTen(request.hoTen().trim())
                .cmnd(request.cmnd())
                .diaChi(request.diaChi().trim())
                .moTa(QuerySupport.blankToNull(request.moTa()))
                .build());

        if (email != null) {
            sendChangePasswordEmail(nhanVien, vaiTro);
        }
        return NhanVienResponse.fromEntity(nhanVien);
    }

    @Override
    @Transactional
    public NhanVienResponse updateEmployee(Long maNhanVien, NhanVienRequest request) {
        NhanVien nhanVien = findEmployeeById(maNhanVien);
        if (nhanVienRepository.existsByCmndAndMaNhanVienNot(request.cmnd(), maNhanVien)) {
            throw new ConflictException(DUPLICATE_CMND);
        }
        nhanVien.setHoTen(request.hoTen().trim());
        nhanVien.setCmnd(request.cmnd());
        nhanVien.setDiaChi(request.diaChi().trim());
        nhanVien.setMoTa(QuerySupport.blankToNull(request.moTa()));
        return NhanVienResponse.fromEntity(nhanVien);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long maNhanVien, Long currentAccountId) {
        NhanVien nhanVien = findEmployeeById(maNhanVien);
        if (nhanVien.getTaiKhoan().getMaTaiKhoan().equals(currentAccountId)) {
            throw new BadRequestException("Không thể xóa hồ sơ nhân viên của chính mình");
        }
        LocalDateTime thoiGianXoa = LocalDateTime.now();
        nhanVien.setThoiGianXoa(thoiGianXoa);
        accountSoftDeleter.softDeleteAccount(nhanVien.getTaiKhoan(), thoiGianXoa);
    }

    private void sendChangePasswordEmail(NhanVien nhanVien, VaiTro vaiTro) {
        TaiKhoan taiKhoan = nhanVien.getTaiKhoan();
        Duration validity = passwordResetProperties.accountSetupExpiration();
        String changePasswordLink = passwordResetLinkIssuer.issuePasswordResetLink(taiKhoan, validity);
        eventPublisher.publishEvent(new EmployeeAccountCreatedEvent(
                taiKhoan.getEmail(),
                nhanVien.getHoTen(),
                taiKhoan.getTenDangNhap(),
                vaiTro.getMoTa() != null ? vaiTro.getMoTa() : vaiTro.getTenVaiTro(),
                changePasswordLink,
                validity));
    }

    private NhanVien findEmployeeById(Long maNhanVien) {
        return nhanVienRepository.findActiveEmployeeById(maNhanVien)
                .orElseThrow(() -> new ResourceNotFoundException("nhân viên", maNhanVien));
    }
}
