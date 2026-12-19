package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.KeDonVacXinRequest;
import vaccinationmanagement.dto.request.LichSuTiemKeDonRequest;
import vaccinationmanagement.dto.response.LichSuTiemKeDonResponse;
import vaccinationmanagement.dto.response.MuiTiemDuKienResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;

import java.util.List;

public interface VaccinationHistoryService {

    PageResponse<LichSuTiemKeDonResponse> searchVaccinationHistories(Long maHoSo, LoaiBanGhi loaiBanGhi, Long maVacXin,
                                                                     Long currentAccountId, boolean laKhachHang,
                                                                     Pageable pageable);

    LichSuTiemKeDonResponse createVaccinationHistory(Long maHoSo, LichSuTiemKeDonRequest request,
                                                     Long currentAccountId);

    LichSuTiemKeDonResponse createVaccinePrescription(Long maHoSo, KeDonVacXinRequest request, Long currentAccountId);

    LichSuTiemKeDonResponse updateVaccinationHistory(Long maChiTiet, LichSuTiemKeDonRequest request);

    void deleteVaccinationHistory(Long maChiTiet);

    List<MuiTiemDuKienResponse> getMyNextDoses(Long currentAccountId);
}
