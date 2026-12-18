package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.GiaoDichNhaCungCapRequest;
import vaccinationmanagement.dto.request.GiaoDichNhaCungCapSearchRequest;
import vaccinationmanagement.dto.response.GiaoDichNhaCungCapResponse;
import vaccinationmanagement.dto.response.PageResponse;

public interface SupplierTransactionService {

    PageResponse<GiaoDichNhaCungCapResponse> searchSupplierTransactions(GiaoDichNhaCungCapSearchRequest filter,
                                                                         Pageable pageable);

    GiaoDichNhaCungCapResponse getSupplierTransactionById(Long maGiaoDich);

    GiaoDichNhaCungCapResponse createSupplierTransaction(GiaoDichNhaCungCapRequest request, Long currentAccountId);

    GiaoDichNhaCungCapResponse updateSupplierTransaction(Long maGiaoDich, GiaoDichNhaCungCapRequest request);

    void deleteSupplierTransaction(Long maGiaoDich);
}
