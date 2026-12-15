package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record ThongTinDichBenhRequest(
        Long maVacXinPhong,
        LocalDate thoiDiemKhaoSat,
        @Size(max = 255) String diaChi,

        @NotBlank(message = "Loại bệnh dịch không được để trống")
        @Size(max = 200) String loaiBenhDich,

        @PositiveOrZero(message = "Số người bị nhiễm không được âm")
        Integer soNguoiBiNhiem,

        @Size(max = 255) String duongLayNhiem,
        @Size(max = 1000) String tacHaiSucKhoe,
        @Size(max = 1000) String ghiChu
) {
}
