package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;
import vaccinationmanagement.config.PasswordResetProperties;
import vaccinationmanagement.dto.request.ChangePasswordRequest;
import vaccinationmanagement.dto.request.ForgotPasswordRequest;
import vaccinationmanagement.dto.request.ResetPasswordRequest;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.PasswordResetToken;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ForbiddenException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.mail.PasswordChangedEvent;
import vaccinationmanagement.mail.PasswordResetRequestedEvent;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.PasswordResetTokenRepository;
import vaccinationmanagement.repository.RefreshTokenRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.security.SecureTokenGenerator;
import vaccinationmanagement.service.PasswordService;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PasswordServiceImpl implements PasswordService {

    private static final String INVALID_RESET_TOKEN = "Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn";

    private final TaiKhoanRepository taiKhoanRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final NhanVienRepository nhanVienRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureTokenGenerator tokenGenerator;
    private final PasswordResetProperties passwordResetProperties;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public void changePassword(Long maTaiKhoan, ChangePasswordRequest request) {
        TaiKhoan taiKhoan = taiKhoanRepository.findActiveAccountById(maTaiKhoan)
                .orElseThrow(() -> new ResourceNotFoundException("tài khoản", maTaiKhoan));

        if (!passwordEncoder.matches(request.matKhauHienTai(), taiKhoan.getMatKhau())) {
            throw new BadRequestException("Mật khẩu hiện tại không đúng");
        }
        ensureConfirmationMatches(request.matKhauMoi(), request.xacNhanMatKhauMoi());
        if (passwordEncoder.matches(request.matKhauMoi(), taiKhoan.getMatKhau())) {
            throw new BadRequestException("Mật khẩu mới phải khác mật khẩu hiện tại");
        }

        updatePassword(taiKhoan, request.matKhauMoi(), false);
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        taiKhoanRepository.findByEmail(email)
                .filter(taiKhoan -> !taiKhoan.daXoa())
                .filter(taiKhoan -> taiKhoan.getTrangThai() == TrangThaiTaiKhoan.HOAT_DONG)
                .ifPresent(this::issueResetToken);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByTokenHash(tokenGenerator.hash(request.token()))
                .filter(token -> !token.isDaSuDung())
                .filter(token -> token.getThoiGianHetHan().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new BadRequestException(INVALID_RESET_TOKEN));

        ensureConfirmationMatches(request.matKhauMoi(), request.xacNhanMatKhauMoi());

        TaiKhoan taiKhoan = resetToken.getTaiKhoan();
        if (taiKhoan.daXoa()) {
            throw new BadRequestException(INVALID_RESET_TOKEN);
        }
        if (taiKhoan.getTrangThai() != TrangThaiTaiKhoan.HOAT_DONG) {
            throw new ForbiddenException("Tài khoản đã bị khóa");
        }

        resetToken.setDaSuDung(true);
        updatePassword(taiKhoan, request.matKhauMoi(), true);
    }

    private void issueResetToken(TaiKhoan taiKhoan) {
        passwordResetTokenRepository.invalidateAllByMaTaiKhoan(taiKhoan.getMaTaiKhoan());

        String rawToken = tokenGenerator.generate();
        LocalDateTime now = LocalDateTime.now();
        passwordResetTokenRepository.save(PasswordResetToken.builder()
                .taiKhoan(taiKhoan)
                .tokenHash(tokenGenerator.hash(rawToken))
                .thoiGianTao(now)
                .thoiGianHetHan(now.plus(passwordResetProperties.expiration()))
                .daSuDung(false)
                .build());

        String resetLink = UriComponentsBuilder.fromUriString(passwordResetProperties.url())
                .queryParam("token", rawToken)
                .build()
                .toUriString();

        eventPublisher.publishEvent(new PasswordResetRequestedEvent(
                taiKhoan.getEmail(),
                findDisplayName(taiKhoan),
                taiKhoan.getTenDangNhap(),
                resetLink,
                passwordResetProperties.expiration().toMinutes()));
    }

    private void updatePassword(TaiKhoan taiKhoan, String newPassword, boolean viaEmail) {
        taiKhoan.setMatKhau(passwordEncoder.encode(newPassword));
        String email = taiKhoan.getEmail();
        String displayName = findDisplayName(taiKhoan);
        String tenDangNhap = taiKhoan.getTenDangNhap();

        refreshTokenRepository.revokeAllByMaTaiKhoan(taiKhoan.getMaTaiKhoan());

        if (email != null) {
            eventPublisher.publishEvent(new PasswordChangedEvent(
                    email, displayName, tenDangNhap, LocalDateTime.now(), viaEmail));
        }
    }

    private void ensureConfirmationMatches(String newPassword, String confirmation) {
        if (!newPassword.equals(confirmation)) {
            throw new BadRequestException("Mật khẩu xác nhận không khớp");
        }
    }

    private String findDisplayName(TaiKhoan taiKhoan) {
        Long maTaiKhoan = taiKhoan.getMaTaiKhoan();
        return nguoiDungRepository.findByTaiKhoan_MaTaiKhoan(maTaiKhoan).map(NguoiDung::getHoTen)
                .or(() -> nhanVienRepository.findByTaiKhoan_MaTaiKhoan(maTaiKhoan).map(NhanVien::getHoTen))
                .orElse(taiKhoan.getTenDangNhap());
    }
}
