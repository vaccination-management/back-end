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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vaccinationmanagement.dto.request.CreateCustomerAccountRequest;
import vaccinationmanagement.dto.request.NguoiDungRequest;
import vaccinationmanagement.dto.response.NguoiDungResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.service.CustomerService;

@Tag(name = "Customers", description = "Quản lý khách hàng")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @Operation(summary = "Khách hàng tự cập nhật hồ sơ của mình")
    @PreAuthorize("hasRole('NGUOI_DUNG')")
    @PutMapping("/me")
    public NguoiDungResponse updateMyCustomerProfile(@AuthenticationPrincipal Jwt jwt,
                                                     @Valid @RequestBody NguoiDungRequest request) {
        return customerService.updateMyCustomerProfile(JwtService.getAccountId(jwt), request);
    }

    @Operation(summary = "Danh sách khách hàng, tìm theo họ tên, số điện thoại, email, tên đăng nhập")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @GetMapping
    public PageResponse<NguoiDungResponse> searchCustomers(
            @Parameter(description = "Họ tên, số điện thoại, email hoặc tên đăng nhập")
            @RequestParam(required = false) String keyword,
            @ParameterObject
            @PageableDefault(size = 20, sort = "maNguoiDung", direction = Sort.Direction.DESC) Pageable pageable) {
        return customerService.searchCustomers(keyword, pageable);
    }

    @Operation(summary = "Chi tiết khách hàng")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @GetMapping("/{id}")
    public NguoiDungResponse getCustomerById(@PathVariable Long id) {
        return customerService.getCustomerById(id);
    }

    @Operation(summary = "Tạo khách hàng tại quầy, không kèm tài khoản")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NguoiDungResponse createCustomer(@Valid @RequestBody NguoiDungRequest request) {
        return customerService.createCustomer(request);
    }

    @Operation(summary = "Cập nhật thông tin khách hàng")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @PutMapping("/{id}")
    public NguoiDungResponse updateCustomer(@PathVariable Long id, @Valid @RequestBody NguoiDungRequest request) {
        return customerService.updateCustomer(id, request);
    }

    @Operation(summary = "Tạo tài khoản đăng nhập cho khách tại quầy, gửi email để khách tự đặt mật khẩu")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO')")
    @PostMapping("/{id}/account")
    @ResponseStatus(HttpStatus.CREATED)
    public NguoiDungResponse createCustomerAccount(@PathVariable Long id,
                                                   @Valid @RequestBody CreateCustomerAccountRequest request) {
        return customerService.createCustomerAccount(id, request);
    }

    @Operation(summary = "Xóa khách hàng chưa có dữ liệu tiêm chủng, xóa luôn tài khoản nếu có")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
    }
}
