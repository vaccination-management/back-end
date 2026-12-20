package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.PhanHoiCapCaoRequest;
import vaccinationmanagement.dto.request.PhanHoiCapCaoSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.PhanHoiCapCaoResponse;

public interface FeedbackService {

    PhanHoiCapCaoResponse createFeedback(PhanHoiCapCaoRequest request, Long currentAccountId);

    PageResponse<PhanHoiCapCaoResponse> getMyFeedbacks(Long currentAccountId, Pageable pageable);

    PageResponse<PhanHoiCapCaoResponse> searchFeedbacks(PhanHoiCapCaoSearchRequest filter, Pageable pageable);

    PhanHoiCapCaoResponse getFeedbackById(Long maPhanHoiCapCao);
}
