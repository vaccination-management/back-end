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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vaccinationmanagement.dto.request.UpdateAccountRoleRequest;
import vaccinationmanagement.dto.request.UpdateAccountStatusRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.TaiKhoanChiTietResponse;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.service.AccountService;

@Tag(name = "Accounts", description = "Quản lý tài khoản (Admin)")
@RestController
@RequestMapping("/api/v1/accounts")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @Operation(summary = "Danh sách tài khoản, lọc theo từ khóa, vai trò, trạng thái")
    @GetMapping
    public PageResponse<TaiKhoanChiTietResponse> searchAccounts(
            @Parameter(description = "Tìm theo tên đăng nhập, email, họ tên, số điện thoại")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "Tên vai trò, ví dụ ADMIN, NV_Y_TE, NV_KHO, NV_TAI_CHINH, NV_HO_TRO, NGUOI_DUNG")
            @RequestParam(required = false) String vaiTro,
            @RequestParam(required = false) TrangThaiTaiKhoan trangThai,
            @ParameterObject
            @PageableDefault(size = 20, sort = "maTaiKhoan", direction = Sort.Direction.DESC) Pageable pageable) {
        return accountService.searchAccounts(keyword, vaiTro, trangThai, pageable);
    }

    @Operation(summary = "Chi tiết tài khoản kèm hồ sơ khách hàng hoặc nhân viên")
    @GetMapping("/{id}")
    public TaiKhoanChiTietResponse getAccountById(@PathVariable Long id) {
        return accountService.getAccountById(id);
    }

    @Operation(summary = "Khóa hoặc mở khóa tài khoản, khóa sẽ đăng xuất mọi thiết bị")
    @PatchMapping("/{id}/status")
    public TaiKhoanChiTietResponse updateAccountStatus(@PathVariable Long id,
                                                       @Valid @RequestBody UpdateAccountStatusRequest request,
                                                       @AuthenticationPrincipal Jwt jwt) {
        return accountService.updateAccountStatus(id, request, JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Đổi vai trò tài khoản, người dùng phải đăng nhập lại")
    @PatchMapping("/{id}/role")
    public TaiKhoanChiTietResponse updateAccountRole(@PathVariable Long id,
                                                     @Valid @RequestBody UpdateAccountRoleRequest request,
                                                     @AuthenticationPrincipal Jwt jwt) {
        return accountService.updateAccountRole(id, request, JwtService.getAccountId(jwt));
    }
}
