package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.VacXinRequest;
import vaccinationmanagement.dto.request.VacXinSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.VacXinResponse;

public interface VaccineService {

    PageResponse<VacXinResponse> searchVaccines(VacXinSearchRequest filter, Pageable pageable);

    VacXinResponse getVaccineById(Long maVacXin);

    VacXinResponse createVaccine(VacXinRequest request);

    VacXinResponse updateVaccine(Long maVacXin, VacXinRequest request);

    void deleteVaccine(Long maVacXin);
}
