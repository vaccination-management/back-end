package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.KhoVacXinRequest;
import vaccinationmanagement.dto.request.KhoVacXinSearchRequest;
import vaccinationmanagement.dto.response.KhoVacXinResponse;
import vaccinationmanagement.dto.response.PageResponse;

public interface InventoryLotService {

    PageResponse<KhoVacXinResponse> searchInventoryLots(KhoVacXinSearchRequest filter, Pageable pageable);

    KhoVacXinResponse getInventoryLotById(Long maLoKho);

    KhoVacXinResponse updateInventoryLot(Long maLoKho, KhoVacXinRequest request);

    void deleteInventoryLot(Long maLoKho);

    PageResponse<KhoVacXinResponse> getLowStockLots(int nguong, Pageable pageable);

    PageResponse<KhoVacXinResponse> getExpiringLots(int soNgay, Pageable pageable);
}
