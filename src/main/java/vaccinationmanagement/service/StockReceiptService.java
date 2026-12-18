package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.ExportStockRequest;
import vaccinationmanagement.dto.request.ImportStockRequest;
import vaccinationmanagement.dto.request.PhieuNhapXuatKhoSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.PhieuNhapXuatKhoResponse;

public interface StockReceiptService {

    PageResponse<PhieuNhapXuatKhoResponse> searchStockReceipts(PhieuNhapXuatKhoSearchRequest filter, Pageable pageable);

    PhieuNhapXuatKhoResponse getStockReceiptById(Long maPhieuKho);

    PhieuNhapXuatKhoResponse importStock(ImportStockRequest request, Long currentAccountId);

    PhieuNhapXuatKhoResponse exportStock(ExportStockRequest request, Long currentAccountId);
}
