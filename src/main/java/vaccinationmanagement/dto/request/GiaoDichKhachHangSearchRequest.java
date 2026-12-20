package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record GiaoDichKhachHangSearchRequest(
        @Parameter(description = "Tìm theo mã hóa đơn, họ tên hoặc số điện thoại khách hàng")
        String keyword,

        Long maNguoiDung,

        Long maVacXin,

        @Parameter(description = "Từ ngày (yyyy-MM-dd)")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate tuNgay,

        @Parameter(description = "Đến ngày (yyyy-MM-dd), tính cả ngày này")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate denNgay
) {
}
