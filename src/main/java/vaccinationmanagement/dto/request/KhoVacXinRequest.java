package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record KhoVacXinRequest(
        @NotBlank(message = "Số lô không được để trống")
        @Size(max = 50, message = "Số lô tối đa 50 ký tự")
        String soLo,

        @PastOrPresent(message = "Ngày nhận không được ở tương lai")
        LocalDate ngayNhan,

        @NotNull(message = "Hạn sử dụng không được để trống")
        LocalDate hanSuDung
) {
}
