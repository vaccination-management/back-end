package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.KeDonVacXinRequest;
import vaccinationmanagement.dto.request.LichSuTiemKeDonRequest;
import vaccinationmanagement.dto.response.LichSuTiemKeDonResponse;
import vaccinationmanagement.dto.response.MuiTiemDuKienResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.HoSoBenhAn;
import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.HoSoBenhAnRepository;
import vaccinationmanagement.repository.LichSuTiemKeDonRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.service.VaccinationHistoryService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VaccinationHistoryServiceImpl implements VaccinationHistoryService {

    private static final List<String> SORTABLE_FIELDS = List.of("maChiTiet", "thoiGianTiem", "thoiGianTiemTiepTheo");
    private static final Comparator<LichSuTiemKeDon> RECORDED_ORDER = Comparator
            .comparing(LichSuTiemKeDon::getThoiGianTiem, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(LichSuTiemKeDon::getMaChiTiet);

    private final LichSuTiemKeDonRepository lichSuTiemKeDonRepository;
    private final HoSoBenhAnRepository hoSoBenhAnRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final NhanVienRepository nhanVienRepository;
    private final VacXinRepository vacXinRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LichSuTiemKeDonResponse> searchVaccinationHistories(Long maHoSo, LoaiBanGhi loaiBanGhi,
                                                                            Long maVacXin, Long currentAccountId,
                                                                            boolean laKhachHang, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        HoSoBenhAn hoSo = findMedicalRecordById(maHoSo);
        if (laKhachHang) {
            TaiKhoan taiKhoan = hoSo.getNguoiDung().getTaiKhoan();
            if (taiKhoan == null || !taiKhoan.getMaTaiKhoan().equals(currentAccountId)) {
                throw new ResourceNotFoundException("hồ sơ bệnh án", maHoSo);
            }
        }
        return PageResponse.from(lichSuTiemKeDonRepository.searchVaccinationHistories(
                        maHoSo, loaiBanGhi, maVacXin, pageable)
                .map(LichSuTiemKeDonResponse::fromEntity));
    }

    @Override
    @Transactional
    public LichSuTiemKeDonResponse createVaccinationHistory(Long maHoSo, LichSuTiemKeDonRequest request,
                                                            Long currentAccountId) {
        HoSoBenhAn hoSo = findMedicalRecordById(maHoSo);
        VacXin vacXin = findActiveVaccine(request.maVacXin());
        validateNextDoseTime(LoaiBanGhi.TIEM, request.thoiGianTiem(), request.thoiGianTiemTiepTheo());
        LichSuTiemKeDon lichSu = LichSuTiemKeDon.builder()
                .hoSo(hoSo)
                .nhanVien(nhanVienRepository.findByTaiKhoan_MaTaiKhoan(currentAccountId).orElse(null))
                .loaiBanGhi(LoaiBanGhi.TIEM)
                .build();
        applyHistoryFields(lichSu, request, vacXin);
        return LichSuTiemKeDonResponse.fromEntity(lichSuTiemKeDonRepository.save(lichSu));
    }

    @Override
    @Transactional
    public LichSuTiemKeDonResponse createVaccinePrescription(Long maHoSo, KeDonVacXinRequest request,
                                                             Long currentAccountId) {
        HoSoBenhAn hoSo = findMedicalRecordById(maHoSo);
        VacXin vacXin = findActiveVaccine(request.maVacXin());
        String lieuLuong = QuerySupport.blankToNull(request.lieuLuong());
        LichSuTiemKeDon keDon = lichSuTiemKeDonRepository.save(LichSuTiemKeDon.builder()
                .hoSo(hoSo)
                .nhanVien(nhanVienRepository.findByTaiKhoan_MaTaiKhoan(currentAccountId).orElse(null))
                .vacXin(vacXin)
                .loaiBanGhi(LoaiBanGhi.KE_DON)
                .thoiGianTiem(LocalDateTime.now())
                .lieuLuong(lieuLuong != null ? lieuLuong : vacXin.getHamLuong())
                .thoiGianTiemTiepTheo(request.thoiGianTiemTiepTheo())
                .build());
        return LichSuTiemKeDonResponse.fromEntity(keDon);
    }

    @Override
    @Transactional
    public LichSuTiemKeDonResponse updateVaccinationHistory(Long maChiTiet, LichSuTiemKeDonRequest request) {
        LichSuTiemKeDon lichSu = findVaccinationHistoryById(maChiTiet);
        VacXin vacXin = lichSu.getVacXin() != null && lichSu.getVacXin().getMaVacXin().equals(request.maVacXin())
                ? lichSu.getVacXin()
                : findActiveVaccine(request.maVacXin());
        if (lichSu.getLoKho() != null
                && !lichSu.getLoKho().getVacXin().getMaVacXin().equals(vacXin.getMaVacXin())) {
            throw new ConflictException("Mũi tiêm đã xuất từ lô " + lichSu.getLoKho().getSoLo()
                    + ", không thể đổi sang vắc xin khác");
        }
        validateNextDoseTime(lichSu.getLoaiBanGhi(), request.thoiGianTiem(), request.thoiGianTiemTiepTheo());
        applyHistoryFields(lichSu, request, vacXin);
        return LichSuTiemKeDonResponse.fromEntity(lichSu);
    }

    @Override
    @Transactional
    public void deleteVaccinationHistory(Long maChiTiet) {
        LichSuTiemKeDon lichSu = findVaccinationHistoryById(maChiTiet);
        if (lichSu.getLoKho() != null) {
            throw new ConflictException("Mũi tiêm đã xuất kho từ lô " + lichSu.getLoKho().getSoLo()
                    + " nên không thể xóa; hãy sửa thông tin nếu ghi nhận sai");
        }
        lichSu.setThoiGianXoa(LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MuiTiemDuKienResponse> getMyNextDoses(Long currentAccountId) {
        NguoiDung nguoiDung = nguoiDungRepository.findActiveCustomerByAccountId(currentAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("hồ sơ khách hàng của tài khoản", currentAccountId));
        Optional<HoSoBenhAn> hoSo = hoSoBenhAnRepository
                .findFirstByNguoiDung_MaNguoiDungOrderByMaHoSoDesc(nguoiDung.getMaNguoiDung());
        if (hoSo.isEmpty()) {
            return List.of();
        }
        LocalDateTime now = LocalDateTime.now();
        Map<Long, List<LichSuTiemKeDon>> theoVacXin = lichSuTiemKeDonRepository
                .findActiveVaccinationHistoriesByMedicalRecord(hoSo.get().getMaHoSo()).stream()
                .collect(Collectors.groupingBy(lichSu -> lichSu.getVacXin().getMaVacXin()));
        return theoVacXin.values().stream()
                .map(VaccinationHistoryServiceImpl::findPendingDosePlan)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing(LichSuTiemKeDon::getThoiGianTiemTiepTheo))
                .map(lichSu -> MuiTiemDuKienResponse.fromEntity(lichSu, now))
                .toList();
    }

    private static Optional<LichSuTiemKeDon> findPendingDosePlan(List<LichSuTiemKeDon> cungVacXin) {
        return cungVacXin.stream()
                .filter(lichSu -> lichSu.getThoiGianTiemTiepTheo() != null)
                .max(RECORDED_ORDER)
                .filter(keHoach -> cungVacXin.stream().noneMatch(lichSu ->
                        lichSu.getLoaiBanGhi() == LoaiBanGhi.TIEM && RECORDED_ORDER.compare(lichSu, keHoach) > 0));
    }

    private static void validateNextDoseTime(LoaiBanGhi loaiBanGhi, LocalDateTime thoiGianTiem,
                                             LocalDateTime thoiGianTiemTiepTheo) {
        if (loaiBanGhi == LoaiBanGhi.KE_DON && thoiGianTiemTiepTheo == null) {
            throw new BadRequestException("Bản ghi kê đơn phải có thời gian tiêm tiếp theo");
        }
        if (thoiGianTiemTiepTheo != null && !thoiGianTiemTiepTheo.isAfter(thoiGianTiem)) {
            throw new BadRequestException("Thời gian tiêm tiếp theo phải sau thời gian tiêm");
        }
    }

    private static void applyHistoryFields(LichSuTiemKeDon lichSu, LichSuTiemKeDonRequest request, VacXin vacXin) {
        String lieuLuong = QuerySupport.blankToNull(request.lieuLuong());
        lichSu.setVacXin(vacXin);
        lichSu.setThoiGianTiem(request.thoiGianTiem());
        lichSu.setDiaDiem(QuerySupport.blankToNull(request.diaDiem()));
        lichSu.setLieuLuong(lieuLuong != null ? lieuLuong : vacXin.getHamLuong());
        lichSu.setPhanUngSauTiem(QuerySupport.blankToNull(request.phanUngSauTiem()));
        lichSu.setThoiGianTiemTiepTheo(request.thoiGianTiemTiepTheo());
    }

    private HoSoBenhAn findMedicalRecordById(Long maHoSo) {
        return hoSoBenhAnRepository.findMedicalRecordById(maHoSo)
                .orElseThrow(() -> new ResourceNotFoundException("hồ sơ bệnh án", maHoSo));
    }

    private LichSuTiemKeDon findVaccinationHistoryById(Long maChiTiet) {
        return lichSuTiemKeDonRepository.findActiveVaccinationHistoryById(maChiTiet)
                .orElseThrow(() -> new ResourceNotFoundException("lịch sử tiêm", maChiTiet));
    }

    private VacXin findActiveVaccine(Long maVacXin) {
        return vacXinRepository.findActiveVaccineById(maVacXin)
                .orElseThrow(() -> new ResourceNotFoundException("vắc xin", maVacXin));
    }
}
