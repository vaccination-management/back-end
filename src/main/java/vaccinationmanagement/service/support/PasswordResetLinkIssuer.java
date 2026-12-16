package vaccinationmanagement.service.support;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import vaccinationmanagement.config.PasswordResetProperties;
import vaccinationmanagement.entity.PasswordResetToken;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.repository.PasswordResetTokenRepository;
import vaccinationmanagement.security.SecureTokenGenerator;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class PasswordResetLinkIssuer {

    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final SecureTokenGenerator tokenGenerator;
    private final PasswordResetProperties passwordResetProperties;

    public String issuePasswordResetLink(TaiKhoan taiKhoan, Duration validity) {
        passwordResetTokenRepository.invalidateAllByMaTaiKhoan(taiKhoan.getMaTaiKhoan());

        String rawToken = tokenGenerator.generate();
        LocalDateTime now = LocalDateTime.now();
        passwordResetTokenRepository.save(PasswordResetToken.builder()
                .taiKhoan(taiKhoan)
                .tokenHash(tokenGenerator.hash(rawToken))
                .thoiGianTao(now)
                .thoiGianHetHan(now.plus(validity))
                .daSuDung(false)
                .build());

        return UriComponentsBuilder.fromUriString(passwordResetProperties.url())
                .queryParam("token", rawToken)
                .build()
                .toUriString();
    }
}
