package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.GiaoDichKhachHangRequest;
import vaccinationmanagement.dto.request.GiaoDichKhachHangSearchRequest;
import vaccinationmanagement.dto.response.GiaoDichKhachHangResponse;
import vaccinationmanagement.dto.response.KhachHangThuTienResponse;
import vaccinationmanagement.dto.response.PageResponse;

import java.util.List;

public interface CustomerTransactionService {

    PageResponse<GiaoDichKhachHangResponse> searchCustomerTransactions(GiaoDichKhachHangSearchRequest filter,
                                                                       Pageable pageable);

    GiaoDichKhachHangResponse getCustomerTransactionById(Long maGiaoDich);

    PageResponse<GiaoDichKhachHangResponse> getMyCustomerTransactions(Long currentAccountId, Pageable pageable);

    GiaoDichKhachHangResponse createCustomerTransaction(GiaoDichKhachHangRequest request, Long currentAccountId);

    GiaoDichKhachHangResponse updateCustomerTransaction(Long maGiaoDich, GiaoDichKhachHangRequest request);

    void deleteCustomerTransaction(Long maGiaoDich);

    List<KhachHangThuTienResponse> getPayingCustomers();
}
