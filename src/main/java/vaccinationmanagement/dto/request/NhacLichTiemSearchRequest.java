package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;
import vaccinationmanagement.entity.enumeration.TrangThaiGui;

import java.time.LocalDate;

public record NhacLichTiemSearchRequest(
        @Parameter(description = "Tìm theo họ tên, số điện thoại khách hàng hoặc email nhận")
        String keyword,

        TrangThaiGui trangThaiGui,

        @Parameter(description = "true: chỉ nhắc lịch hệ thống tự tạo, false: chỉ nhắc lịch nhân viên tạo")
        Boolean tuDong,

        Long maNguoiDung,

        @Parameter(description = "Thời gian gửi từ ngày (yyyy-MM-dd)")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate tuNgay,

        @Parameter(description = "Thời gian gửi đến ngày (yyyy-MM-dd), tính cả ngày này")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate denNgay
) {
}
