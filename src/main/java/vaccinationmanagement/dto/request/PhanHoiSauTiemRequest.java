package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record PhanHoiSauTiemRequest(
        @Schema(description = "Mũi tiêm trong lịch sử của tôi; khi có thì vắc xin, thời gian, địa điểm, nhân viên được lấy từ mũi tiêm này")
        Long maChiTiet,

        @Schema(description = "Bắt buộc khi không chọn maChiTiet")
        Long maVacXin,

        @PastOrPresent(message = "Thời gian tiêm không được ở tương lai")
        LocalDateTime thoiGianTiem,

        @Size(max = 255, message = "Địa điểm tiêm tối đa 255 ký tự")
        String diaDiemTiem,

        @Size(max = 100, message = "Nhân viên phụ trách tối đa 100 ký tự")
        String nhanVienPhuTrach,

        @NotBlank(message = "Kết quả triệu chứng không được để trống")
        @Size(max = 1000, message = "Kết quả triệu chứng tối đa 1000 ký tự")
        String ketQuaTrieuChung
) {
}
