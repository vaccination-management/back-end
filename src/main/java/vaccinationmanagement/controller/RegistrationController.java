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
import vaccinationmanagement.dto.request.CompleteRegistrationRequest;
import vaccinationmanagement.dto.request.DangKyTiemRequest;
import vaccinationmanagement.dto.request.DangKyTiemSearchRequest;
import vaccinationmanagement.dto.request.RescheduleRegistrationRequest;
import vaccinationmanagement.dto.response.DangKyTiemResponse;
import vaccinationmanagement.dto.response.KhoVacXinResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;
import vaccinationmanagement.service.RegistrationService;

import java.util.List;

@Tag(name = "Registrations", description = "Đăng ký tiêm chủng")
@RestController
@RequestMapping("/api/v1/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;

    @Operation(summary = "Đăng ký tiêm theo vắc xin hoặc theo đợt tiêm; nhân viên đăng ký hộ thì gửi kèm maNguoiDung")
    @PreAuthorize("hasAnyRole('NGUOI_DUNG', 'ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DangKyTiemResponse createRegistration(@Valid @RequestBody DangKyTiemRequest request,
                                                 @AuthenticationPrincipal Jwt jwt) {
        return registrationService.createRegistration(request, JwtService.getAccountId(jwt), isCustomer(jwt));
    }

    @Operation(summary = "Đăng ký tiêm của tôi")
    @PreAuthorize("hasRole('NGUOI_DUNG')")
    @GetMapping("/me")
    public PageResponse<DangKyTiemResponse> getMyRegistrations(
            @RequestParam(required = false) TrangThaiDangKy trangThai,
            @AuthenticationPrincipal Jwt jwt,
            @ParameterObject
            @PageableDefault(size = 20, sort = "ngayDangKy", direction = Sort.Direction.DESC) Pageable pageable) {
        return registrationService.getMyRegistrations(JwtService.getAccountId(jwt), trangThai, pageable);
    }

    @Operation(summary = "Danh sách đăng ký tiêm, lọc theo khách, trạng thái, vắc xin, đợt tiêm, ngày đăng ký")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE', 'NV_HO_TRO')")
    @GetMapping
    public PageResponse<DangKyTiemResponse> searchRegistrations(
            @ParameterObject DangKyTiemSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "ngayDangKy", direction = Sort.Direction.DESC) Pageable pageable) {
        return registrationService.searchRegistrations(filter, pageable);
    }

    @Operation(summary = "Chi tiết đăng ký; khách chỉ xem được đăng ký của mình")
    @PreAuthorize("hasAnyRole('NGUOI_DUNG', 'ADMIN', 'NV_Y_TE', 'NV_HO_TRO')")
    @GetMapping("/{id}")
    public DangKyTiemResponse getRegistrationById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return registrationService.getRegistrationById(id, JwtService.getAccountId(jwt), isCustomer(jwt));
    }

    @Operation(summary = "Hủy đăng ký đang chờ hoặc đã xác nhận; khách chỉ hủy được đăng ký của mình")
    @PreAuthorize("hasAnyRole('NGUOI_DUNG', 'ADMIN', 'NV_Y_TE', 'NV_HO_TRO')")
    @PatchMapping("/{id}/cancel")
    public DangKyTiemResponse cancelRegistration(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return registrationService.cancelRegistration(id, JwtService.getAccountId(jwt), isCustomer(jwt));
    }

    @Operation(summary = "Đổi sang đợt tiêm khác (hoặc chọn đợt cho đăng ký theo vắc xin); cần xác nhận lại")
    @PreAuthorize("hasAnyRole('NGUOI_DUNG', 'ADMIN', 'NV_Y_TE', 'NV_HO_TRO')")
    @PatchMapping("/{id}/reschedule")
    public DangKyTiemResponse rescheduleRegistration(@PathVariable Long id,
                                                     @Valid @RequestBody RescheduleRegistrationRequest request,
                                                     @AuthenticationPrincipal Jwt jwt) {
        return registrationService.rescheduleRegistration(id, request, JwtService.getAccountId(jwt), isCustomer(jwt));
    }

    @Operation(summary = "Xác nhận đăng ký đang chờ")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE', 'NV_HO_TRO')")
    @PatchMapping("/{id}/confirm")
    public DangKyTiemResponse confirmRegistration(@PathVariable Long id) {
        return registrationService.confirmRegistration(id);
    }

    @Operation(summary = "Các lô còn hạn dùng được cho đăng ký, hết hạn sớm nhất trước; dùng để chọn maLoKho khi ghi nhận đã tiêm")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @GetMapping("/{id}/usable-lots")
    public List<KhoVacXinResponse> getUsableLotsForRegistration(@PathVariable Long id) {
        return registrationService.getUsableLotsForRegistration(id);
    }

    @Operation(summary = "Đánh dấu khách vắng mặt khi đợt tiêm đã diễn ra; hệ thống cũng tự đánh dấu sau thời gian chờ")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE', 'NV_HO_TRO')")
    @PatchMapping("/{id}/no-show")
    public DangKyTiemResponse markRegistrationNoShow(@PathVariable Long id) {
        return registrationService.markRegistrationNoShow(id);
    }

    @Operation(summary = "Ghi nhận đã tiêm: xuất kho, tạo lịch sử tiêm; bắt buộc maLoKho khi vắc xin có từ 2 lô còn hạn")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @PatchMapping("/{id}/complete")
    public DangKyTiemResponse completeRegistration(@PathVariable Long id,
                                                   @Valid @RequestBody(required = false) CompleteRegistrationRequest request,
                                                   @AuthenticationPrincipal Jwt jwt) {
        CompleteRegistrationRequest body = request != null ? request : new CompleteRegistrationRequest(null, null, null, null);
        return registrationService.completeRegistration(id, body, JwtService.getAccountId(jwt));
    }

    private static boolean isCustomer(Jwt jwt) {
        return JwtService.hasRole(jwt, RoleNames.NGUOI_DUNG);
    }
}
