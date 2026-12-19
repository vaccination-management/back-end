package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record KeDonVacXinRequest(
        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        @NotNull(message = "Thời gian tiêm tiếp theo không được để trống")
        @Future(message = "Thời gian tiêm tiếp theo phải ở tương lai")
        LocalDateTime thoiGianTiemTiepTheo,

        @Schema(description = "Bỏ trống để lấy hàm lượng của vắc xin")
        @Size(max = 100, message = "Liều lượng tối đa 100 ký tự")
        String lieuLuong
) {
}
