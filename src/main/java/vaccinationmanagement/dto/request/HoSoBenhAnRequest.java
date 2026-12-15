package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record HoSoBenhAnRequest(
        @NotNull(message = "Mã người dùng không được để trống")
        Long maNguoiDung,

        Long maNhanVien,

        @PastOrPresent(message = "Ngày lập không được ở tương lai")
        LocalDate ngayLap,

        @Size(max = 1000) String ghiChu
) {
}
