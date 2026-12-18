package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;
import vaccinationmanagement.entity.enumeration.LoaiPhieu;

import java.time.LocalDate;

public record PhieuNhapXuatKhoSearchRequest(
        @Parameter(description = "NHAP hoặc XUAT")
        LoaiPhieu loaiPhieu,

        Long maVacXin,

        Long maLoKho,

        @Parameter(description = "Từ ngày (yyyy-MM-dd)")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate tuNgay,

        @Parameter(description = "Đến ngày (yyyy-MM-dd), tính cả ngày này")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate denNgay
) {
}
