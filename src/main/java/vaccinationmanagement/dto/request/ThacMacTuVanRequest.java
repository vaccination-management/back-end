package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

public record ThacMacTuVanRequest(
        // Guests may ask without an account: then email is required (checked in service)
        Long maNguoiDung,

        Long maNhanVien,

        @Email(message = "Email không hợp lệ")
        @Size(max = 100) String email,

        @NotBlank(message = "Nội dung câu hỏi không được để trống")
        @Size(max = 2000) String noiDungCauHoi,

        @Size(max = 2000) String noiDungTraLoi
) {
}
