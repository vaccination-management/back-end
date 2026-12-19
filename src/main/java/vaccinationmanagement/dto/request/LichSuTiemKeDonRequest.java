package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record LichSuTiemKeDonRequest(
        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        @Schema(description = "Thời điểm tiêm; với bản ghi kê đơn là thời điểm kê đơn")
        @NotNull(message = "Thời gian tiêm không được để trống")
        @PastOrPresent(message = "Thời gian tiêm không được ở tương lai")
        LocalDateTime thoiGianTiem,

        @Size(max = 255, message = "Địa điểm tối đa 255 ký tự")
        String diaDiem,

        @Schema(description = "Bỏ trống để lấy hàm lượng của vắc xin")
        @Size(max = 100, message = "Liều lượng tối đa 100 ký tự")
        String lieuLuong,

        @Size(max = 1000, message = "Phản ứng sau tiêm tối đa 1000 ký tự")
        String phanUngSauTiem,

        @Schema(description = "Phải sau thời gian tiêm; bắt buộc với bản ghi kê đơn")
        LocalDateTime thoiGianTiemTiepTheo
) {
}
