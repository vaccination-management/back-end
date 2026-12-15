package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

// trangThai is not accepted here: it is changed only through DangKyTiemService.capNhatTrangThai
public record DangKyTiemRequest(
        @NotNull(message = "Mã người dùng không được để trống")
        Long maNguoiDung,

        Long maLichTiem,

        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        @Positive(message = "Số lượng phải lớn hơn 0")
        Integer soLuong
) {
}
