package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record DangKyTiemRequest(
        @Schema(description = "Chỉ dùng khi nhân viên đăng ký hộ khách; khách tự đăng ký thì bỏ qua")
        Long maNguoiDung,

        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        @Schema(description = "Đợt tiêm muốn đăng ký; bỏ trống nếu chỉ đăng ký theo vắc xin")
        Long maLichTiem
) {
}
