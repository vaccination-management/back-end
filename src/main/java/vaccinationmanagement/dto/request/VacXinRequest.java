package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record VacXinRequest(
        @NotBlank(message = "Tên vắc xin không được để trống")
        @Size(max = 200, message = "Tên vắc xin tối đa 200 ký tự")
        String tenVacXin,

        @Size(max = 100) String loaiVacXin,
        @Size(max = 255) String phongTriBenh,
        @Size(max = 50) String soGiayPhep,
        @Size(max = 100) String nuocSanXuat,
        @Size(max = 100) String hamLuong,
        @Size(max = 255) String dieuKienBaoQuan,
        @Size(max = 100) String doTuoiTiemChung,

        @PositiveOrZero(message = "Giá bán không được âm")
        @Digits(integer = 16, fraction = 2, message = "Giá bán không hợp lệ")
        BigDecimal giaBan,

        @Size(max = 20, message = "Đơn vị tính tối đa 20 ký tự")
        String donViTinh
) {
}
