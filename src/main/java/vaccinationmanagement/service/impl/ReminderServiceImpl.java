package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.config.ReminderProperties;
import vaccinationmanagement.dto.request.NhacLichTiemRequest;
import vaccinationmanagement.dto.request.NhacLichTiemSearchRequest;
import vaccinationmanagement.dto.response.NhacLichTiemResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.HoSoBenhAn;
import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhacLichTiem;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;
import vaccinationmanagement.entity.enumeration.TrangThaiGui;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.mail.VaccinationReminderMailer;
import vaccinationmanagement.repository.HoSoBenhAnRepository;
import vaccinationmanagement.repository.LichSuTiemKeDonRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhacLichTiemRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.service.ReminderService;
import vaccinationmanagement.service.support.NextDosePlanner;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderServiceImpl implements ReminderService {

    private static final List<String> SORTABLE_FIELDS = List.of("maNhacLich", "thoiGianGui", "thoiGianDaGui");
    private static final int SO_MUI_LICH_SU_TRONG_EMAIL = 10;
    private static final int DO_DAI_LOI_GUI = 500;

    private final NhacLichTiemRepository nhacLichTiemRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final NhanVienRepository nhanVienRepository;
    private final HoSoBenhAnRepository hoSoBenhAnRepository;
    private final LichSuTiemKeDonRepository lichSuTiemKeDonRepository;
    private final VaccinationReminderMailer vaccinationReminderMailer;
    private final ReminderProperties reminderProperties;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NhacLichTiemResponse> searchReminders(NhacLichTiemSearchRequest filter, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        if (filter.tuNgay() != null && filter.denNgay() != null && filter.tuNgay().isAfter(filter.denNgay())) {
            throw new BadRequestException("Từ ngày phải trước hoặc bằng đến ngày");
        }
        return PageResponse.from(nhacLichTiemRepository.searchReminders(
                        QuerySupport.toLikePattern(filter.keyword()),
                        filter.trangThaiGui(),
                        filter.tuDong(),
                        filter.maNguoiDung(),
                        filter.tuNgay() != null ? filter.tuNgay().atStartOfDay() : null,
                        filter.denNgay() != null ? filter.denNgay().plusDays(1).atStartOfDay() : null,
                        pageable)
                .map(NhacLichTiemResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public NhacLichTiemResponse getReminderById(Long maNhacLich) {
        return NhacLichTiemResponse.fromEntity(nhacLichTiemRepository.findActiveReminderById(maNhacLich)
                .orElseThrow(() -> new ResourceNotFoundException("nhắc lịch tiêm", maNhacLich)));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NhacLichTiemResponse> getMyReminders(Long currentAccountId, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        NguoiDung nguoiDung = nguoiDungRepository.findActiveCustomerByAccountId(currentAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("hồ sơ khách hàng của tài khoản", currentAccountId));
        return PageResponse.from(nhacLichTiemRepository.searchReminders(
                        null, null, null, nguoiDung.getMaNguoiDung(), null, null, pageable)
                .map(NhacLichTiemResponse::fromEntity));
    }

    @Override
    @Transactional
    public NhacLichTiemResponse createReminder(NhacLichTiemRequest request, Long currentAccountId) {
        NguoiDung nguoiDung = findActiveCustomer(request.maNguoiDung());
        NhacLichTiem nhacLich = NhacLichTiem.builder()
                .nguoiDung(nguoiDung)
                .nhanVien(nhanVienRepository.findByTaiKhoan_MaTaiKhoan(currentAccountId).orElse(null))
                .build();
        applyReminderFields(nhacLich, request, nguoiDung);
        return NhacLichTiemResponse.fromEntity(nhacLichTiemRepository.save(nhacLich));
    }

    @Override
    @Transactional
    public NhacLichTiemResponse updateReminder(Long maNhacLich, NhacLichTiemRequest request) {
        NhacLichTiem nhacLich = lockReminder(maNhacLich);
        if (nhacLich.getTrangThaiGui() == TrangThaiGui.DA_GUI) {
            throw new ConflictException("Nhắc lịch đã được gửi, không thể sửa; hãy tạo nhắc lịch mới");
        }
        NguoiDung nguoiDung = nhacLich.getNguoiDung().getMaNguoiDung().equals(request.maNguoiDung())
                ? nhacLich.getNguoiDung()
                : findActiveCustomer(request.maNguoiDung());
        applyReminderFields(nhacLich, request, nguoiDung);
        return NhacLichTiemResponse.fromEntity(nhacLich);
    }

    @Override
    @Transactional
    public void deleteReminder(Long maNhacLich) {
        lockReminder(maNhacLich).setThoiGianXoa(LocalDateTime.now());
    }

    @Override
    @Transactional
    public NhacLichTiemResponse sendReminder(Long maNhacLich) {
        NhacLichTiem nhacLich = lockReminder(maNhacLich);
        if (nhacLich.getTrangThaiGui() == TrangThaiGui.DA_GUI) {
            throw new ConflictException("Nhắc lịch đã được gửi; hãy tạo nhắc lịch mới nếu muốn gửi lại");
        }
        if (nhacLich.getNguoiDung().daXoa()) {
            throw new ConflictException("Khách hàng đã bị xóa, không thể gửi nhắc lịch");
        }
        deliverReminder(nhacLich);
        return NhacLichTiemResponse.fromEntity(nhacLich);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> findDueReminderIds() {
        return nhacLichTiemRepository.findDueReminderIds(TrangThaiGui.CHO_GUI, LocalDateTime.now());
    }

    @Override
    @Transactional
    public boolean sendDueReminder(Long maNhacLich) {
        NhacLichTiem nhacLich = nhacLichTiemRepository.findActiveReminderByIdForUpdate(maNhacLich).orElse(null);
        if (nhacLich == null
                || nhacLich.getTrangThaiGui() != TrangThaiGui.CHO_GUI
                || nhacLich.getThoiGianGui() == null
                || nhacLich.getThoiGianGui().isAfter(LocalDateTime.now())
                || nhacLich.getNguoiDung().daXoa()) {
            return false;
        }
        deliverReminder(nhacLich);
        return nhacLich.getTrangThaiGui() == TrangThaiGui.DA_GUI;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> findMedicalRecordIdsNeedingAutomaticReminder() {
        LocalDateTime now = LocalDateTime.now();
        return lichSuTiemKeDonRepository.findMedicalRecordIdsWithUnremindedDosePlans(
                now.toLocalDate().atStartOfDay(), now.plus(reminderProperties.autoRemindBefore()));
    }

    @Override
    @Transactional
    public boolean createAutomaticReminder(Long maHoSo) {
        HoSoBenhAn hoSo = hoSoBenhAnRepository.findMedicalRecordById(maHoSo).orElse(null);
        if (hoSo == null || hoSo.getNguoiDung().daXoa()) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tuThoiDiem = now.toLocalDate().atStartOfDay();
        LocalDateTime denThoiDiem = now.plus(reminderProperties.autoRemindBefore());
        List<LichSuTiemKeDon> muiCanNhac = NextDosePlanner.findPendingDosePlans(
                        lichSuTiemKeDonRepository.findActiveVaccinationHistoriesByMedicalRecord(maHoSo)).stream()
                .filter(keHoach -> keHoach.getThoiGianNhacTuDong() == null
                        && !keHoach.getThoiGianTiemTiepTheo().isBefore(tuThoiDiem)
                        && !keHoach.getThoiGianTiemTiepTheo().isAfter(denThoiDiem))
                .toList();
        if (muiCanNhac.isEmpty()) {
            return false;
        }
        muiCanNhac.forEach(keHoach -> keHoach.setThoiGianNhacTuDong(now));

        NguoiDung nguoiDung = hoSo.getNguoiDung();
        if (nhacLichTiemRepository.existsReminderForCustomerSince(nguoiDung.getMaNguoiDung(),
                now.minus(reminderProperties.autoRemindBefore()))) {
            return false;
        }
        String email = nguoiDung.getTaiKhoan() != null ? nguoiDung.getTaiKhoan().getEmail() : null;
        nhacLichTiemRepository.save(NhacLichTiem.builder()
                .nguoiDung(nguoiDung)
                .email(email)
                .thoiGianGui(now)
                .tuDong(true)
                .trangThaiGui(email != null ? TrangThaiGui.CHO_GUI : TrangThaiGui.THAT_BAI)
                .loiGui(email != null ? null : "Khách hàng chưa có email, cần liên hệ trực tiếp")
                .build());
        return true;
    }

    private void deliverReminder(NhacLichTiem nhacLich) {
        NguoiDung nguoiDung = nhacLich.getNguoiDung();
        List<LichSuTiemKeDon> lichSuTiem = hoSoBenhAnRepository
                .findFirstByNguoiDung_MaNguoiDungOrderByMaHoSoDesc(nguoiDung.getMaNguoiDung())
                .map(hoSo -> lichSuTiemKeDonRepository.findActiveVaccinationHistoriesByMedicalRecord(hoSo.getMaHoSo()))
                .orElse(List.of());
        List<LichSuTiemKeDon> muiGanDay = lichSuTiem.stream()
                .filter(lichSu -> lichSu.getLoaiBanGhi() == LoaiBanGhi.TIEM)
                .sorted(Comparator.comparing(LichSuTiemKeDon::getThoiGianTiem,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(SO_MUI_LICH_SU_TRONG_EMAIL)
                .toList();
        try {
            vaccinationReminderMailer.sendVaccinationReminder(nhacLich.getEmail(), nguoiDung.getHoTen(),
                    nhacLich.getGhiChu(), NextDosePlanner.findPendingDosePlans(lichSuTiem), muiGanDay);
            nhacLich.setTrangThaiGui(TrangThaiGui.DA_GUI);
            nhacLich.setThoiGianDaGui(LocalDateTime.now());
            nhacLich.setLoiGui(null);
        } catch (Exception e) {
            log.warn("Could not send vaccination reminder {} to {}", nhacLich.getMaNhacLich(), nhacLich.getEmail(), e);
            nhacLich.setTrangThaiGui(TrangThaiGui.THAT_BAI);
            nhacLich.setLoiGui(describeSendError(e));
        }
    }

    private static String describeSendError(Exception e) {
        String loi = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
        return loi.length() > DO_DAI_LOI_GUI ? loi.substring(0, DO_DAI_LOI_GUI) : loi;
    }

    private static void applyReminderFields(NhacLichTiem nhacLich, NhacLichTiemRequest request, NguoiDung nguoiDung) {
        String email = QuerySupport.blankToNull(request.email());
        if (email == null && nguoiDung.getTaiKhoan() != null) {
            email = nguoiDung.getTaiKhoan().getEmail();
        }
        if (email == null) {
            throw new BadRequestException("Khách hàng chưa có email tài khoản, vui lòng nhập email nhận nhắc lịch");
        }
        nhacLich.setNguoiDung(nguoiDung);
        nhacLich.setEmail(email);
        nhacLich.setThoiGianGui(request.thoiGianGui() != null ? request.thoiGianGui() : LocalDateTime.now());
        nhacLich.setGhiChu(QuerySupport.blankToNull(request.ghiChu()));
        nhacLich.setTrangThaiGui(TrangThaiGui.CHO_GUI);
        nhacLich.setLoiGui(null);
    }

    private NguoiDung findActiveCustomer(Long maNguoiDung) {
        return nguoiDungRepository.findActiveCustomerById(maNguoiDung)
                .orElseThrow(() -> new ResourceNotFoundException("khách hàng", maNguoiDung));
    }

    private NhacLichTiem lockReminder(Long maNhacLich) {
        return nhacLichTiemRepository.findActiveReminderByIdForUpdate(maNhacLich)
                .orElseThrow(() -> new ResourceNotFoundException("nhắc lịch tiêm", maNhacLich));
    }
}
