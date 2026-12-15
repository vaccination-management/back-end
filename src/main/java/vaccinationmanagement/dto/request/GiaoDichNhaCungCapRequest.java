package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GiaoDichNhaCungCapRequest(
        @NotNull(message = "Mã nhà cung cấp không được để trống")
        Long maNhaCungCap,

        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        Long maNhanVien,

        @Size(max = 50) String maHoaDon,

        LocalDateTime ngayGiaoDich,

        @Positive(message = "Số lượng phải lớn hơn 0")
        Integer soLuong,

        @PositiveOrZero(message = "Giá không được âm")
        BigDecimal gia
) {
}
