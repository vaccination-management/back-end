package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.NhaCungCapRequest;
import vaccinationmanagement.dto.response.NhaCungCapResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.NhaCungCap;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.NhaCungCapRepository;
import vaccinationmanagement.service.SupplierService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private static final List<String> SORTABLE_FIELDS = List.of("maNhaCungCap", "tenNhaCungCap");
    private static final String DUPLICATE_NAME = "Tên nhà cung cấp đã tồn tại";

    private final NhaCungCapRepository nhaCungCapRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NhaCungCapResponse> searchSuppliers(String keyword, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        return PageResponse.from(nhaCungCapRepository
                .searchSuppliers(QuerySupport.toLikePattern(keyword), pageable)
                .map(NhaCungCapResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public NhaCungCapResponse getSupplierById(Long maNhaCungCap) {
        return NhaCungCapResponse.fromEntity(findSupplierById(maNhaCungCap));
    }

    @Override
    @Transactional
    public NhaCungCapResponse createSupplier(NhaCungCapRequest request) {
        String tenNhaCungCap = request.tenNhaCungCap().trim();
        if (nhaCungCapRepository.existsActiveSupplierWithName(tenNhaCungCap)) {
            throw new ConflictException(DUPLICATE_NAME);
        }
        NhaCungCap nhaCungCap = new NhaCungCap();
        applySupplierFields(nhaCungCap, request, tenNhaCungCap);
        return NhaCungCapResponse.fromEntity(nhaCungCapRepository.save(nhaCungCap));
    }

    @Override
    @Transactional
    public NhaCungCapResponse updateSupplier(Long maNhaCungCap, NhaCungCapRequest request) {
        NhaCungCap nhaCungCap = findSupplierById(maNhaCungCap);
        String tenNhaCungCap = request.tenNhaCungCap().trim();
        if (nhaCungCapRepository.existsOtherActiveSupplierWithName(tenNhaCungCap, maNhaCungCap)) {
            throw new ConflictException(DUPLICATE_NAME);
        }
        applySupplierFields(nhaCungCap, request, tenNhaCungCap);
        return NhaCungCapResponse.fromEntity(nhaCungCap);
    }

    @Override
    @Transactional
    public void deleteSupplier(Long maNhaCungCap) {
        findSupplierById(maNhaCungCap).setThoiGianXoa(LocalDateTime.now());
    }

    private NhaCungCap findSupplierById(Long maNhaCungCap) {
        return nhaCungCapRepository.findActiveSupplierById(maNhaCungCap)
                .orElseThrow(() -> new ResourceNotFoundException("nhà cung cấp", maNhaCungCap));
    }

    private static void applySupplierFields(NhaCungCap nhaCungCap, NhaCungCapRequest request, String tenNhaCungCap) {
        String email = QuerySupport.blankToNull(request.email());
        nhaCungCap.setTenNhaCungCap(tenNhaCungCap);
        nhaCungCap.setSoDienThoai(QuerySupport.blankToNull(request.soDienThoai()));
        nhaCungCap.setEmail(email != null ? email.toLowerCase(Locale.ROOT) : null);
        nhaCungCap.setDiaChi(QuerySupport.blankToNull(request.diaChi()));
    }
}
