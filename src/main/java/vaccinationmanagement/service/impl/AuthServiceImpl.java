package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.config.JwtProperties;
import vaccinationmanagement.dto.request.LoginRequest;
import vaccinationmanagement.dto.request.RefreshTokenRequest;
import vaccinationmanagement.dto.request.RegisterRequest;
import vaccinationmanagement.dto.response.AuthResponse;
import vaccinationmanagement.dto.response.MeResponse;
import vaccinationmanagement.dto.response.TaiKhoanResponse;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.RefreshToken;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VaiTro;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ForbiddenException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.exception.UnauthorizedException;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.RefreshTokenRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;
import vaccinationmanagement.security.SecureTokenGenerator;
import vaccinationmanagement.service.AuthService;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String TOKEN_TYPE = "Bearer";
    private static final String INVALID_CREDENTIALS = "Tên đăng nhập hoặc mật khẩu không đúng";
    private static final String INVALID_REFRESH_TOKEN = "Refresh token không hợp lệ";

    private final TaiKhoanRepository taiKhoanRepository;
    private final VaiTroRepository vaiTroRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final NhanVienRepository nhanVienRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final SecureTokenGenerator tokenGenerator;

    @Override
    @Transactional
    public TaiKhoanResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (taiKhoanRepository.existsByTenDangNhap(request.tenDangNhap())) {
            throw new ConflictException("Tên đăng nhập đã tồn tại");
        }
        if (taiKhoanRepository.existsByEmail(email)) {
            throw new ConflictException("Email đã được sử dụng");
        }
        String soDienThoai = request.soDienThoai() == null || request.soDienThoai().isBlank()
                ? null
                : request.soDienThoai().trim();
        if (soDienThoai != null && nguoiDungRepository.existsBySoDienThoai(soDienThoai)) {
            throw new ConflictException("Số điện thoại đã được sử dụng");
        }
        VaiTro vaiTroNguoiDung = vaiTroRepository.findByTenVaiTro(RoleNames.NGUOI_DUNG)
                .orElseThrow(() -> new IllegalStateException("Role " + RoleNames.NGUOI_DUNG + " is missing"));

        TaiKhoan taiKhoan = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroNguoiDung)
                .tenDangNhap(request.tenDangNhap())
                .email(email)
                .matKhau(passwordEncoder.encode(request.matKhau()))
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());

        nguoiDungRepository.save(NguoiDung.builder()
                .taiKhoan(taiKhoan)
                .hoTen(request.hoTen())
                .ngaySinh(request.ngaySinh())
                .gioiTinh(request.gioiTinh())
                .diaChi(request.diaChi())
                .soDienThoai(soDienThoai)
                .build());

        return TaiKhoanResponse.fromEntity(taiKhoan);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        TaiKhoan taiKhoan = taiKhoanRepository.findByTenDangNhap(request.tenDangNhap())
                .filter(account -> passwordEncoder.matches(request.matKhau(), account.getMatKhau()))
                .orElseThrow(() -> new UnauthorizedException(INVALID_CREDENTIALS));
        ensureActive(taiKhoan);
        return issueTokens(taiKhoan);
    }

    @Override
    @Transactional(noRollbackFor = UnauthorizedException.class)
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenGenerator.hash(request.refreshToken()))
                .orElseThrow(() -> new UnauthorizedException(INVALID_REFRESH_TOKEN));
        TaiKhoan taiKhoan = storedToken.getTaiKhoan();

        if (storedToken.isDaThuHoi()) {
            refreshTokenRepository.revokeAllByMaTaiKhoan(taiKhoan.getMaTaiKhoan());
            throw new UnauthorizedException(INVALID_REFRESH_TOKEN);
        }
        if (storedToken.getThoiGianHetHan().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("Refresh token đã hết hạn, vui lòng đăng nhập lại");
        }
        ensureActive(taiKhoan);

        storedToken.setDaThuHoi(true);
        return issueTokens(taiKhoan);
    }

    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenRepository.findByTokenHash(tokenGenerator.hash(request.refreshToken()))
                .filter(token -> !token.isDaThuHoi())
                .ifPresent(token -> token.setDaThuHoi(true));
    }

    @Override
    @Transactional(readOnly = true)
    public MeResponse getProfile(Long maTaiKhoan) {
        TaiKhoan taiKhoan = taiKhoanRepository.findWithVaiTroByMaTaiKhoan(maTaiKhoan)
                .orElseThrow(() -> new ResourceNotFoundException("tài khoản", maTaiKhoan));

        NguoiDung nguoiDung = nguoiDungRepository.findByTaiKhoan_MaTaiKhoan(maTaiKhoan).orElse(null);
        NhanVien nhanVien = nguoiDung == null
                ? nhanVienRepository.findByTaiKhoan_MaTaiKhoan(maTaiKhoan).orElse(null)
                : null;

        return new MeResponse(
                taiKhoan.getMaTaiKhoan(),
                taiKhoan.getTenDangNhap(),
                taiKhoan.getEmail(),
                taiKhoan.getVaiTro().getTenVaiTro(),
                taiKhoan.getTrangThai(),
                nguoiDung != null ? nguoiDung.getMaNguoiDung() : null,
                nhanVien != null ? nhanVien.getMaNhanVien() : null,
                nguoiDung != null ? nguoiDung.getHoTen() : nhanVien != null ? nhanVien.getHoTen() : null,
                nguoiDung != null ? nguoiDung.getNgaySinh() : null,
                nguoiDung != null ? nguoiDung.getGioiTinh() : null,
                nguoiDung != null ? nguoiDung.getDiaChi() : nhanVien != null ? nhanVien.getDiaChi() : null,
                nguoiDung != null ? nguoiDung.getSoDienThoai() : null,
                nhanVien != null ? nhanVien.getCmnd() : null);
    }

    private void ensureActive(TaiKhoan taiKhoan) {
        if (taiKhoan.getTrangThai() != TrangThaiTaiKhoan.HOAT_DONG) {
            throw new ForbiddenException("Tài khoản đã bị khóa");
        }
    }

    private AuthResponse issueTokens(TaiKhoan taiKhoan) {
        String rawRefreshToken = tokenGenerator.generate();
        LocalDateTime now = LocalDateTime.now();
        refreshTokenRepository.save(RefreshToken.builder()
                .taiKhoan(taiKhoan)
                .tokenHash(tokenGenerator.hash(rawRefreshToken))
                .thoiGianTao(now)
                .thoiGianHetHan(now.plus(jwtProperties.refreshTokenExpiration()))
                .daThuHoi(false)
                .build());

        return new AuthResponse(
                TOKEN_TYPE,
                jwtService.generateAccessToken(taiKhoan),
                jwtService.getAccessTokenExpiresInSeconds(),
                rawRefreshToken,
                jwtProperties.refreshTokenExpiration().toSeconds(),
                TaiKhoanResponse.fromEntity(taiKhoan));
    }
}
