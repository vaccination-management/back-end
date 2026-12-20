package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record ThongTinDichBenhRequest(
        Long maVacXinPhong,

        @NotNull(message = "Thời điểm khảo sát không được để trống")
        @PastOrPresent(message = "Thời điểm khảo sát không được ở tương lai")
        LocalDate thoiDiemKhaoSat,

        @NotBlank(message = "Khu vực (địa chỉ) không được để trống")
        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String diaChi,

        @NotBlank(message = "Loại bệnh dịch không được để trống")
        @Size(max = 200, message = "Loại bệnh dịch tối đa 200 ký tự")
        String loaiBenhDich,

        @PositiveOrZero(message = "Số người bị nhiễm không được âm")
        Integer soNguoiBiNhiem,

        @Size(max = 255, message = "Đường lây nhiễm tối đa 255 ký tự")
        String duongLayNhiem,

        @Size(max = 1000, message = "Tác hại sức khỏe tối đa 1000 ký tự")
        String tacHaiSucKhoe,

        @Size(max = 1000, message = "Ghi chú tối đa 1000 ký tự")
        String ghiChu
) {
}
