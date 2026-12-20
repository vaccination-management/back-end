package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.ThongTinDichBenhRequest;
import vaccinationmanagement.dto.request.ThongTinDichBenhSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.ThongTinDichBenhResponse;

public interface EpidemicService {

    PageResponse<ThongTinDichBenhResponse> searchEpidemics(ThongTinDichBenhSearchRequest filter, Pageable pageable);

    ThongTinDichBenhResponse getEpidemicById(Long maDichBenh);

    ThongTinDichBenhResponse createEpidemic(ThongTinDichBenhRequest request);

    ThongTinDichBenhResponse updateEpidemic(Long maDichBenh, ThongTinDichBenhRequest request);

    void deleteEpidemic(Long maDichBenh);
}
