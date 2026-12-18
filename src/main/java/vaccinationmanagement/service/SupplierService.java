package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.NhaCungCapRequest;
import vaccinationmanagement.dto.response.NhaCungCapResponse;
import vaccinationmanagement.dto.response.PageResponse;

public interface SupplierService {

    PageResponse<NhaCungCapResponse> searchSuppliers(String keyword, Pageable pageable);

    NhaCungCapResponse getSupplierById(Long maNhaCungCap);

    NhaCungCapResponse createSupplier(NhaCungCapRequest request);

    NhaCungCapResponse updateSupplier(Long maNhaCungCap, NhaCungCapRequest request);

    void deleteSupplier(Long maNhaCungCap);
}
