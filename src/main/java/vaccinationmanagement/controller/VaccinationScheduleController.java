package vaccinationmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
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
import vaccinationmanagement.dto.request.LichTiemChungRequest;
import vaccinationmanagement.dto.request.LichTiemChungSearchRequest;
import vaccinationmanagement.dto.response.DangKyTheoLichResponse;
import vaccinationmanagement.dto.response.LichTiemChungResponse;
import vaccinationmanagement.dto.response.NhanVienPhuTrachResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;
import vaccinationmanagement.service.VaccinationScheduleService;

import java.util.List;

@Tag(name = "Vaccination schedules", description = "Lịch tiêm chủng")
@RestController
@RequestMapping("/api/v1/vaccination-schedules")
@RequiredArgsConstructor
public class VaccinationScheduleController {

    private final VaccinationScheduleService vaccinationScheduleService;

    @Operation(summary = "Tra cứu lịch tiêm (mặc định từ hôm nay), kèm giá và số chỗ còn lại")
    @SecurityRequirements
    @GetMapping
    public PageResponse<LichTiemChungResponse> searchSchedules(
            @ParameterObject LichTiemChungSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "thoiGianTiem", direction = Sort.Direction.ASC) Pageable pageable) {
        return vaccinationScheduleService.searchSchedules(filter, pageable);
    }

    @Operation(summary = "Nhân viên y tế đang hoạt động có thể phụ trách lịch tiêm")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @GetMapping("/lookups/medical-staff")
    public List<NhanVienPhuTrachResponse> getScheduleMedicalStaff() {
        return vaccinationScheduleService.getScheduleMedicalStaff();
    }

    @Operation(summary = "Chi tiết lịch tiêm")
    @SecurityRequirements
    @GetMapping("/{id}")
    public LichTiemChungResponse getScheduleById(@PathVariable Long id) {
        return vaccinationScheduleService.getScheduleById(id);
    }

    @Operation(summary = "Lập lịch tiêm")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LichTiemChungResponse createSchedule(@Valid @RequestBody LichTiemChungRequest request) {
        return vaccinationScheduleService.createSchedule(request);
    }

    @Operation(summary = "Sửa lịch tiêm chưa diễn ra")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @PutMapping("/{id}")
    public LichTiemChungResponse updateSchedule(@PathVariable Long id, @Valid @RequestBody LichTiemChungRequest request) {
        return vaccinationScheduleService.updateSchedule(id, request);
    }

    @Operation(summary = "Xóa mềm lịch tiêm chưa diễn ra và chưa có người đăng ký")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSchedule(@PathVariable Long id) {
        vaccinationScheduleService.deleteSchedule(id);
    }

    @Operation(summary = "Danh sách người đăng ký đợt tiêm")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @GetMapping("/{id}/registrations")
    public PageResponse<DangKyTheoLichResponse> getScheduleRegistrations(
            @PathVariable Long id,
            @RequestParam(required = false) TrangThaiDangKy trangThai,
            @ParameterObject
            @PageableDefault(size = 50, sort = "ngayDangKy", direction = Sort.Direction.ASC) Pageable pageable) {
        return vaccinationScheduleService.getScheduleRegistrations(id, trangThai, pageable);
    }
}
