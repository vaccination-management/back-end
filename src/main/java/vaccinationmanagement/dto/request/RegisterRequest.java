package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;
import vaccinationmanagement.entity.enumeration.GioiTinh;

import java.time.LocalDate;

public record RegisterRequest(
        @NotBlank(message = "Tên đăng nhập không được để trống")
        @Pattern(regexp = "^[a-zA-Z0-9._]{4,50}$",
                message = "Tên đăng nhập từ 4 đến 50 ký tự, chỉ gồm chữ không dấu, số, dấu chấm hoặc gạch dưới")
        String tenDangNhap,

        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không đúng định dạng")
        @Size(max = 100, message = "Email tối đa 100 ký tự")
        String email,

        @NotBlank(message = "Mật khẩu không được để trống")
        @Size(min = 6, max = 100, message = "Mật khẩu từ 6 đến 100 ký tự")
        String matKhau,

        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String hoTen,

        @Past(message = "Ngày sinh phải là ngày trong quá khứ")
        LocalDate ngaySinh,

        GioiTinh gioiTinh,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String diaChi,

        @Pattern(regexp = "^0\\d{9}$", message = "Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0")
        String soDienThoai
) {
}
