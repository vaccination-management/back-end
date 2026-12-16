package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateAccountRoleRequest(
        @NotNull(message = "Mã vai trò không được để trống")
        Long maVaiTro
) {
}
