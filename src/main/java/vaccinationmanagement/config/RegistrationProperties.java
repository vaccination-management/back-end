package vaccinationmanagement.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.registration")
public record RegistrationProperties(
        Duration noShowGracePeriod,
        String noShowCron
) {
}
