package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

public record VaiTroRequest(
        @NotBlank(message = "Tên vai trò không được để trống")
        @Size(max = 50, message = "Tên vai trò tối đa 50 ký tự")
        @Pattern(regexp = "^[A-Z][A-Z0-9_]*$",
                message = "Tên vai trò chỉ gồm chữ in hoa không dấu, số và dấu gạch dưới, bắt đầu bằng chữ cái")
        String tenVaiTro,

        @Size(max = 255, message = "Mô tả tối đa 255 ký tự")
        String moTa
) {
}
