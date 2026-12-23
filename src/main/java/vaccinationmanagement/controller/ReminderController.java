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
import vaccinationmanagement.dto.request.NhacLichTiemRequest;
import vaccinationmanagement.dto.request.NhacLichTiemSearchRequest;
import vaccinationmanagement.dto.response.NhacLichTiemResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.service.ReminderService;

@Tag(name = "Reminders", description = "Nhắc lịch tiêm qua email")
@RestController
@RequestMapping("/api/v1/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @Operation(summary = "Nhắc lịch tiêm của tôi")
    @PreAuthorize("hasRole('NGUOI_DUNG')")
    @GetMapping("/me")
    public PageResponse<NhacLichTiemResponse> getMyReminders(
            @AuthenticationPrincipal Jwt jwt,
            @ParameterObject
            @PageableDefault(size = 20, sort = "thoiGianGui", direction = Sort.Direction.DESC) Pageable pageable) {
        return reminderService.getMyReminders(JwtService.getAccountId(jwt), pageable);
    }

    @Operation(summary = "Danh sách nhắc lịch, lọc theo khách, email, trạng thái gửi, khoảng ngày gửi")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @GetMapping
    public PageResponse<NhacLichTiemResponse> searchReminders(
            @ParameterObject NhacLichTiemSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "thoiGianGui", direction = Sort.Direction.DESC) Pageable pageable) {
        return reminderService.searchReminders(filter, pageable);
    }

    @Operation(summary = "Chi tiết nhắc lịch")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @GetMapping("/{id}")
    public NhacLichTiemResponse getReminderById(@PathVariable Long id) {
        return reminderService.getReminderById(id);
    }

    @Operation(summary = "Tạo nhắc lịch; hệ thống tự gửi khi đến thời gian gửi")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NhacLichTiemResponse createReminder(@Valid @RequestBody NhacLichTiemRequest request,
                                               @AuthenticationPrincipal Jwt jwt) {
        return reminderService.createReminder(request, JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Sửa nhắc lịch chưa gửi; nhắc lịch gửi thất bại quay về chờ gửi")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @PutMapping("/{id}")
    public NhacLichTiemResponse updateReminder(@PathVariable Long id,
                                               @Valid @RequestBody NhacLichTiemRequest request) {
        return reminderService.updateReminder(id, request);
    }

    @Operation(summary = "Xóa mềm nhắc lịch")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReminder(@PathVariable Long id) {
        reminderService.deleteReminder(id);
    }

    @Operation(summary = "Gửi ngay email nhắc lịch (lịch sử tiêm, mũi sắp tới, giá dự kiến); kết quả ở trangThaiGui")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @PostMapping("/{id}/send")
    public NhacLichTiemResponse sendReminder(@PathVariable Long id) {
        return reminderService.sendReminder(id);
    }
}
