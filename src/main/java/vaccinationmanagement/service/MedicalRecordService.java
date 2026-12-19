package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.CreateMedicalRecordRequest;
import vaccinationmanagement.dto.request.HoSoBenhAnRequest;
import vaccinationmanagement.dto.request.HoSoBenhAnSearchRequest;
import vaccinationmanagement.dto.response.HoSoBenhAnResponse;
import vaccinationmanagement.dto.response.PageResponse;

public interface MedicalRecordService {

    HoSoBenhAnResponse getMyMedicalRecord(Long currentAccountId);

    PageResponse<HoSoBenhAnResponse> searchMedicalRecords(HoSoBenhAnSearchRequest filter, Pageable pageable);

    HoSoBenhAnResponse getMedicalRecordById(Long maHoSo);

    HoSoBenhAnResponse createMedicalRecord(CreateMedicalRecordRequest request, Long currentAccountId);

    HoSoBenhAnResponse updateMedicalRecord(Long maHoSo, HoSoBenhAnRequest request);
}
