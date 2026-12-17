package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record VacXinRequest(
        @NotBlank(message = "Tên vắc xin không được để trống")
        @Size(max = 200, message = "Tên vắc xin tối đa 200 ký tự")
        String tenVacXin,

        @Size(max = 100, message = "Loại vắc xin tối đa 100 ký tự")
        String loaiVacXin,

        @Size(max = 255, message = "Phòng trị bệnh tối đa 255 ký tự")
        String phongTriBenh,

        @Size(max = 50, message = "Số giấy phép tối đa 50 ký tự")
        String soGiayPhep,

        @Size(max = 100, message = "Nước sản xuất tối đa 100 ký tự")
        String nuocSanXuat,

        @Size(max = 100, message = "Hàm lượng tối đa 100 ký tự")
        String hamLuong,

        @Size(max = 255, message = "Điều kiện bảo quản tối đa 255 ký tự")
        String dieuKienBaoQuan,

        @Size(max = 100, message = "Độ tuổi tiêm chủng tối đa 100 ký tự")
        String doTuoiTiemChung,

        @NotNull(message = "Giá bán không được để trống")
        @PositiveOrZero(message = "Giá bán không được âm")
        @Digits(integer = 16, fraction = 2, message = "Giá bán không hợp lệ")
        BigDecimal giaBan,

        @Size(max = 20, message = "Đơn vị tính tối đa 20 ký tự")
        String donViTinh
) {
}
