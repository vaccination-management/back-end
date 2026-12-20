package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record ThacMacTuVanSearchRequest(
        @Parameter(description = "Tìm theo nội dung câu hỏi, câu trả lời, email hoặc họ tên người hỏi")
        String keyword,

        Long maNguoiDung,

        @Parameter(description = "true: đã trả lời, false: chưa trả lời")
        Boolean daTraLoi,

        Boolean laCauHoiThuongGap,

        @Parameter(description = "Ngày hỏi từ (yyyy-MM-dd)")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate tuNgay,

        @Parameter(description = "Ngày hỏi đến (yyyy-MM-dd), tính cả ngày này")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate denNgay
) {
}
