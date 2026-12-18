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
        Integer soLuong,
        LocalDateTime thoiGianTiem,
        String diaDiem
) {
}
