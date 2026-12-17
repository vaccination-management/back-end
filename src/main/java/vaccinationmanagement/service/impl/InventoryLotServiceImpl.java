package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.KhoVacXinRequest;
import vaccinationmanagement.dto.request.KhoVacXinSearchRequest;
import vaccinationmanagement.dto.response.KhoVacXinResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.KhoVacXin;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.KhoVacXinRepository;
import vaccinationmanagement.service.InventoryLotService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryLotServiceImpl implements InventoryLotService {

    private static final List<String> SORTABLE_FIELDS =
            List.of("maLoKho", "soLo", "ngayNhan", "hanSuDung", "soLuongTon");

    private final KhoVacXinRepository khoVacXinRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<KhoVacXinResponse> searchInventoryLots(KhoVacXinSearchRequest filter, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        LocalDate homNay = LocalDate.now();
        Page<KhoVacXin> page = khoVacXinRepository.searchInventoryLots(
                QuerySupport.toLikePattern(filter.keyword()),
                filter.maVacXin(),
                filter.tinhTrang() != null ? filter.tinhTrang().name() : null,
                homNay,
                pageable);
        return PageResponse.from(page.map(lot -> KhoVacXinResponse.fromEntity(lot, homNay)));
    }

    @Override
    @Transactional(readOnly = true)
    public KhoVacXinResponse getInventoryLotById(Long maLoKho) {
        return KhoVacXinResponse.fromEntity(findInventoryLotById(maLoKho), LocalDate.now());
    }

    @Override
    @Transactional
    public KhoVacXinResponse updateInventoryLot(Long maLoKho, KhoVacXinRequest request) {
        KhoVacXin lot = findInventoryLotById(maLoKho);
        String soLo = request.soLo().trim();
        if (khoVacXinRepository.existsOtherActiveLot(lot.getVacXin().getMaVacXin(), soLo, maLoKho)) {
            throw new ConflictException("Vắc xin này đã có lô số " + soLo + " trong kho");
        }
        lot.setSoLo(soLo);
        lot.setNgayNhan(request.ngayNhan());
        lot.setHanSuDung(request.hanSuDung());
        return KhoVacXinResponse.fromEntity(lot, LocalDate.now());
    }

    @Override
    @Transactional
    public void deleteInventoryLot(Long maLoKho) {
        KhoVacXin lot = findInventoryLotById(maLoKho);
        if (lot.getSoLuongTon() != null && lot.getSoLuongTon() > 0) {
            throw new ConflictException("Lô còn " + lot.getSoLuongTon() + " liều trong kho, hãy xuất hết trước khi xóa");
        }
        lot.setThoiGianXoa(LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<KhoVacXinResponse> getLowStockLots(int nguong, Pageable pageable) {
        if (nguong < 1) {
            throw new BadRequestException("Ngưỡng tồn kho phải lớn hơn 0");
        }
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        LocalDate homNay = LocalDate.now();
        return PageResponse.from(khoVacXinRepository.findLowStockLots(nguong, homNay, pageable)
                .map(lot -> KhoVacXinResponse.fromEntity(lot, homNay)));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<KhoVacXinResponse> getExpiringLots(int soNgay, Pageable pageable) {
        if (soNgay < 0) {
            throw new BadRequestException("Số ngày không được âm");
        }
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        LocalDate homNay = LocalDate.now();
        return PageResponse.from(khoVacXinRepository.findExpiringLots(homNay, homNay.plusDays(soNgay), pageable)
                .map(lot -> KhoVacXinResponse.fromEntity(lot, homNay)));
    }

    private KhoVacXin findInventoryLotById(Long maLoKho) {
        return khoVacXinRepository.findActiveLotById(maLoKho)
                .orElseThrow(() -> new ResourceNotFoundException("lô vắc xin", maLoKho));
    }
}
