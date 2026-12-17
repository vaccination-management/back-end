package vaccinationmanagement.service.support;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.repository.PasswordResetTokenRepository;
import vaccinationmanagement.repository.RefreshTokenRepository;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class AccountSoftDeleter {

    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    public void softDeleteAccount(TaiKhoan taiKhoan, LocalDateTime thoiGianXoa) {
        taiKhoan.setThoiGianXoa(thoiGianXoa);
        refreshTokenRepository.revokeAllByMaTaiKhoan(taiKhoan.getMaTaiKhoan());
        passwordResetTokenRepository.invalidateAllByMaTaiKhoan(taiKhoan.getMaTaiKhoan());
    }
}
