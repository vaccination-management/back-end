package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.ExportStockRequest;
import vaccinationmanagement.dto.request.ImportStockRequest;
import vaccinationmanagement.dto.request.PhieuNhapXuatKhoSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.PhieuNhapXuatKhoResponse;

public interface StockReceiptService {

    record StockReceiptResult(PhieuNhapXuatKhoResponse phieu, boolean replayed) {
    }

    PageResponse<PhieuNhapXuatKhoResponse> searchStockReceipts(PhieuNhapXuatKhoSearchRequest filter, Pageable pageable);

    PhieuNhapXuatKhoResponse getStockReceiptById(Long maPhieuKho);

    StockReceiptResult importStock(ImportStockRequest request, String idempotencyKey, Long currentAccountId);

    StockReceiptResult exportStock(ExportStockRequest request, String idempotencyKey, Long currentAccountId);
}
