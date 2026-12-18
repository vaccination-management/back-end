package vaccinationmanagement.mail;

import java.time.LocalDateTime;

public record RegistrationStatusEvent(
        String email,
        String hoTen,
        Long maDangKy,
        String tieuDe,
        String loiNhan,
        String trangThai,
        String tenVacXin,
        LocalDateTime thoiGianTiem,
        String diaDiem
) {
}
