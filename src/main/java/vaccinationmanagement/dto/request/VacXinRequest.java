package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record VacXinRequest(
        @NotBlank(message = "Tên vắc xin không được để trống")
        @Size(max = 200, message = "Tên vắc xin tối đa 200 ký tự")
        String tenVacXin,

        @Size(max = 100) String loaiVacXin,
        @Size(max = 255) String phongTriBenh,
        @Size(max = 50) String soGiayPhep,
        @Size(max = 100) String nuocSanXuat,
        @Size(max = 100) String hamLuong,
        LocalDate hanSuDung,
        @Size(max = 255) String dieuKienBaoQuan,
        @Size(max = 100) String doTuoiTiemChung,
        @Size(max = 50) String tinhTrang
) {
}
