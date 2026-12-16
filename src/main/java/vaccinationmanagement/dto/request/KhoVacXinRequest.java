package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record KhoVacXinRequest(
        @NotNull(message = "Mã vắc xin không được để trống")
        Long maVacXin,

        @NotBlank(message = "Số lô không được để trống")
        @Size(max = 50, message = "Số lô tối đa 50 ký tự")
        String soLo,

        LocalDate ngayNhan,

        LocalDate hanSuDung,

        @PositiveOrZero(message = "Số lượng tồn không được âm")
        Integer soLuongTon,

        @Size(max = 50) String tinhTrang
) {
}
