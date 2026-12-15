package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;
import vaccinationmanagement.entity.enumeration.LoaiPhieu;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PhieuNhapXuatKhoRequest(
        @NotNull(message = "Mã lô kho không được để trống")
        Long maLoKho,

        Long maNhanVien,

        @NotNull(message = "Loại phiếu không được để trống")
        LoaiPhieu loaiPhieu,

        LocalDateTime ngayThucHien,

        @NotNull(message = "Số lượng không được để trống")
        @Positive(message = "Số lượng phải lớn hơn 0")
        Integer soLuong,

        @PositiveOrZero(message = "Đơn giá nhập không được âm")
        BigDecimal donGiaNhap
) {
}
