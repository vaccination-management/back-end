package vaccinationmanagement.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.reminder")
public record ReminderProperties(
        String sendCron,
        String autoCron,
        Duration autoRemindBefore
) {
}
