package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record PhanHoiSauTiemSearchRequest(
        @Parameter(description = "Tìm theo họ tên, số điện thoại khách hàng hoặc nội dung triệu chứng")
        String keyword,

        Long maNguoiDung,

        Long maVacXin,

        @Parameter(description = "Lô vắc xin của mũi tiêm (dùng khi truy vết, thu hồi lô)")
        Long maLoKho,

        @Parameter(description = "Ngày gửi từ (yyyy-MM-dd)")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate tuNgay,

        @Parameter(description = "Ngày gửi đến (yyyy-MM-dd), tính cả ngày này")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate denNgay
) {
}
