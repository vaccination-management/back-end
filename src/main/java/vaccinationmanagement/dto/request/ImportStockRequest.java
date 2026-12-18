package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ImportStockRequest(
        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        @NotBlank(message = "Số lô không được để trống")
        @Size(max = 50, message = "Số lô tối đa 50 ký tự")
        String soLo,

        @PastOrPresent(message = "Ngày nhận không được ở tương lai")
        LocalDate ngayNhan,

        @NotNull(message = "Hạn sử dụng không được để trống")
        LocalDate hanSuDung,

        @NotNull(message = "Số lượng không được để trống")
        @Positive(message = "Số lượng phải lớn hơn 0")
        Integer soLuong,

        @NotNull(message = "Đơn giá nhập không được để trống")
        @PositiveOrZero(message = "Đơn giá nhập không được âm")
        @Digits(integer = 16, fraction = 2, message = "Đơn giá nhập không hợp lệ")
        BigDecimal donGiaNhap
) {
}
