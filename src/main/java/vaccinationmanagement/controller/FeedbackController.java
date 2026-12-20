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
import vaccinationmanagement.dto.request.PhanHoiCapCaoRequest;
import vaccinationmanagement.dto.request.PhanHoiCapCaoSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.PhanHoiCapCaoResponse;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.service.FeedbackService;

@Tag(name = "Feedbacks", description = "Góp ý, khiếu nại gửi ban giám đốc")
@RestController
@RequestMapping("/api/v1/feedbacks")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @Operation(summary = "Gửi góp ý")
    @PreAuthorize("hasRole('NGUOI_DUNG')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PhanHoiCapCaoResponse createFeedback(@Valid @RequestBody PhanHoiCapCaoRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {
        return feedbackService.createFeedback(request, JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Góp ý của tôi")
    @PreAuthorize("hasRole('NGUOI_DUNG')")
    @GetMapping("/me")
    public PageResponse<PhanHoiCapCaoResponse> getMyFeedbacks(
            @AuthenticationPrincipal Jwt jwt,
            @ParameterObject
            @PageableDefault(size = 20, sort = "ngayGui", direction = Sort.Direction.DESC) Pageable pageable) {
        return feedbackService.getMyFeedbacks(JwtService.getAccountId(jwt), pageable);
    }

    @Operation(summary = "Danh sách góp ý, lọc theo khách, loại phản hồi, khoảng ngày gửi")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public PageResponse<PhanHoiCapCaoResponse> searchFeedbacks(
            @ParameterObject PhanHoiCapCaoSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "ngayGui", direction = Sort.Direction.DESC) Pageable pageable) {
        return feedbackService.searchFeedbacks(filter, pageable);
    }

    @Operation(summary = "Chi tiết góp ý")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public PhanHoiCapCaoResponse getFeedbackById(@PathVariable Long id) {
        return feedbackService.getFeedbackById(id);
    }
}
