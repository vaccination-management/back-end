package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;

public record TaiKhoanRequest(
        @NotNull(message = "Mã vai trò không được để trống")
        Long maVaiTro,

        @NotBlank(message = "Tên đăng nhập không được để trống")
        @Size(min = 4, max = 50, message = "Tên đăng nhập từ 4 đến 50 ký tự")
        String tenDangNhap,

        // Required when creating; leave empty when updating to keep the old password
        @Size(min = 6, max = 100, message = "Mật khẩu từ 6 đến 100 ký tự")
        String matKhau,

        TrangThaiTaiKhoan trangThai
) {
}
