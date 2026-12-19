package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateMedicalRecordRequest(
        @NotNull(message = "Mã khách hàng không được để trống")
        Long maNguoiDung,

        @Schema(description = "Bỏ trống để lấy ngày hôm nay")
        @PastOrPresent(message = "Ngày lập không được ở tương lai")
        LocalDate ngayLap,

        @Size(max = 1000, message = "Ghi chú tối đa 1000 ký tự")
        String ghiChu
) {
}
