package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record HoSoBenhAnRequest(
        @NotNull(message = "Ngày lập không được để trống")
        @PastOrPresent(message = "Ngày lập không được ở tương lai")
        LocalDate ngayLap,

        @Size(max = 1000, message = "Ghi chú tối đa 1000 ký tự")
        String ghiChu
) {
}
