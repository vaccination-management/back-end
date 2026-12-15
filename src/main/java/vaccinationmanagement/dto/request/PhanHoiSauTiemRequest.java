package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record PhanHoiSauTiemRequest(
        @NotNull(message = "Mã người dùng không được để trống")
        Long maNguoiDung,

        Long maVacXin,
        LocalDateTime thoiGianTiem,
        @Size(max = 255) String diaDiemTiem,
        @Size(max = 100) String nhanVienPhuTrach,

        @NotBlank(message = "Kết quả triệu chứng không được để trống")
        @Size(max = 1000) String ketQuaTrieuChung
) {
}
