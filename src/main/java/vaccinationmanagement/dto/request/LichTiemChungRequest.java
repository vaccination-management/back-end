package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record LichTiemChungRequest(
        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        Long maNhanVien,

        @NotNull(message = "Thời gian tiêm không được để trống")
        LocalDateTime thoiGianTiem,

        @NotBlank(message = "Địa điểm không được để trống")
        @Size(max = 255) String diaDiem,

        @Positive(message = "Số lượng dự kiến phải lớn hơn 0")
        Integer soLuongDuKien,

        @Size(max = 100) String doTuoiKhuyenNghi,
        @Size(max = 500) String ghiChu
) {
}
