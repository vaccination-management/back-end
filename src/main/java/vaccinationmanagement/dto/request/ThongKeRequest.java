package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record ThongKeRequest(
        @Parameter(description = "Từ ngày (yyyy-MM-dd); mặc định ngày đầu tháng hiện tại")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate tuNgay,

        @Parameter(description = "Đến ngày (yyyy-MM-dd), tính cả ngày này; mặc định hôm nay")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate denNgay,

        @Parameter(description = "Nhóm theo NGAY (mặc định), THANG hoặc NAM")
        KyThongKe nhomTheo
) {
}
