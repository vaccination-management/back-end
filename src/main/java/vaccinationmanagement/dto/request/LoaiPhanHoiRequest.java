package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

public record LoaiPhanHoiRequest(
        @NotBlank(message = "Tên loại phản hồi không được để trống")
        @Size(max = 100, message = "Tên loại phản hồi tối đa 100 ký tự")
        String tenPhanHoi
) {
}
