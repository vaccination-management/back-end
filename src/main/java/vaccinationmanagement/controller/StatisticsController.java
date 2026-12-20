package vaccinationmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vaccinationmanagement.dto.request.ThongKeRequest;
import vaccinationmanagement.dto.request.ThongKeTonKhoRequest;
import vaccinationmanagement.dto.response.ThongKeDoanhThuResponse;
import vaccinationmanagement.dto.response.ThongKeTiemChungResponse;
import vaccinationmanagement.dto.response.ThongKeTonKhoResponse;
import vaccinationmanagement.dto.response.ThongKeTongQuanResponse;
import vaccinationmanagement.service.StatisticsService;

@Tag(name = "Statistics", description = "Thống kê tổng quan, doanh thu, tiêm chủng, tồn kho")
@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @Operation(summary = "Số liệu tổng quan cho trang chủ quản trị")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/overview")
    public ThongKeTongQuanResponse getOverviewStatistics() {
        return statisticsService.getOverviewStatistics();
    }

    @Operation(summary = "Doanh thu (giao dịch khách hàng) và chi phí (giao dịch nhà cung cấp) theo ngày/tháng/năm, doanh thu theo vắc xin")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH')")
    @GetMapping("/revenue")
    public ThongKeDoanhThuResponse getRevenueStatistics(@ParameterObject ThongKeRequest request) {
        return statisticsService.getRevenueStatistics(request);
    }

    @Operation(summary = "Số mũi tiêm theo kỳ và theo vắc xin, số người được tiêm, đăng ký theo trạng thái, phản hồi sau tiêm")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE', 'NV_TAI_CHINH')")
    @GetMapping("/vaccinations")
    public ThongKeTiemChungResponse getVaccinationStatistics(@ParameterObject ThongKeRequest request) {
        return statisticsService.getVaccinationStatistics(request);
    }

    @Operation(summary = "Tồn kho theo vắc xin (khả dụng, hết hạn), nhập/xuất trong kỳ, số lô sắp hết hàng/hết hạn")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_KHO', 'NV_TAI_CHINH')")
    @GetMapping("/inventory")
    public ThongKeTonKhoResponse getInventoryStatistics(@Valid @ParameterObject ThongKeTonKhoRequest request) {
        return statisticsService.getInventoryStatistics(request);
    }
}
