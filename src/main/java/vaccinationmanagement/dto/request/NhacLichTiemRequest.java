package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;
import vaccinationmanagement.entity.enumeration.TrangThaiGui;

import java.time.LocalDateTime;

public record NhacLichTiemRequest(
        @NotNull(message = "Mã người dùng không được để trống")
        Long maNguoiDung,

        Long maNhanVien,

        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không hợp lệ")
        @Size(max = 100) String email,

        @NotNull(message = "Thời gian gửi không được để trống")
        LocalDateTime thoiGianGui,

        TrangThaiGui trangThaiGui
) {
}
