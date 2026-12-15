package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

public record NhaCungCapRequest(
        @NotBlank(message = "Tên nhà cung cấp không được để trống")
        @Size(max = 200, message = "Tên nhà cung cấp tối đa 200 ký tự")
        String tenNhaCungCap,

        @Pattern(regexp = "^0\\d{9,10}$", message = "Số điện thoại phải gồm 10-11 chữ số, bắt đầu bằng 0")
        String soDienThoai,

        @Email(message = "Email không hợp lệ")
        @Size(max = 100, message = "Email tối đa 100 ký tự")
        String email,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String diaChi
) {
}
