package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record LichSuTiemKeDonRequest(
        @NotNull(message = "Mã hồ sơ không được để trống")
        Long maHoSo,

        Long maNhanVien,
        Long maVacXin,

        @Size(max = 50) String loaiBanGhi,
        LocalDateTime thoiGianTiem,
        @Size(max = 255) String diaDiem,
        @Size(max = 100) String lieuLuong,
        @Size(max = 1000) String phanUngSauTiem,
        LocalDateTime thoiGianTiemTiepTheo
) {
}
