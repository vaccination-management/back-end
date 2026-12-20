package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GiaoDichKhachHangRequest(
        @NotNull(message = "Mã khách hàng không được để trống")
        Long maNguoiDung,

        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        @Schema(description = "Bỏ trống: khi tạo thì tự sinh HDKH-{năm}-{mã}, khi sửa thì giữ nguyên")
        @Size(max = 50, message = "Mã hóa đơn tối đa 50 ký tự")
        String maHoaDon,

        @Schema(description = "Bỏ trống để lấy thời điểm hiện tại")
        @PastOrPresent(message = "Ngày giao dịch không được ở tương lai")
        LocalDateTime ngayGiaoDich,

        @Schema(description = "Số liều; bỏ trống là 1")
        @Positive(message = "Số lượng phải lớn hơn 0")
        @Max(value = 100, message = "Số lượng tối đa 100")
        Integer soLuong,

        @Schema(description = "Tổng tiền; bỏ trống để tính theo giá bán × số lượng (khi sửa: giữ nguyên nếu không đổi vắc xin và số lượng)")
        @PositiveOrZero(message = "Tổng tiền không được âm")
        @Digits(integer = 16, fraction = 2, message = "Tổng tiền không hợp lệ")
        BigDecimal gia
) {
}
