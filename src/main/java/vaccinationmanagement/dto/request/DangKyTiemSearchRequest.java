package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;

import java.time.LocalDate;

public record DangKyTiemSearchRequest(
        @Parameter(description = "Tìm theo họ tên hoặc số điện thoại khách")
        String keyword,

        TrangThaiDangKy trangThai,

        Long maVacXin,

        Long maLichTiem,

        @Parameter(description = "Đăng ký từ ngày (yyyy-MM-dd)")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate tuNgay,

        @Parameter(description = "Đăng ký đến ngày (yyyy-MM-dd), tính cả ngày này")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate denNgay
) {
}
