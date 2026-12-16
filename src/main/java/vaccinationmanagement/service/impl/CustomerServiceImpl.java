package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.config.PasswordResetProperties;
import vaccinationmanagement.dto.request.CreateCustomerAccountRequest;
import vaccinationmanagement.dto.request.NguoiDungRequest;
import vaccinationmanagement.dto.response.NguoiDungResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VaiTro;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.mail.CustomerAccountCreatedEvent;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.PasswordResetTokenRepository;
import vaccinationmanagement.repository.RefreshTokenRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.RoleNames;
import vaccinationmanagement.security.SecureTokenGenerator;
import vaccinationmanagement.service.CustomerService;
import vaccinationmanagement.service.support.PasswordResetLinkIssuer;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private static final List<String> SORTABLE_FIELDS = List.of("maNguoiDung", "hoTen", "ngaySinh");
    private static final String DUPLICATE_PHONE = "Số điện thoại đã được sử dụng";

    private final NguoiDungRepository nguoiDungRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final VaiTroRepository vaiTroRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureTokenGenerator tokenGenerator;
    private final PasswordResetLinkIssuer passwordResetLinkIssuer;
    private final PasswordResetProperties passwordResetProperties;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NguoiDungResponse> searchCustomers(String keyword, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        return PageResponse.from(nguoiDungRepository
                .searchCustomers(QuerySupport.toLikePattern(keyword), pageable)
                .map(NguoiDungResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public NguoiDungResponse getCustomerById(Long maNguoiDung) {
        return NguoiDungResponse.fromEntity(findCustomerById(maNguoiDung));
    }

    @Override
    @Transactional
    public NguoiDungResponse createCustomer(NguoiDungRequest request) {
        String soDienThoai = QuerySupport.blankToNull(request.soDienThoai());
        if (soDienThoai != null && nguoiDungRepository.existsActiveCustomerWithPhone(soDienThoai)) {
            throw new ConflictException(DUPLICATE_PHONE);
        }
        NguoiDung nguoiDung = new NguoiDung();
        applyCustomerFields(nguoiDung, request, soDienThoai);
        return NguoiDungResponse.fromEntity(nguoiDungRepository.save(nguoiDung));
    }

    @Override
    @Transactional
    public NguoiDungResponse updateCustomer(Long maNguoiDung, NguoiDungRequest request) {
        return updateCustomerFields(findCustomerById(maNguoiDung), request);
    }

    @Override
    @Transactional
    public NguoiDungResponse updateMyCustomerProfile(Long maTaiKhoan, NguoiDungRequest request) {
        NguoiDung nguoiDung = nguoiDungRepository.findActiveCustomerByAccountId(maTaiKhoan)
                .orElseThrow(() -> new ResourceNotFoundException("hồ sơ khách hàng của tài khoản", maTaiKhoan));
        return updateCustomerFields(nguoiDung, request);
    }

    @Override
    @Transactional
    public void deleteCustomer(Long maNguoiDung) {
        NguoiDung nguoiDung = findCustomerById(maNguoiDung);
        LocalDateTime thoiGianXoa = LocalDateTime.now();
        nguoiDung.setThoiGianXoa(thoiGianXoa);

        TaiKhoan taiKhoan = nguoiDung.getTaiKhoan();
        if (taiKhoan != null) {
            taiKhoan.setThoiGianXoa(thoiGianXoa);
            refreshTokenRepository.revokeAllByMaTaiKhoan(taiKhoan.getMaTaiKhoan());
            passwordResetTokenRepository.invalidateAllByMaTaiKhoan(taiKhoan.getMaTaiKhoan());
        }
    }

    @Override
    @Transactional
    public NguoiDungResponse createCustomerAccount(Long maNguoiDung, CreateCustomerAccountRequest request) {
        NguoiDung nguoiDung = findCustomerById(maNguoiDung);
        if (nguoiDung.getTaiKhoan() != null) {
            throw new ConflictException("Khách hàng đã có tài khoản");
        }
        String tenDangNhap = request.tenDangNhap().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (taiKhoanRepository.existsByTenDangNhap(tenDangNhap)) {
            throw new ConflictException("Tên đăng nhập đã tồn tại");
        }
        if (taiKhoanRepository.existsByEmail(email)) {
            throw new ConflictException("Email đã được sử dụng");
        }
        VaiTro vaiTroNguoiDung = vaiTroRepository.findByTenVaiTro(RoleNames.NGUOI_DUNG)
                .orElseThrow(() -> new IllegalStateException("Role " + RoleNames.NGUOI_DUNG + " is missing"));

        TaiKhoan taiKhoan = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroNguoiDung)
                .tenDangNhap(tenDangNhap)
                .email(email)
                .matKhau(passwordEncoder.encode(tokenGenerator.generate()))
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
        nguoiDung.setTaiKhoan(taiKhoan);

        Duration validity = passwordResetProperties.accountSetupExpiration();
        String setupLink = passwordResetLinkIssuer.issuePasswordResetLink(taiKhoan, validity);
        eventPublisher.publishEvent(new CustomerAccountCreatedEvent(
                email, nguoiDung.getHoTen(), tenDangNhap, setupLink, validity));

        return NguoiDungResponse.fromEntity(nguoiDung);
    }

    private NguoiDung findCustomerById(Long maNguoiDung) {
        return nguoiDungRepository.findActiveCustomerById(maNguoiDung)
                .orElseThrow(() -> new ResourceNotFoundException("khách hàng", maNguoiDung));
    }

    private NguoiDungResponse updateCustomerFields(NguoiDung nguoiDung, NguoiDungRequest request) {
        String soDienThoai = QuerySupport.blankToNull(request.soDienThoai());
        if (soDienThoai != null
                && nguoiDungRepository.existsOtherActiveCustomerWithPhone(soDienThoai, nguoiDung.getMaNguoiDung())) {
            throw new ConflictException(DUPLICATE_PHONE);
        }
        applyCustomerFields(nguoiDung, request, soDienThoai);
        return NguoiDungResponse.fromEntity(nguoiDung);
    }

    private static void applyCustomerFields(NguoiDung nguoiDung, NguoiDungRequest request, String soDienThoai) {
        nguoiDung.setHoTen(request.hoTen().trim());
        nguoiDung.setNgaySinh(request.ngaySinh());
        nguoiDung.setGioiTinh(request.gioiTinh());
        nguoiDung.setDiaChi(QuerySupport.blankToNull(request.diaChi()));
        nguoiDung.setSoDienThoai(soDienThoai);
        nguoiDung.setNguoiGiamHo(QuerySupport.blankToNull(request.nguoiGiamHo()));
    }
}
