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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vaccinationmanagement.dto.request.AnswerConsultationRequest;
import vaccinationmanagement.dto.request.ThacMacTuVanRequest;
import vaccinationmanagement.dto.request.ThacMacTuVanSearchRequest;
import vaccinationmanagement.dto.request.UpdateConsultationFaqRequest;
import vaccinationmanagement.dto.response.CauHoiThuongGapResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.ThacMacTuVanResponse;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;
import vaccinationmanagement.service.ConsultationService;

@Tag(name = "Consultations", description = "Hỏi đáp, tư vấn và câu hỏi thường gặp")
@RestController
@RequestMapping("/api/v1/consultations")
@RequiredArgsConstructor
public class ConsultationController {

    private final ConsultationService consultationService;

    @Operation(summary = "Gửi câu hỏi; khách chưa đăng nhập phải nhập email, khách đã đăng nhập gửi kèm token để gắn câu hỏi vào tài khoản")
    @SecurityRequirements
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ThacMacTuVanResponse createConsultation(@Valid @RequestBody ThacMacTuVanRequest request,
                                                   @AuthenticationPrincipal Jwt jwt) {
        Long customerAccountId = jwt != null && JwtService.hasRole(jwt, RoleNames.NGUOI_DUNG)
                ? JwtService.getAccountId(jwt)
                : null;
        return consultationService.createConsultation(request, customerAccountId);
    }

    @Operation(summary = "Câu hỏi thường gặp (chỉ câu hỏi và câu trả lời, không có thông tin người hỏi)")
    @SecurityRequirements
    @GetMapping("/faq")
    public PageResponse<CauHoiThuongGapResponse> searchFrequentlyAskedQuestions(
            @RequestParam(required = false) String keyword,
            @ParameterObject
            @PageableDefault(size = 20, sort = "thoiGianTraLoi", direction = Sort.Direction.DESC) Pageable pageable) {
        return consultationService.searchFrequentlyAskedQuestions(keyword, pageable);
    }

    @Operation(summary = "Câu hỏi của tôi")
    @PreAuthorize("hasRole('NGUOI_DUNG')")
    @GetMapping("/me")
    public PageResponse<ThacMacTuVanResponse> getMyConsultations(
            @AuthenticationPrincipal Jwt jwt,
            @ParameterObject
            @PageableDefault(size = 20, sort = "ngayTao", direction = Sort.Direction.DESC) Pageable pageable) {
        return consultationService.getMyConsultations(JwtService.getAccountId(jwt), pageable);
    }

    @Operation(summary = "Danh sách câu hỏi, lọc theo nội dung, người hỏi, đã/chưa trả lời, FAQ, khoảng ngày")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @GetMapping
    public PageResponse<ThacMacTuVanResponse> searchConsultations(
            @ParameterObject ThacMacTuVanSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "ngayTao", direction = Sort.Direction.DESC) Pageable pageable) {
        return consultationService.searchConsultations(filter, pageable);
    }

    @Operation(summary = "Chi tiết câu hỏi")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @GetMapping("/{id}")
    public ThacMacTuVanResponse getConsultationById(@PathVariable Long id) {
        return consultationService.getConsultationById(id);
    }

    @Operation(summary = "Trả lời (hoặc sửa câu trả lời) và gửi email cho người hỏi")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @PatchMapping("/{id}/answer")
    public ThacMacTuVanResponse answerConsultation(@PathVariable Long id,
                                                   @Valid @RequestBody AnswerConsultationRequest request,
                                                   @AuthenticationPrincipal Jwt jwt) {
        return consultationService.answerConsultation(id, request, JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Đưa vào hoặc bỏ khỏi câu hỏi thường gặp; chỉ câu hỏi đã trả lời mới đưa vào được")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_HO_TRO', 'NV_Y_TE')")
    @PatchMapping("/{id}/faq")
    public ThacMacTuVanResponse updateConsultationFaq(@PathVariable Long id,
                                                      @Valid @RequestBody UpdateConsultationFaqRequest request) {
        return consultationService.updateConsultationFaq(id, request);
    }

    @Operation(summary = "Xóa mềm câu hỏi")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteConsultation(@PathVariable Long id) {
        consultationService.deleteConsultation(id);
    }
}
