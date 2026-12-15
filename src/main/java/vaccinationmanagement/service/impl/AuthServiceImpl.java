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
import vaccinationmanagement.dto.response.TaiKhoanResponse;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.RefreshToken;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VaiTro;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ForbiddenException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.exception.UnauthorizedException;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.RefreshTokenRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;
import vaccinationmanagement.service.AuthService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String TOKEN_TYPE = "Bearer";
    private static final int REFRESH_TOKEN_BYTES = 32;
    private static final String INVALID_CREDENTIALS = "Tên đăng nhập hoặc mật khẩu không đúng";
    private static final String INVALID_REFRESH_TOKEN = "Refresh token không hợp lệ";

    private final SecureRandom secureRandom = new SecureRandom();

    private final TaiKhoanRepository taiKhoanRepository;
    private final VaiTroRepository vaiTroRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    @Override
    @Transactional
    public TaiKhoanResponse register(RegisterRequest request) {
        if (taiKhoanRepository.existsByTenDangNhap(request.tenDangNhap())) {
            throw new ConflictException("Tên đăng nhập đã tồn tại");
        }
        VaiTro vaiTroNguoiDung = vaiTroRepository.findByTenVaiTro(RoleNames.NGUOI_DUNG)
                .orElseThrow(() -> new IllegalStateException("Role " + RoleNames.NGUOI_DUNG + " is missing"));

        TaiKhoan taiKhoan = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroNguoiDung)
                .tenDangNhap(request.tenDangNhap())
                .matKhau(passwordEncoder.encode(request.matKhau()))
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());

        nguoiDungRepository.save(NguoiDung.builder()
                .taiKhoan(taiKhoan)
                .hoTen(request.hoTen())
                .ngaySinh(request.ngaySinh())
                .gioiTinh(request.gioiTinh())
                .diaChi(request.diaChi())
                .soDienThoai(request.soDienThoai())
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
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(hash(request.refreshToken()))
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
        refreshTokenRepository.findByTokenHash(hash(request.refreshToken()))
                .filter(token -> !token.isDaThuHoi())
                .ifPresent(token -> token.setDaThuHoi(true));
    }

    @Override
    @Transactional(readOnly = true)
    public TaiKhoanResponse getCurrentAccount(Long maTaiKhoan) {
        return taiKhoanRepository.findById(maTaiKhoan)
                .map(TaiKhoanResponse::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("tài khoản", maTaiKhoan));
    }

    private void ensureActive(TaiKhoan taiKhoan) {
        if (taiKhoan.getTrangThai() != TrangThaiTaiKhoan.HOAT_DONG) {
            throw new ForbiddenException("Tài khoản đã bị khóa");
        }
    }

    private AuthResponse issueTokens(TaiKhoan taiKhoan) {
        String rawRefreshToken = generateRefreshToken();
        LocalDateTime now = LocalDateTime.now();
        refreshTokenRepository.save(RefreshToken.builder()
                .taiKhoan(taiKhoan)
                .tokenHash(hash(rawRefreshToken))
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

    private String generateRefreshToken() {
        byte[] bytes = new byte[REFRESH_TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
