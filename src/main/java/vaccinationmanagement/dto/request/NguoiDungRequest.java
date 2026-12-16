package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;
import vaccinationmanagement.entity.enumeration.GioiTinh;

import java.time.LocalDate;

public record NguoiDungRequest(
        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String hoTen,

        @Past(message = "Ngày sinh phải là ngày trong quá khứ")
        LocalDate ngaySinh,

        GioiTinh gioiTinh,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String diaChi,

        @Pattern(regexp = "^0\\d{9}$", message = "Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0")
        String soDienThoai,

        @Size(max = 100, message = "Người giám hộ tối đa 100 ký tự")
        String nguoiGiamHo
) {
}
