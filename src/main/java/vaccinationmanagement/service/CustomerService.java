package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.CreateCustomerAccountRequest;
import vaccinationmanagement.dto.request.NguoiDungRequest;
import vaccinationmanagement.dto.response.NguoiDungResponse;
import vaccinationmanagement.dto.response.PageResponse;

public interface CustomerService {

    PageResponse<NguoiDungResponse> searchCustomers(String keyword, Pageable pageable);

    NguoiDungResponse getCustomerById(Long maNguoiDung);

    NguoiDungResponse createCustomer(NguoiDungRequest request);

    NguoiDungResponse updateCustomer(Long maNguoiDung, NguoiDungRequest request);

    NguoiDungResponse updateMyCustomerProfile(Long maTaiKhoan, NguoiDungRequest request);

    void deleteCustomer(Long maNguoiDung);

    NguoiDungResponse createCustomerAccount(Long maNguoiDung, CreateCustomerAccountRequest request);
}
