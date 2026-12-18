package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record LichTiemChungRequest(
        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        Long maNhanVien,

        @NotNull(message = "Thời gian tiêm không được để trống")
        @Future(message = "Thời gian tiêm phải ở tương lai")
        LocalDateTime thoiGianTiem,

        @NotBlank(message = "Địa điểm không được để trống")
        @Size(max = 255, message = "Địa điểm tối đa 255 ký tự")
        String diaDiem,

        @NotNull(message = "Số lượng dự kiến không được để trống")
        @Positive(message = "Số lượng dự kiến phải lớn hơn 0")
        Integer soLuongDuKien,

        @Size(max = 100, message = "Độ tuổi khuyến nghị tối đa 100 ký tự")
        String doTuoiKhuyenNghi,

        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String ghiChu
) {
}
