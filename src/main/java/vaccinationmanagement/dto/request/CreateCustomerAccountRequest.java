package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCustomerAccountRequest(
        @NotBlank(message = "Tên đăng nhập không được để trống")
        @Pattern(regexp = "^[a-zA-Z0-9._]{4,50}$",
                message = "Tên đăng nhập từ 4 đến 50 ký tự, chỉ gồm chữ không dấu, số, dấu chấm hoặc gạch dưới")
        String tenDangNhap,

        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không đúng định dạng")
        @Size(max = 100, message = "Email tối đa 100 ký tự")
        String email
) {
}
