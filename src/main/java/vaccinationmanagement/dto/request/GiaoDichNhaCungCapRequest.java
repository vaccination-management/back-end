package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GiaoDichNhaCungCapRequest(
        @NotNull(message = "Mã nhà cung cấp không được để trống")
        Long maNhaCungCap,

        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        @NotBlank(message = "Mã hóa đơn không được để trống")
        @Size(max = 50, message = "Mã hóa đơn tối đa 50 ký tự")
        String maHoaDon,

        @PastOrPresent(message = "Ngày giao dịch không được ở tương lai")
        LocalDateTime ngayGiaoDich,

        @NotNull(message = "Số lượng không được để trống")
        @Positive(message = "Số lượng phải lớn hơn 0")
        Integer soLuong,

        @NotNull(message = "Tổng giá trị hóa đơn không được để trống")
        @PositiveOrZero(message = "Tổng giá trị hóa đơn không được âm")
        @Digits(integer = 16, fraction = 2, message = "Tổng giá trị hóa đơn không hợp lệ")
        BigDecimal gia
) {
}
