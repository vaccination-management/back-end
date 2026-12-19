package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record NhacLichTiemRequest(
        @NotNull(message = "Mã khách hàng không được để trống")
        Long maNguoiDung,

        @Schema(description = "Bỏ trống để dùng email tài khoản của khách hàng")
        @Email(message = "Email không hợp lệ")
        @Size(max = 100, message = "Email tối đa 100 ký tự")
        String email,

        @Schema(description = "Thời điểm hệ thống tự gửi; bỏ trống để gửi ngay ở lượt quét kế tiếp")
        LocalDateTime thoiGianGui,

        @Schema(description = "Lời nhắn thêm trong email")
        @Size(max = 1000, message = "Ghi chú tối đa 1000 ký tự")
        String ghiChu
) {
}
