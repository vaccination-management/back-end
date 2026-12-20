package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.PhanHoiSauTiemRequest;
import vaccinationmanagement.dto.request.PhanHoiSauTiemSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.PhanHoiSauTiemResponse;

public interface PostVaccinationFeedbackService {

    PhanHoiSauTiemResponse createPostVaccinationFeedback(PhanHoiSauTiemRequest request, Long currentAccountId);

    PageResponse<PhanHoiSauTiemResponse> getMyPostVaccinationFeedbacks(Long currentAccountId, Pageable pageable);

    PageResponse<PhanHoiSauTiemResponse> searchPostVaccinationFeedbacks(PhanHoiSauTiemSearchRequest filter,
                                                                        Pageable pageable);

    PhanHoiSauTiemResponse getPostVaccinationFeedbackById(Long maPhanHoi);
}
