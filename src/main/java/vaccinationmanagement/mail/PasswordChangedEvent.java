package vaccinationmanagement.mail;

import java.time.LocalDateTime;

public record PasswordChangedEvent(
        String email,
        String hoTen,
        String tenDangNhap,
        LocalDateTime thoiGian,
        boolean quaEmail
) {
}
