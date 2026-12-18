package vaccinationmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vaccinationmanagement.dto.request.NhaCungCapRequest;
import vaccinationmanagement.dto.response.NhaCungCapResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.service.SupplierService;

@Tag(name = "Suppliers", description = "Nhà cung cấp vắc xin")
@RestController
@RequestMapping("/api/v1/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @Operation(summary = "Danh sách nhà cung cấp, tìm theo tên, số điện thoại, email, địa chỉ")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH', 'NV_KHO')")
    @GetMapping
    public PageResponse<NhaCungCapResponse> searchSuppliers(
            @Parameter(description = "Tên, số điện thoại, email hoặc địa chỉ")
            @RequestParam(required = false) String keyword,
            @ParameterObject
            @PageableDefault(size = 20, sort = "tenNhaCungCap", direction = Sort.Direction.ASC) Pageable pageable) {
        return supplierService.searchSuppliers(keyword, pageable);
    }

    @Operation(summary = "Chi tiết nhà cung cấp")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH', 'NV_KHO')")
    @GetMapping("/{id}")
    public NhaCungCapResponse getSupplierById(@PathVariable Long id) {
        return supplierService.getSupplierById(id);
    }

    @Operation(summary = "Thêm nhà cung cấp")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NhaCungCapResponse createSupplier(@Valid @RequestBody NhaCungCapRequest request) {
        return supplierService.createSupplier(request);
    }

    @Operation(summary = "Cập nhật nhà cung cấp")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH')")
    @PutMapping("/{id}")
    public NhaCungCapResponse updateSupplier(@PathVariable Long id, @Valid @RequestBody NhaCungCapRequest request) {
        return supplierService.updateSupplier(id, request);
    }

    @Operation(summary = "Xóa mềm nhà cung cấp, các giao dịch cũ vẫn giữ nguyên")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSupplier(@PathVariable Long id) {
        supplierService.deleteSupplier(id);
    }
}
