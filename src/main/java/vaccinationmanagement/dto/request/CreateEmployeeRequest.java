package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

public record CreateEmployeeRequest(
        @NotBlank(message = "Tên đăng nhập không được để trống")
        @Pattern(regexp = "^[a-zA-Z0-9._]{4,50}$",
                message = "Tên đăng nhập từ 4 đến 50 ký tự, chỉ gồm chữ không dấu, số, dấu chấm hoặc gạch dưới")
        String tenDangNhap,

        @NotBlank(message = "Mật khẩu không được để trống")
        @Size(min = 6, max = 100, message = "Mật khẩu từ 6 đến 100 ký tự")
        String matKhau,

        @Email(message = "Email không đúng định dạng")
        @Size(max = 100, message = "Email tối đa 100 ký tự")
        String email,

        @NotNull(message = "Vai trò không được để trống")
        Long maVaiTro,

        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String hoTen,

        @NotBlank(message = "CMND/CCCD không được để trống")
        @Pattern(regexp = "^(\\d{9}|\\d{12})$", message = "CMND/CCCD phải gồm 9 hoặc 12 chữ số")
        String cmnd,

        @NotBlank(message = "Nơi ở không được để trống")
        @Size(max = 255, message = "Nơi ở tối đa 255 ký tự")
        String diaChi,

        @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
        String moTa
) {
}
