package vaccinationmanagement.dto.response;

import vaccinationmanagement.dto.request.KyThongKe;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ThongKeDoanhThuResponse(
        LocalDate tuNgay,
        LocalDate denNgay,
        KyThongKe nhomTheo,
        BigDecimal tongDoanhThu,
        BigDecimal tongChiPhi,
        BigDecimal chenhLech,
        long soGiaoDich,
        List<KyDoanhThu> theoKy,
        List<DoanhThuVacXin> theoVacXin
) {

    public record KyDoanhThu(
            String ky,
            LocalDate tuNgay,
            LocalDate denNgay,
            BigDecimal doanhThu,
            BigDecimal chiPhi,
            BigDecimal chenhLech,
            long soGiaoDich
    ) {
    }

    public record DoanhThuVacXin(
            Long maVacXin,
            String tenVacXin,
            long soLuong,
            BigDecimal doanhThu
    ) {
    }
}
