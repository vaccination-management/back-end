package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ThacMacTuVanRequest(
        @Schema(description = "Bắt buộc với khách chưa đăng nhập; khách đã đăng nhập bỏ trống thì dùng email tài khoản")
        @Email(message = "Email không hợp lệ")
        @Size(max = 100, message = "Email tối đa 100 ký tự")
        String email,

        @NotBlank(message = "Nội dung câu hỏi không được để trống")
        @Size(max = 2000, message = "Nội dung câu hỏi tối đa 2000 ký tự")
        String noiDungCauHoi
) {
}
