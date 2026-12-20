package vaccinationmanagement.service;

import vaccinationmanagement.dto.request.ThongKeRequest;
import vaccinationmanagement.dto.request.ThongKeTonKhoRequest;
import vaccinationmanagement.dto.response.ThongKeDoanhThuResponse;
import vaccinationmanagement.dto.response.ThongKeTiemChungResponse;
import vaccinationmanagement.dto.response.ThongKeTonKhoResponse;
import vaccinationmanagement.dto.response.ThongKeTongQuanResponse;

public interface StatisticsService {

    ThongKeTongQuanResponse getOverviewStatistics();

    ThongKeDoanhThuResponse getRevenueStatistics(ThongKeRequest request);

    ThongKeTiemChungResponse getVaccinationStatistics(ThongKeRequest request);

    ThongKeTonKhoResponse getInventoryStatistics(ThongKeTonKhoRequest request);
}
