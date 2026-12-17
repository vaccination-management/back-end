package vaccinationmanagement.mail;

import java.time.Duration;

public record EmployeeAccountCreatedEvent(
        String email,
        String hoTen,
        String tenDangNhap,
        String vaiTro,
        String changePasswordLink,
        Duration validity
) {
}
