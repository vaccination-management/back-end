package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.VacXinRequest;
import vaccinationmanagement.dto.request.VacXinSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.VacXinResponse;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.KhoVacXinRepository;
import vaccinationmanagement.repository.LichTiemChungRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.service.VaccineService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VaccineServiceImpl implements VaccineService {

    private static final List<String> SORTABLE_FIELDS = List.of("maVacXin", "tenVacXin", "giaBan");
    private static final String DEFAULT_UNIT = "Liều";
    private static final String DUPLICATE_LICENSE = "Số giấy phép đã được dùng cho vắc xin khác";

    private final VacXinRepository vacXinRepository;
    private final KhoVacXinRepository khoVacXinRepository;
    private final LichTiemChungRepository lichTiemChungRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<VacXinResponse> searchVaccines(VacXinSearchRequest filter, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        Page<VacXin> page = vacXinRepository.searchVaccines(
                QuerySupport.toLikePattern(filter.keyword()),
                QuerySupport.toLikePattern(filter.loaiVacXin()),
                QuerySupport.toLikePattern(filter.phongTriBenh()),
                QuerySupport.toLikePattern(filter.nuocSanXuat()),
                QuerySupport.toLikePattern(filter.doTuoi()),
                filter.conHang(),
                LocalDate.now(),
                pageable);
        return PageResponse.from(page, this::toVaccineResponses);
    }

    @Override
    @Transactional(readOnly = true)
    public VacXinResponse getVaccineById(Long maVacXin) {
        return toVaccineResponse(findVaccineById(maVacXin));
    }

    @Override
    @Transactional
    public VacXinResponse createVaccine(VacXinRequest request) {
        String soGiayPhep = QuerySupport.blankToNull(request.soGiayPhep());
        if (soGiayPhep != null && vacXinRepository.existsActiveVaccineWithLicense(soGiayPhep)) {
            throw new ConflictException(DUPLICATE_LICENSE);
        }
        VacXin vacXin = new VacXin();
        applyVaccineFields(vacXin, request, soGiayPhep);
        return toVaccineResponse(vacXinRepository.save(vacXin));
    }

    @Override
    @Transactional
    public VacXinResponse updateVaccine(Long maVacXin, VacXinRequest request) {
        VacXin vacXin = findVaccineById(maVacXin);
        String soGiayPhep = QuerySupport.blankToNull(request.soGiayPhep());
        if (soGiayPhep != null && vacXinRepository.existsOtherActiveVaccineWithLicense(soGiayPhep, maVacXin)) {
            throw new ConflictException(DUPLICATE_LICENSE);
        }
        applyVaccineFields(vacXin, request, soGiayPhep);
        return toVaccineResponse(vacXin);
    }

    @Override
    @Transactional
    public void deleteVaccine(Long maVacXin) {
        VacXin vacXin = findVaccineById(maVacXin);
        if (usableStockOf(List.of(maVacXin)).getOrDefault(maVacXin, 0L) > 0) {
            throw new ConflictException("Vắc xin còn tồn kho, không thể xóa");
        }
        if (lichTiemChungRepository.existsUpcomingScheduleForVaccine(maVacXin, LocalDateTime.now())) {
            throw new ConflictException("Vắc xin còn lịch tiêm sắp diễn ra, không thể xóa");
        }
        vacXin.setThoiGianXoa(LocalDateTime.now());
    }

    private VacXin findVaccineById(Long maVacXin) {
        return vacXinRepository.findActiveVaccineById(maVacXin)
                .orElseThrow(() -> new ResourceNotFoundException("vắc xin", maVacXin));
    }

    private VacXinResponse toVaccineResponse(VacXin vacXin) {
        return toVaccineResponses(List.of(vacXin)).getFirst();
    }

    private List<VacXinResponse> toVaccineResponses(List<VacXin> vacXins) {
        if (vacXins.isEmpty()) {
            return List.of();
        }
        Map<Long, Long> stock = usableStockOf(vacXins.stream().map(VacXin::getMaVacXin).toList());
        return vacXins.stream()
                .map(v -> VacXinResponse.fromEntity(v, stock.getOrDefault(v.getMaVacXin(), 0L)))
                .toList();
    }

    private Map<Long, Long> usableStockOf(Collection<Long> maVacXins) {
        return khoVacXinRepository.sumUsableStockByVaccine(maVacXins, LocalDate.now()).stream()
                .collect(Collectors.toMap(KhoVacXinRepository.VaccineStock::getMaVacXin,
                        KhoVacXinRepository.VaccineStock::getSoLuongTon));
    }

    private static void applyVaccineFields(VacXin vacXin, VacXinRequest request, String soGiayPhep) {
        vacXin.setTenVacXin(request.tenVacXin().trim());
        vacXin.setLoaiVacXin(QuerySupport.blankToNull(request.loaiVacXin()));
        vacXin.setPhongTriBenh(QuerySupport.blankToNull(request.phongTriBenh()));
        vacXin.setSoGiayPhep(soGiayPhep);
        vacXin.setNuocSanXuat(QuerySupport.blankToNull(request.nuocSanXuat()));
        vacXin.setHamLuong(QuerySupport.blankToNull(request.hamLuong()));
        vacXin.setDieuKienBaoQuan(QuerySupport.blankToNull(request.dieuKienBaoQuan()));
        vacXin.setDoTuoiTiemChung(QuerySupport.blankToNull(request.doTuoiTiemChung()));
        vacXin.setGiaBan(request.giaBan());
        String donViTinh = QuerySupport.blankToNull(request.donViTinh());
        vacXin.setDonViTinh(donViTinh != null ? donViTinh : DEFAULT_UNIT);
    }
}
