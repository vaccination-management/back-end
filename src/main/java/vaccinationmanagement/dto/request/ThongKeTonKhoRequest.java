package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record ThongKeTonKhoRequest(
        @Parameter(description = "Nhập/xuất từ ngày (yyyy-MM-dd); mặc định ngày đầu tháng hiện tại")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate tuNgay,

        @Parameter(description = "Nhập/xuất đến ngày (yyyy-MM-dd), tính cả ngày này; mặc định hôm nay")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate denNgay,

        @Parameter(description = "Lô còn từ 1 đến ngưỡng này được tính là sắp hết hàng; mặc định 10")
        @Min(value = 1, message = "Ngưỡng sắp hết hàng phải từ 1")
        @Max(value = 100000, message = "Ngưỡng sắp hết hàng quá lớn")
        Integer nguongSapHet,

        @Parameter(description = "Lô hết hạn trong số ngày này được tính là sắp hết hạn; mặc định 30")
        @Min(value = 1, message = "Số ngày sắp hết hạn phải từ 1")
        @Max(value = 365, message = "Số ngày sắp hết hạn tối đa 365")
        Integer soNgaySapHetHan
) {
}
