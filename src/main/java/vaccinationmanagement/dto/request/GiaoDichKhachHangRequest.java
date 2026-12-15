package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GiaoDichKhachHangRequest(
        @NotNull(message = "Mã người dùng không được để trống")
        Long maNguoiDung,

        Long maNhanVien,

        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        @Size(max = 50) String maHoaDon,

        LocalDateTime ngayGiaoDich,

        @Positive(message = "Số lượng phải lớn hơn 0")
        Integer soLuong,

        @PositiveOrZero(message = "Giá không được âm")
        BigDecimal gia
) {
}
