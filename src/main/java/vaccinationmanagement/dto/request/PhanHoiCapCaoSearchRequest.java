package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record PhanHoiCapCaoSearchRequest(
        @Parameter(description = "Tìm theo họ tên, số điện thoại khách hàng hoặc nội dung góp ý")
        String keyword,

        Long maNguoiDung,

        Long maLoaiPhanHoi,

        @Parameter(description = "Ngày gửi từ (yyyy-MM-dd)")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate tuNgay,

        @Parameter(description = "Ngày gửi đến (yyyy-MM-dd), tính cả ngày này")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate denNgay
) {
}
