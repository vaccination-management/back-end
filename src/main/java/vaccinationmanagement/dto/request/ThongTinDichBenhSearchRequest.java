package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record ThongTinDichBenhSearchRequest(
        @Parameter(description = "Tìm theo loại bệnh, khu vực hoặc đường lây nhiễm")
        String keyword,

        @Parameter(description = "Lọc theo khu vực (một phần địa chỉ, ví dụ TP.HCM)")
        String diaChi,

        @Parameter(description = "Lọc theo loại bệnh dịch (một phần tên)")
        String loaiBenhDich,

        Long maVacXinPhong,

        @Parameter(description = "Khảo sát từ ngày (yyyy-MM-dd)")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate tuNgay,

        @Parameter(description = "Khảo sát đến ngày (yyyy-MM-dd)")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate denNgay
) {
}
