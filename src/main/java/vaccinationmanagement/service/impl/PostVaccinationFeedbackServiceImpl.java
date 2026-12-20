package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.PhanHoiSauTiemRequest;
import vaccinationmanagement.dto.request.PhanHoiSauTiemSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.PhanHoiSauTiemResponse;
import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.PhanHoiSauTiem;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.LichSuTiemKeDonRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.PhanHoiSauTiemRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.service.PostVaccinationFeedbackService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostVaccinationFeedbackServiceImpl implements PostVaccinationFeedbackService {

    private static final List<String> SORTABLE_FIELDS = List.of("maPhanHoi", "ngayGui", "thoiGianTiem");

    private final PhanHoiSauTiemRepository phanHoiSauTiemRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final LichSuTiemKeDonRepository lichSuTiemKeDonRepository;
    private final VacXinRepository vacXinRepository;

    @Override
    @Transactional
    public PhanHoiSauTiemResponse createPostVaccinationFeedback(PhanHoiSauTiemRequest request, Long currentAccountId) {
        NguoiDung nguoiDung = findOwnCustomer(currentAccountId);
        PhanHoiSauTiem phanHoi = PhanHoiSauTiem.builder()
                .nguoiDung(nguoiDung)
                .ketQuaTrieuChung(request.ketQuaTrieuChung().trim())
                .ngayGui(LocalDateTime.now())
                .build();
        if (request.maChiTiet() != null) {
            LichSuTiemKeDon muiTiem = findOwnVaccinationShot(request.maChiTiet(), nguoiDung);
            phanHoi.setLichSuTiem(muiTiem);
            phanHoi.setVacXin(muiTiem.getVacXin());
            phanHoi.setThoiGianTiem(muiTiem.getThoiGianTiem());
            phanHoi.setDiaDiemTiem(muiTiem.getDiaDiem());
            phanHoi.setNhanVienPhuTrach(muiTiem.getNhanVien() != null
                    ? muiTiem.getNhanVien().getHoTen()
                    : QuerySupport.blankToNull(request.nhanVienPhuTrach()));
        } else {
            if (request.maVacXin() == null) {
                throw new BadRequestException("Vui lòng chọn mũi tiêm (maChiTiet) hoặc vắc xin (maVacXin)");
            }
            phanHoi.setVacXin(vacXinRepository.findById(request.maVacXin())
                    .orElseThrow(() -> new ResourceNotFoundException("vắc xin", request.maVacXin())));
            phanHoi.setThoiGianTiem(request.thoiGianTiem());
            phanHoi.setDiaDiemTiem(QuerySupport.blankToNull(request.diaDiemTiem()));
            phanHoi.setNhanVienPhuTrach(QuerySupport.blankToNull(request.nhanVienPhuTrach()));
        }
        return PhanHoiSauTiemResponse.fromEntity(phanHoiSauTiemRepository.save(phanHoi));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PhanHoiSauTiemResponse> getMyPostVaccinationFeedbacks(Long currentAccountId, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        NguoiDung nguoiDung = findOwnCustomer(currentAccountId);
        return PageResponse.from(phanHoiSauTiemRepository.searchPostVaccinationFeedbacks(
                        null, nguoiDung.getMaNguoiDung(), null, null, null, null, pageable)
                .map(PhanHoiSauTiemResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PhanHoiSauTiemResponse> searchPostVaccinationFeedbacks(PhanHoiSauTiemSearchRequest filter,
                                                                               Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        if (filter.tuNgay() != null && filter.denNgay() != null && filter.tuNgay().isAfter(filter.denNgay())) {
            throw new BadRequestException("Từ ngày phải trước hoặc bằng đến ngày");
        }
        return PageResponse.from(phanHoiSauTiemRepository.searchPostVaccinationFeedbacks(
                        QuerySupport.toLikePattern(filter.keyword()),
                        filter.maNguoiDung(),
                        filter.maVacXin(),
                        filter.maLoKho(),
                        filter.tuNgay() != null ? filter.tuNgay().atStartOfDay() : null,
                        filter.denNgay() != null ? filter.denNgay().plusDays(1).atStartOfDay() : null,
                        pageable)
                .map(PhanHoiSauTiemResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public PhanHoiSauTiemResponse getPostVaccinationFeedbackById(Long maPhanHoi) {
        return PhanHoiSauTiemResponse.fromEntity(phanHoiSauTiemRepository.findPostVaccinationFeedbackById(maPhanHoi)
                .orElseThrow(() -> new ResourceNotFoundException("phản hồi sau tiêm", maPhanHoi)));
    }

    private LichSuTiemKeDon findOwnVaccinationShot(Long maChiTiet, NguoiDung nguoiDung) {
        LichSuTiemKeDon lichSu = lichSuTiemKeDonRepository.findActiveVaccinationHistoryById(maChiTiet)
                .filter(ls -> ls.getHoSo().getNguoiDung().getMaNguoiDung().equals(nguoiDung.getMaNguoiDung()))
                .orElseThrow(() -> new ResourceNotFoundException("mũi tiêm trong lịch sử của bạn", maChiTiet));
        if (lichSu.getLoaiBanGhi() != LoaiBanGhi.TIEM) {
            throw new BadRequestException("Chỉ phản hồi được cho mũi đã tiêm, không phải đơn kê");
        }
        return lichSu;
    }

    private NguoiDung findOwnCustomer(Long currentAccountId) {
        return nguoiDungRepository.findActiveCustomerByAccountId(currentAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("hồ sơ khách hàng của tài khoản", currentAccountId));
    }
}
