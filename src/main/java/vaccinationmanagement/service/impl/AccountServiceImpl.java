package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.UpdateAccountRoleRequest;
import vaccinationmanagement.dto.request.UpdateAccountStatusRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.TaiKhoanChiTietResponse;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VaiTro;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.RefreshTokenRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.RoleNames;
import vaccinationmanagement.service.AccountService;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private static final List<String> SORTABLE_FIELDS = List.of("maTaiKhoan", "tenDangNhap", "email", "trangThai");

    private final TaiKhoanRepository taiKhoanRepository;
    private final VaiTroRepository vaiTroRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final NhanVienRepository nhanVienRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaiKhoanChiTietResponse> searchAccounts(String keyword, String vaiTro,
                                                                TrangThaiTaiKhoan trangThai, Pageable pageable) {
        validateSortFields(pageable.getSort());
        Page<TaiKhoan> page = taiKhoanRepository.searchAccounts(
                toLikePattern(keyword), toRoleName(vaiTro), trangThai, pageable);
        return PageResponse.from(page, this::toAccountDetails);
    }

    @Override
    @Transactional(readOnly = true)
    public TaiKhoanChiTietResponse getAccountById(Long maTaiKhoan) {
        return toAccountDetail(findAccountById(maTaiKhoan));
    }

    @Override
    @Transactional
    public TaiKhoanChiTietResponse updateAccountStatus(Long maTaiKhoan, UpdateAccountStatusRequest request,
                                                       Long currentAccountId) {
        if (maTaiKhoan.equals(currentAccountId)) {
            throw new BadRequestException("Không thể thay đổi trạng thái tài khoản của chính mình");
        }
        TaiKhoan taiKhoan = findAccountById(maTaiKhoan);
        if (taiKhoan.getTrangThai() != request.trangThai()) {
            taiKhoan.setTrangThai(request.trangThai());
            if (request.trangThai() == TrangThaiTaiKhoan.BI_KHOA) {
                refreshTokenRepository.revokeAllByMaTaiKhoan(maTaiKhoan);
            }
        }
        return toAccountDetail(taiKhoan);
    }

    @Override
    @Transactional
    public TaiKhoanChiTietResponse updateAccountRole(Long maTaiKhoan, UpdateAccountRoleRequest request,
                                                     Long currentAccountId) {
        if (maTaiKhoan.equals(currentAccountId)) {
            throw new BadRequestException("Không thể thay đổi vai trò của chính mình");
        }
        TaiKhoan taiKhoan = findAccountById(maTaiKhoan);
        VaiTro vaiTroMoi = vaiTroRepository.findById(request.maVaiTro())
                .orElseThrow(() -> new ResourceNotFoundException("vai trò", request.maVaiTro()));
        if (taiKhoan.getVaiTro().getMaVaiTro().equals(vaiTroMoi.getMaVaiTro())) {
            return toAccountDetail(taiKhoan);
        }

        boolean laVaiTroKhachHang = RoleNames.NGUOI_DUNG.equals(vaiTroMoi.getTenVaiTro());
        NguoiDung nguoiDung = nguoiDungRepository.findByTaiKhoan_MaTaiKhoan(maTaiKhoan).orElse(null);
        NhanVien nhanVien = nguoiDung == null
                ? nhanVienRepository.findByTaiKhoan_MaTaiKhoan(maTaiKhoan).orElse(null)
                : null;
        if (nguoiDung != null && !laVaiTroKhachHang) {
            throw new BadRequestException("Tài khoản khách hàng chỉ được mang vai trò " + RoleNames.NGUOI_DUNG);
        }
        if (nhanVien != null && laVaiTroKhachHang) {
            throw new BadRequestException("Tài khoản nhân viên không thể chuyển sang vai trò " + RoleNames.NGUOI_DUNG);
        }

        taiKhoan.setVaiTro(vaiTroMoi);
        refreshTokenRepository.revokeAllByMaTaiKhoan(maTaiKhoan);
        return TaiKhoanChiTietResponse.of(taiKhoan, nguoiDung, nhanVien);
    }

    private TaiKhoan findAccountById(Long maTaiKhoan) {
        return taiKhoanRepository.findWithVaiTroByMaTaiKhoan(maTaiKhoan)
                .orElseThrow(() -> new ResourceNotFoundException("tài khoản", maTaiKhoan));
    }

    private TaiKhoanChiTietResponse toAccountDetail(TaiKhoan taiKhoan) {
        Long maTaiKhoan = taiKhoan.getMaTaiKhoan();
        NguoiDung nguoiDung = nguoiDungRepository.findByTaiKhoan_MaTaiKhoan(maTaiKhoan).orElse(null);
        NhanVien nhanVien = nguoiDung == null
                ? nhanVienRepository.findByTaiKhoan_MaTaiKhoan(maTaiKhoan).orElse(null)
                : null;
        return TaiKhoanChiTietResponse.of(taiKhoan, nguoiDung, nhanVien);
    }

    private List<TaiKhoanChiTietResponse> toAccountDetails(List<TaiKhoan> taiKhoans) {
        if (taiKhoans.isEmpty()) {
            return List.of();
        }
        List<Long> ids = taiKhoans.stream().map(TaiKhoan::getMaTaiKhoan).toList();
        Map<Long, NguoiDung> nguoiDungs = nguoiDungRepository.findByTaiKhoan_MaTaiKhoanIn(ids).stream()
                .collect(Collectors.toMap(n -> n.getTaiKhoan().getMaTaiKhoan(), Function.identity()));
        Map<Long, NhanVien> nhanViens = nhanVienRepository.findByTaiKhoan_MaTaiKhoanIn(ids).stream()
                .collect(Collectors.toMap(n -> n.getTaiKhoan().getMaTaiKhoan(), Function.identity()));
        return taiKhoans.stream()
                .map(t -> TaiKhoanChiTietResponse.of(
                        t, nguoiDungs.get(t.getMaTaiKhoan()), nhanViens.get(t.getMaTaiKhoan())))
                .toList();
    }

    private static void validateSortFields(Sort sort) {
        for (Sort.Order order : sort) {
            if (!SORTABLE_FIELDS.contains(order.getProperty())) {
                throw new BadRequestException("Không thể sắp xếp theo trường '" + order.getProperty()
                        + "'. Các trường hợp lệ: " + String.join(", ", SORTABLE_FIELDS));
            }
        }
    }

    private static String toLikePattern(String keyword) {
        String value = blankToNull(keyword);
        return value == null ? null : "%" + value.toLowerCase(Locale.ROOT) + "%";
    }

    private static String toRoleName(String vaiTro) {
        String value = blankToNull(vaiTro);
        return value == null ? null : value.toUpperCase(Locale.ROOT);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
