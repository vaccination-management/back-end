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
import vaccinationmanagement.dto.request.GiaoDichKhachHangRequest;
import vaccinationmanagement.dto.request.GiaoDichKhachHangSearchRequest;
import vaccinationmanagement.dto.response.GiaoDichKhachHangResponse;
import vaccinationmanagement.dto.response.KhachHangThuTienResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.service.CustomerTransactionService;

import java.util.List;

@Tag(name = "Customer transactions", description = "Giao dịch thanh toán vắc xin của khách hàng")
@RestController
@RequestMapping("/api/v1/customer-transactions")
@RequiredArgsConstructor
public class CustomerTransactionController {

    private final CustomerTransactionService customerTransactionService;

    @Operation(summary = "Giao dịch của tôi")
    @PreAuthorize("hasRole('NGUOI_DUNG')")
    @GetMapping("/me")
    public PageResponse<GiaoDichKhachHangResponse> getMyCustomerTransactions(
            @AuthenticationPrincipal Jwt jwt,
            @ParameterObject
            @PageableDefault(size = 20, sort = "ngayGiaoDich", direction = Sort.Direction.DESC) Pageable pageable) {
        return customerTransactionService.getMyCustomerTransactions(JwtService.getAccountId(jwt), pageable);
    }

    @Operation(summary = "Danh sách giao dịch, lọc theo mã hóa đơn, khách hàng, vắc xin, khoảng ngày")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH')")
    @GetMapping
    public PageResponse<GiaoDichKhachHangResponse> searchCustomerTransactions(
            @ParameterObject GiaoDichKhachHangSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "ngayGiaoDich", direction = Sort.Direction.DESC) Pageable pageable) {
        return customerTransactionService.searchCustomerTransactions(filter, pageable);
    }

    @Operation(summary = "Khách hàng có thể chọn khi thu tiền (mã, họ tên, số điện thoại, email)")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH')")
    @GetMapping("/lookups/customers")
    public List<KhachHangThuTienResponse> getPayingCustomers() {
        return customerTransactionService.getPayingCustomers();
    }

    @Operation(summary = "Chi tiết giao dịch (dùng để in biên lai)")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH')")
    @GetMapping("/{id}")
    public GiaoDichKhachHangResponse getCustomerTransactionById(@PathVariable Long id) {
        return customerTransactionService.getCustomerTransactionById(id);
    }

    @Operation(summary = "Thu tiền: ghi nhận giao dịch; tự tính tổng tiền và tự sinh mã hóa đơn nếu bỏ trống")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GiaoDichKhachHangResponse createCustomerTransaction(@Valid @RequestBody GiaoDichKhachHangRequest request,
                                                               @AuthenticationPrincipal Jwt jwt) {
        return customerTransactionService.createCustomerTransaction(request, JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Sửa giao dịch")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH')")
    @PutMapping("/{id}")
    public GiaoDichKhachHangResponse updateCustomerTransaction(@PathVariable Long id,
                                                               @Valid @RequestBody GiaoDichKhachHangRequest request) {
        return customerTransactionService.updateCustomerTransaction(id, request);
    }

    @Operation(summary = "Xóa mềm giao dịch")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCustomerTransaction(@PathVariable Long id) {
        customerTransactionService.deleteCustomerTransaction(id);
    }
}
