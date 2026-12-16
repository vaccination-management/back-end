package vaccinationmanagement.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.password-reset")
public record PasswordResetProperties(
        String url,
        Duration expiration,
        Duration accountSetupExpiration
) {
}
