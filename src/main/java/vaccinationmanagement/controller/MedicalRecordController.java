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
import vaccinationmanagement.dto.request.CreateMedicalRecordRequest;
import vaccinationmanagement.dto.request.HoSoBenhAnRequest;
import vaccinationmanagement.dto.request.HoSoBenhAnSearchRequest;
import vaccinationmanagement.dto.request.KeDonVacXinRequest;
import vaccinationmanagement.dto.request.LichSuTiemKeDonRequest;
import vaccinationmanagement.dto.response.HoSoBenhAnResponse;
import vaccinationmanagement.dto.response.LichSuTiemKeDonResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;
import vaccinationmanagement.service.MedicalRecordService;
import vaccinationmanagement.service.VaccinationHistoryService;

@Tag(name = "Medical records", description = "Hồ sơ bệnh án, lịch sử tiêm và kê đơn vắc xin")
@RestController
@RequestMapping("/api/v1/medical-records")
@RequiredArgsConstructor
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;
    private final VaccinationHistoryService vaccinationHistoryService;

    @Operation(summary = "Hồ sơ bệnh án của tôi")
    @PreAuthorize("hasRole('NGUOI_DUNG')")
    @GetMapping("/me")
    public HoSoBenhAnResponse getMyMedicalRecord(@AuthenticationPrincipal Jwt jwt) {
        return medicalRecordService.getMyMedicalRecord(JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Danh sách hồ sơ bệnh án, tìm theo mã khách hàng, họ tên, số điện thoại, email")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @GetMapping
    public PageResponse<HoSoBenhAnResponse> searchMedicalRecords(
            @ParameterObject HoSoBenhAnSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "maHoSo", direction = Sort.Direction.DESC) Pageable pageable) {
        return medicalRecordService.searchMedicalRecords(filter, pageable);
    }

    @Operation(summary = "Chi tiết hồ sơ bệnh án")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @GetMapping("/{id}")
    public HoSoBenhAnResponse getMedicalRecordById(@PathVariable Long id) {
        return medicalRecordService.getMedicalRecordById(id);
    }

    @Operation(summary = "Lập hồ sơ bệnh án cho khách hàng; mỗi khách một hồ sơ")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HoSoBenhAnResponse createMedicalRecord(@Valid @RequestBody CreateMedicalRecordRequest request,
                                                  @AuthenticationPrincipal Jwt jwt) {
        return medicalRecordService.createMedicalRecord(request, JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Sửa ngày lập và ghi chú của hồ sơ bệnh án")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @PutMapping("/{id}")
    public HoSoBenhAnResponse updateMedicalRecord(@PathVariable Long id,
                                                  @Valid @RequestBody HoSoBenhAnRequest request) {
        return medicalRecordService.updateMedicalRecord(id, request);
    }

    @Operation(summary = "Lịch sử tiêm và kê đơn của hồ sơ; khách chỉ xem được hồ sơ của mình")
    @PreAuthorize("hasAnyRole('NGUOI_DUNG', 'ADMIN', 'NV_Y_TE')")
    @GetMapping("/{id}/histories")
    public PageResponse<LichSuTiemKeDonResponse> searchVaccinationHistories(
            @PathVariable Long id,
            @RequestParam(required = false) LoaiBanGhi loaiBanGhi,
            @RequestParam(required = false) Long maVacXin,
            @AuthenticationPrincipal Jwt jwt,
            @ParameterObject
            @PageableDefault(size = 20, sort = "thoiGianTiem", direction = Sort.Direction.DESC) Pageable pageable) {
        return vaccinationHistoryService.searchVaccinationHistories(id, loaiBanGhi, maVacXin,
                JwtService.getAccountId(jwt), JwtService.hasRole(jwt, RoleNames.NGUOI_DUNG), pageable);
    }

    @Operation(summary = "Ghi nhận một mũi tiêm vào hồ sơ (tiêm nơi khác, nhập hồ sơ cũ); không trừ kho — mũi tiêm tại trung tâm dùng /registrations/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @PostMapping("/{id}/histories")
    @ResponseStatus(HttpStatus.CREATED)
    public LichSuTiemKeDonResponse createVaccinationHistory(@PathVariable Long id,
                                                            @Valid @RequestBody LichSuTiemKeDonRequest request,
                                                            @AuthenticationPrincipal Jwt jwt) {
        return vaccinationHistoryService.createVaccinationHistory(id, request, JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Kê đơn vắc xin cần tiêm và thời gian tiêm tiếp theo")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @PostMapping("/{id}/prescriptions")
    @ResponseStatus(HttpStatus.CREATED)
    public LichSuTiemKeDonResponse createVaccinePrescription(@PathVariable Long id,
                                                             @Valid @RequestBody KeDonVacXinRequest request,
                                                             @AuthenticationPrincipal Jwt jwt) {
        return vaccinationHistoryService.createVaccinePrescription(id, request, JwtService.getAccountId(jwt));
    }
}
