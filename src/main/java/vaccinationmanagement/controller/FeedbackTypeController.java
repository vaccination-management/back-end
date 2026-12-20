package vaccinationmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vaccinationmanagement.dto.request.LoaiPhanHoiRequest;
import vaccinationmanagement.dto.response.LoaiPhanHoiResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.service.FeedbackTypeService;

@Tag(name = "Feedback types", description = "Loại phản hồi, góp ý")
@RestController
@RequestMapping("/api/v1/feedback-types")
@RequiredArgsConstructor
public class FeedbackTypeController {

    private final FeedbackTypeService feedbackTypeService;

    @Operation(summary = "Danh sách loại phản hồi")
    @SecurityRequirements
    @GetMapping
    public PageResponse<LoaiPhanHoiResponse> searchFeedbackTypes(
            @RequestParam(required = false) String keyword,
            @ParameterObject @PageableDefault(size = 50, sort = "tenPhanHoi") Pageable pageable) {
        return feedbackTypeService.searchFeedbackTypes(keyword, pageable);
    }

    @Operation(summary = "Chi tiết loại phản hồi")
    @SecurityRequirements
    @GetMapping("/{id}")
    public LoaiPhanHoiResponse getFeedbackTypeById(@PathVariable Long id) {
        return feedbackTypeService.getFeedbackTypeById(id);
    }

    @Operation(summary = "Thêm loại phản hồi")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoaiPhanHoiResponse createFeedbackType(@Valid @RequestBody LoaiPhanHoiRequest request) {
        return feedbackTypeService.createFeedbackType(request);
    }

    @Operation(summary = "Sửa loại phản hồi")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public LoaiPhanHoiResponse updateFeedbackType(@PathVariable Long id, @Valid @RequestBody LoaiPhanHoiRequest request) {
        return feedbackTypeService.updateFeedbackType(id, request);
    }

    @Operation(summary = "Xóa mềm loại phản hồi; góp ý cũ vẫn giữ loại này")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFeedbackType(@PathVariable Long id) {
        feedbackTypeService.deleteFeedbackType(id);
    }
}
