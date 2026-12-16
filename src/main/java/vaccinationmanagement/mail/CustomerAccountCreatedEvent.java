package vaccinationmanagement.mail;

import java.time.Duration;

public record CustomerAccountCreatedEvent(
        String email,
        String hoTen,
        String tenDangNhap,
        String setupLink,
        Duration validity
) {
}
