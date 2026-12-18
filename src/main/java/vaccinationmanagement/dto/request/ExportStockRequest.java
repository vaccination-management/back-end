package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ExportStockRequest(
        @NotNull(message = "Mã lô kho không được để trống")
        Long maLoKho,

        @NotNull(message = "Số lượng không được để trống")
        @Positive(message = "Số lượng xuất phải lớn hơn 0")
        Integer soLuong
) {
}
