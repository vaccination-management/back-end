package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CompleteRegistrationRequest(
        @Schema(description = "Lô xuất vắc xin; bỏ trống để tự chọn lô còn hạn hết hạn sớm nhất")
        Long maLoKho,

        @Size(max = 100, message = "Liều lượng tối đa 100 ký tự")
        String lieuLuong,

        @Size(max = 1000, message = "Phản ứng sau tiêm tối đa 1000 ký tự")
        String phanUngSauTiem,

        @Future(message = "Thời gian tiêm tiếp theo phải ở tương lai")
        LocalDateTime thoiGianTiemTiepTheo
) {
}
