package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.ThongTinDichBenhRequest;
import vaccinationmanagement.dto.request.ThongTinDichBenhSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.ThongTinDichBenhResponse;
import vaccinationmanagement.entity.ThongTinDichBenh;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.ThongTinDichBenhRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.service.EpidemicService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EpidemicServiceImpl implements EpidemicService {

    private static final List<String> SORTABLE_FIELDS = List.of("maDichBenh", "thoiDiemKhaoSat", "soNguoiBiNhiem");

    private final ThongTinDichBenhRepository thongTinDichBenhRepository;
    private final VacXinRepository vacXinRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ThongTinDichBenhResponse> searchEpidemics(ThongTinDichBenhSearchRequest filter,
                                                                  Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        if (filter.tuNgay() != null && filter.denNgay() != null && filter.tuNgay().isAfter(filter.denNgay())) {
            throw new BadRequestException("Từ ngày phải trước hoặc bằng đến ngày");
        }
        return PageResponse.from(thongTinDichBenhRepository.searchEpidemics(
                        QuerySupport.toLikePattern(filter.keyword()),
                        QuerySupport.toLikePattern(filter.diaChi()),
                        QuerySupport.toLikePattern(filter.loaiBenhDich()),
                        filter.maVacXinPhong(),
                        filter.tuNgay(),
                        filter.denNgay(),
                        pageable)
                .map(ThongTinDichBenhResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public ThongTinDichBenhResponse getEpidemicById(Long maDichBenh) {
        return ThongTinDichBenhResponse.fromEntity(findEpidemicById(maDichBenh));
    }

    @Override
    @Transactional
    public ThongTinDichBenhResponse createEpidemic(ThongTinDichBenhRequest request) {
        ThongTinDichBenh dichBenh = new ThongTinDichBenh();
        applyEpidemicFields(dichBenh, request,
                request.maVacXinPhong() != null ? findActiveVaccine(request.maVacXinPhong()) : null);
        return ThongTinDichBenhResponse.fromEntity(thongTinDichBenhRepository.save(dichBenh));
    }

    @Override
    @Transactional
    public ThongTinDichBenhResponse updateEpidemic(Long maDichBenh, ThongTinDichBenhRequest request) {
        ThongTinDichBenh dichBenh = findEpidemicById(maDichBenh);
        VacXin hienTai = dichBenh.getVacXinPhong();
        VacXin vacXin;
        if (request.maVacXinPhong() == null) {
            vacXin = null;
        } else if (hienTai != null && hienTai.getMaVacXin().equals(request.maVacXinPhong())) {
            vacXin = hienTai;
        } else {
            vacXin = findActiveVaccine(request.maVacXinPhong());
        }
        applyEpidemicFields(dichBenh, request, vacXin);
        return ThongTinDichBenhResponse.fromEntity(dichBenh);
    }

    @Override
    @Transactional
    public void deleteEpidemic(Long maDichBenh) {
        findEpidemicById(maDichBenh).setThoiGianXoa(LocalDateTime.now());
    }

    private static void applyEpidemicFields(ThongTinDichBenh dichBenh, ThongTinDichBenhRequest request, VacXin vacXin) {
        dichBenh.setVacXinPhong(vacXin);
        dichBenh.setThoiDiemKhaoSat(request.thoiDiemKhaoSat());
        dichBenh.setDiaChi(request.diaChi().trim());
        dichBenh.setLoaiBenhDich(request.loaiBenhDich().trim());
        dichBenh.setSoNguoiBiNhiem(request.soNguoiBiNhiem());
        dichBenh.setDuongLayNhiem(QuerySupport.blankToNull(request.duongLayNhiem()));
        dichBenh.setTacHaiSucKhoe(QuerySupport.blankToNull(request.tacHaiSucKhoe()));
        dichBenh.setGhiChu(QuerySupport.blankToNull(request.ghiChu()));
    }

    private ThongTinDichBenh findEpidemicById(Long maDichBenh) {
        return thongTinDichBenhRepository.findActiveEpidemicById(maDichBenh)
                .orElseThrow(() -> new ResourceNotFoundException("thông tin dịch bệnh", maDichBenh));
    }

    private VacXin findActiveVaccine(Long maVacXin) {
        return vacXinRepository.findActiveVaccineById(maVacXin)
                .orElseThrow(() -> new ResourceNotFoundException("vắc xin", maVacXin));
    }
}
