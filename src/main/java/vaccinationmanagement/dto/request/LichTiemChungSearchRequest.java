package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record LichTiemChungSearchRequest(
        @Parameter(description = "Tìm trong tên vắc xin, bệnh phòng, địa điểm")
        String keyword,

        Long maVacXin,

        @Parameter(description = "Địa điểm tiêm")
        String diaDiem,

        @Parameter(description = "Từ ngày (yyyy-MM-dd), mặc định hôm nay")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate tuNgay,

        @Parameter(description = "Đến ngày (yyyy-MM-dd), tính cả ngày này")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate denNgay
) {
}
