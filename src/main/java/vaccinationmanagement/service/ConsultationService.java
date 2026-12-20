package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.AnswerConsultationRequest;
import vaccinationmanagement.dto.request.ThacMacTuVanRequest;
import vaccinationmanagement.dto.request.ThacMacTuVanSearchRequest;
import vaccinationmanagement.dto.request.UpdateConsultationFaqRequest;
import vaccinationmanagement.dto.response.CauHoiThuongGapResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.ThacMacTuVanResponse;

public interface ConsultationService {

    ThacMacTuVanResponse createConsultation(ThacMacTuVanRequest request, Long currentCustomerAccountId);

    PageResponse<ThacMacTuVanResponse> getMyConsultations(Long currentAccountId, Pageable pageable);

    PageResponse<ThacMacTuVanResponse> searchConsultations(ThacMacTuVanSearchRequest filter, Pageable pageable);

    ThacMacTuVanResponse getConsultationById(Long maCauHoi);

    ThacMacTuVanResponse answerConsultation(Long maCauHoi, AnswerConsultationRequest request, Long currentAccountId);

    ThacMacTuVanResponse updateConsultationFaq(Long maCauHoi, UpdateConsultationFaqRequest request);

    void deleteConsultation(Long maCauHoi);

    PageResponse<CauHoiThuongGapResponse> searchFrequentlyAskedQuestions(String keyword, Pageable pageable);
}
