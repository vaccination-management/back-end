package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.LoaiPhanHoiRequest;
import vaccinationmanagement.dto.response.LoaiPhanHoiResponse;
import vaccinationmanagement.dto.response.PageResponse;

public interface FeedbackTypeService {

    PageResponse<LoaiPhanHoiResponse> searchFeedbackTypes(String keyword, Pageable pageable);

    LoaiPhanHoiResponse getFeedbackTypeById(Long maLoaiPhanHoi);

    LoaiPhanHoiResponse createFeedbackType(LoaiPhanHoiRequest request);

    LoaiPhanHoiResponse updateFeedbackType(Long maLoaiPhanHoi, LoaiPhanHoiRequest request);

    void deleteFeedbackType(Long maLoaiPhanHoi);
}
