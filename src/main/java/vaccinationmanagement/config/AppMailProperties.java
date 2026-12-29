package vaccinationmanagement.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.mail")
public record AppMailProperties(
        String from,
        String fromName,
        String hotline,
        String brevoApiKey
) {

    public boolean usesBrevoApi() {
        return brevoApiKey != null && !brevoApiKey.isBlank();
    }
}
