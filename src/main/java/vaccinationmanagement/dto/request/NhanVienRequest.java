package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

public record NhanVienRequest(
        Long maTaiKhoan,

        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String hoTen,

        @Pattern(regexp = "^(\\d{9}|\\d{12})$", message = "CMND/CCCD phải gồm 9 hoặc 12 chữ số")
        String cmnd,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String diaChi,

        @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
        String moTa
) {
}
