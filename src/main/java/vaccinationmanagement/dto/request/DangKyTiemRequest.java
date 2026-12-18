package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DangKyTiemRequest(
        @Schema(description = "Chỉ dùng khi nhân viên đăng ký hộ khách; khách tự đăng ký thì bỏ qua")
        Long maNguoiDung,

        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        @Schema(description = "Đợt tiêm muốn đăng ký; bỏ trống nếu chỉ đăng ký theo vắc xin")
        Long maLichTiem,

        @Schema(description = "Số mũi tiêm trong đợt, mặc định 1")
        @Min(value = 1, message = "Số mũi phải từ 1 đến 5")
        @Max(value = 5, message = "Số mũi phải từ 1 đến 5")
        Integer soLuong
) {
}
