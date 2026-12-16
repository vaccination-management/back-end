package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;

public record UpdateAccountStatusRequest(
        @NotNull(message = "Trạng thái không được để trống")
        TrangThaiTaiKhoan trangThai
) {
}
