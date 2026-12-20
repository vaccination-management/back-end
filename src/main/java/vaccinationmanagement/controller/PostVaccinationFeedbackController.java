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
import vaccinationmanagement.dto.request.PhanHoiSauTiemRequest;
import vaccinationmanagement.dto.request.PhanHoiSauTiemSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.PhanHoiSauTiemResponse;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.service.PostVaccinationFeedbackService;

@Tag(name = "Post-vaccination feedbacks", description = "Phản hồi tình trạng sức khỏe sau tiêm")
@RestController
@RequestMapping("/api/v1/post-vaccination-feedbacks")
@RequiredArgsConstructor
public class PostVaccinationFeedbackController {

    private final PostVaccinationFeedbackService postVaccinationFeedbackService;

    @Operation(summary = "Gửi phản hồi sau tiêm; chọn maChiTiet để lấy thông tin mũi tiêm từ lịch sử")
    @PreAuthorize("hasRole('NGUOI_DUNG')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PhanHoiSauTiemResponse createPostVaccinationFeedback(@Valid @RequestBody PhanHoiSauTiemRequest request,
                                                                @AuthenticationPrincipal Jwt jwt) {
        return postVaccinationFeedbackService.createPostVaccinationFeedback(request, JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Phản hồi sau tiêm của tôi")
    @PreAuthorize("hasRole('NGUOI_DUNG')")
    @GetMapping("/me")
    public PageResponse<PhanHoiSauTiemResponse> getMyPostVaccinationFeedbacks(
            @AuthenticationPrincipal Jwt jwt,
            @ParameterObject
            @PageableDefault(size = 20, sort = "ngayGui", direction = Sort.Direction.DESC) Pageable pageable) {
        return postVaccinationFeedbackService.getMyPostVaccinationFeedbacks(JwtService.getAccountId(jwt), pageable);
    }

    @Operation(summary = "Danh sách phản hồi sau tiêm, lọc theo khách, vắc xin, lô, khoảng ngày gửi")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE', 'NV_HO_TRO')")
    @GetMapping
    public PageResponse<PhanHoiSauTiemResponse> searchPostVaccinationFeedbacks(
            @ParameterObject PhanHoiSauTiemSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "ngayGui", direction = Sort.Direction.DESC) Pageable pageable) {
        return postVaccinationFeedbackService.searchPostVaccinationFeedbacks(filter, pageable);
    }

    @Operation(summary = "Chi tiết phản hồi sau tiêm")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE', 'NV_HO_TRO')")
    @GetMapping("/{id}")
    public PhanHoiSauTiemResponse getPostVaccinationFeedbackById(@PathVariable Long id) {
        return postVaccinationFeedbackService.getPostVaccinationFeedbackById(id);
    }
}
