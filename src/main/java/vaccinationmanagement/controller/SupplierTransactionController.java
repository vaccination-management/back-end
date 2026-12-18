package vaccinationmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vaccinationmanagement.dto.request.GiaoDichNhaCungCapRequest;
import vaccinationmanagement.dto.request.GiaoDichNhaCungCapSearchRequest;
import vaccinationmanagement.dto.response.GiaoDichNhaCungCapResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.service.SupplierTransactionService;

@Tag(name = "Supplier transactions", description = "Giao dịch mua vắc xin với nhà cung cấp")
@RestController
@RequestMapping("/api/v1/supplier-transactions")
@PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH')")
@RequiredArgsConstructor
public class SupplierTransactionController {

    private final SupplierTransactionService supplierTransactionService;

    @Operation(summary = "Danh sách giao dịch, lọc theo mã hóa đơn, nhà cung cấp, vắc xin, khoảng ngày")
    @GetMapping
    public PageResponse<GiaoDichNhaCungCapResponse> searchSupplierTransactions(
            @ParameterObject GiaoDichNhaCungCapSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "ngayGiaoDich", direction = Sort.Direction.DESC) Pageable pageable) {
        return supplierTransactionService.searchSupplierTransactions(filter, pageable);
    }

    @Operation(summary = "Chi tiết giao dịch")
    @GetMapping("/{id}")
    public GiaoDichNhaCungCapResponse getSupplierTransactionById(@PathVariable Long id) {
        return supplierTransactionService.getSupplierTransactionById(id);
    }

    @Operation(summary = "Thêm giao dịch; gia là tổng giá trị hóa đơn")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GiaoDichNhaCungCapResponse createSupplierTransaction(@Valid @RequestBody GiaoDichNhaCungCapRequest request,
                                                                @AuthenticationPrincipal Jwt jwt) {
        return supplierTransactionService.createSupplierTransaction(request, JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Sửa giao dịch")
    @PutMapping("/{id}")
    public GiaoDichNhaCungCapResponse updateSupplierTransaction(@PathVariable Long id,
                                                                @Valid @RequestBody GiaoDichNhaCungCapRequest request) {
        return supplierTransactionService.updateSupplierTransaction(id, request);
    }

    @Operation(summary = "Xóa mềm giao dịch")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSupplierTransaction(@PathVariable Long id) {
        supplierTransactionService.deleteSupplierTransaction(id);
    }
}
