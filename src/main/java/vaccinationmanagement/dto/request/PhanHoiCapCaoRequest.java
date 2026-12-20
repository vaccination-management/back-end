package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PhanHoiCapCaoRequest(
        @NotNull(message = "Mã loại phản hồi không được để trống")
        Long maLoaiPhanHoi,

        @NotBlank(message = "Nội dung không được để trống")
        @Size(max = 2000, message = "Nội dung tối đa 2000 ký tự")
        String noiDung
) {
}
