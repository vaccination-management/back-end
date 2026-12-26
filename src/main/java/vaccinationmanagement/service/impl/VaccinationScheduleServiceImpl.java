package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.LichTiemChungRequest;
import vaccinationmanagement.dto.request.LichTiemChungSearchRequest;
import vaccinationmanagement.dto.response.DangKyTheoLichResponse;
import vaccinationmanagement.dto.response.LichTiemChungResponse;
import vaccinationmanagement.dto.response.NhanVienPhuTrachResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.LichTiemChung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.mail.RegistrationNotifier;
import vaccinationmanagement.repository.DangKyTiemRepository;
import vaccinationmanagement.repository.LichTiemChungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.security.RoleNames;
import vaccinationmanagement.service.VaccinationScheduleService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VaccinationScheduleServiceImpl implements VaccinationScheduleService {

    private static final List<String> SORTABLE_FIELDS = List.of("maLichTiem", "thoiGianTiem");
    private static final List<String> REGISTRATION_SORTABLE_FIELDS = List.of("maDangKy", "ngayDangKy");

    private final LichTiemChungRepository lichTiemChungRepository;
    private final DangKyTiemRepository dangKyTiemRepository;
    private final VacXinRepository vacXinRepository;
    private final NhanVienRepository nhanVienRepository;
    private final RegistrationNotifier registrationNotifier;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LichTiemChungResponse> searchSchedules(LichTiemChungSearchRequest filter, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        LocalDate tuNgay = filter.tuNgay() != null ? filter.tuNgay() : LocalDate.now();
        if (filter.denNgay() != null && tuNgay.isAfter(filter.denNgay())) {
            throw new BadRequestException("Từ ngày phải trước hoặc bằng đến ngày");
        }
        Page<LichTiemChung> page = lichTiemChungRepository.searchSchedules(
                QuerySupport.toLikePattern(filter.keyword()),
                filter.maVacXin(),
                QuerySupport.toLikePattern(filter.diaDiem()),
                tuNgay.atStartOfDay(),
                filter.denNgay() != null ? filter.denNgay().plusDays(1).atStartOfDay() : null,
                pageable);
        return PageResponse.from(page, this::toScheduleResponses);
    }

    @Override
    @Transactional(readOnly = true)
    public LichTiemChungResponse getScheduleById(Long maLichTiem) {
        return toScheduleResponse(findScheduleById(maLichTiem));
    }

    @Override
    @Transactional
    public LichTiemChungResponse createSchedule(LichTiemChungRequest request) {
        VacXin vacXin = lockActiveVaccine(request.maVacXin());
        NhanVien nhanVien = lockMedicalStaff(request.maNhanVien());
        ensureNoScheduleConflicts(null, vacXin, nhanVien, request);

        LichTiemChung lich = new LichTiemChung();
        applyScheduleFields(lich, request, vacXin, nhanVien);
        return toScheduleResponse(lichTiemChungRepository.save(lich));
    }

    @Override
    @Transactional
    public LichTiemChungResponse updateSchedule(Long maLichTiem, LichTiemChungRequest request) {
        LichTiemChung lich = lockScheduleById(maLichTiem);
        ensureNotStarted(lich, "sửa");
        long soChoDaDangKy = bookedSlotsOf(List.of(maLichTiem)).getOrDefault(maLichTiem, 0L);

        boolean doiVacXin = !request.maVacXin().equals(lich.getVacXin().getMaVacXin());
        if (doiVacXin && soChoDaDangKy > 0) {
            throw new ConflictException("Lịch tiêm đã có người đăng ký, không thể đổi vắc xin");
        }
        if (request.soLuongDuKien() < soChoDaDangKy) {
            throw new ConflictException("Số lượng dự kiến không được nhỏ hơn số chỗ đã đăng ký (" + soChoDaDangKy + ")");
        }
        VacXin vacXin = lockActiveVaccine(request.maVacXin());
        NhanVien nhanVien = lockMedicalStaff(request.maNhanVien());
        ensureNoScheduleConflicts(maLichTiem, vacXin, nhanVien, request);

        boolean doiThoiGianHoacDiaDiem = !Objects.equals(lich.getThoiGianTiem(), request.thoiGianTiem())
                || !Objects.equals(lich.getDiaDiem(), request.diaDiem().trim());
        applyScheduleFields(lich, request, vacXin, nhanVien);
        if (doiThoiGianHoacDiaDiem && soChoDaDangKy > 0) {
            notifyScheduleChanged(maLichTiem);
        }
        return LichTiemChungResponse.fromEntity(lich, soChoDaDangKy);
    }

    @Override
    @Transactional
    public void deleteSchedule(Long maLichTiem) {
        LichTiemChung lich = lockScheduleById(maLichTiem);
        ensureNotStarted(lich, "xóa");
        long soChoDaDangKy = bookedSlotsOf(List.of(maLichTiem)).getOrDefault(maLichTiem, 0L);
        if (soChoDaDangKy > 0) {
            throw new ConflictException("Lịch tiêm còn " + soChoDaDangKy + " chỗ đã đăng ký, hãy hủy các đăng ký trước khi xóa");
        }
        lich.setThoiGianXoa(LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DangKyTheoLichResponse> getScheduleRegistrations(Long maLichTiem, TrangThaiDangKy trangThai,
                                                                         Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), REGISTRATION_SORTABLE_FIELDS);
        findScheduleById(maLichTiem);
        return PageResponse.from(dangKyTiemRepository
                .searchRegistrationsBySchedule(maLichTiem, trangThai, pageable)
                .map(DangKyTheoLichResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NhanVienPhuTrachResponse> getScheduleMedicalStaff() {
        return nhanVienRepository.findActiveEmployeesByRole(RoleNames.NV_Y_TE, TrangThaiTaiKhoan.HOAT_DONG).stream()
                .map(NhanVienPhuTrachResponse::fromEntity)
                .toList();
    }

    private LichTiemChung findScheduleById(Long maLichTiem) {
        return lichTiemChungRepository.findActiveScheduleById(maLichTiem)
                .orElseThrow(() -> new ResourceNotFoundException("lịch tiêm", maLichTiem));
    }

    private LichTiemChung lockScheduleById(Long maLichTiem) {
        return lichTiemChungRepository.findActiveScheduleByIdForUpdate(maLichTiem)
                .orElseThrow(() -> new ResourceNotFoundException("lịch tiêm", maLichTiem));
    }

    private void notifyScheduleChanged(Long maLichTiem) {
        dangKyTiemRepository.findRegistrationsByScheduleAndStatuses(maLichTiem, TrangThaiDangKy.activeStatuses())
                .forEach(dangKy -> registrationNotifier.notifyRegistrationCustomer(dangKy,
                        "Lịch tiêm của bạn đã thay đổi",
                        "Trung tâm đã thay đổi thời gian hoặc địa điểm của đợt tiêm bạn đăng ký. "
                                + "Thông tin mới ở bên dưới; nếu không phù hợp, bạn có thể đổi sang đợt khác hoặc hủy đăng ký."));
    }

    private VacXin lockActiveVaccine(Long maVacXin) {
        return vacXinRepository.findActiveVaccineByIdForUpdate(maVacXin)
                .orElseThrow(() -> new ResourceNotFoundException("vắc xin", maVacXin));
    }

    private NhanVien lockMedicalStaff(Long maNhanVien) {
        if (maNhanVien == null) {
            return null;
        }
        NhanVien nhanVien = nhanVienRepository.findActiveEmployeeByIdForUpdate(maNhanVien)
                .orElseThrow(() -> new ResourceNotFoundException("nhân viên", maNhanVien));
        if (!RoleNames.NV_Y_TE.equals(nhanVien.getTaiKhoan().getVaiTro().getTenVaiTro())) {
            throw new BadRequestException("Nhân viên phụ trách lịch tiêm phải là nhân viên y tế");
        }
        return nhanVien;
    }

    private void ensureNoScheduleConflicts(Long boQuaMaLichTiem, VacXin vacXin, NhanVien nhanVien,
                                           LichTiemChungRequest request) {
        String diaDiem = request.diaDiem().trim();
        lichTiemChungRepository.findDuplicateScheduleIds(
                        vacXin.getMaVacXin(), request.thoiGianTiem(), diaDiem, boQuaMaLichTiem)
                .stream().findFirst()
                .ifPresent(maLichTrung -> {
                    throw new ConflictException("Đã có lịch tiêm vắc xin này tại địa điểm và thời gian này (mã lịch "
                            + maLichTrung + ")");
                });
        if (nhanVien != null) {
            lichTiemChungRepository.findStaffConflictScheduleIds(
                            nhanVien.getMaNhanVien(), request.thoiGianTiem(), diaDiem, boQuaMaLichTiem)
                    .stream().findFirst()
                    .ifPresent(maLichTrung -> {
                        throw new ConflictException("Nhân viên phụ trách đã có lịch tiêm khác cùng thời gian tại "
                                + "địa điểm khác (mã lịch " + maLichTrung + ")");
                    });
        }
    }

    private static void ensureNotStarted(LichTiemChung lich, String hanhDong) {
        if (lich.getThoiGianTiem() != null && !lich.getThoiGianTiem().isAfter(LocalDateTime.now())) {
            throw new ConflictException("Lịch tiêm đã diễn ra, không thể " + hanhDong);
        }
    }

    private static void applyScheduleFields(LichTiemChung lich, LichTiemChungRequest request, VacXin vacXin,
                                            NhanVien nhanVien) {
        String doTuoi = QuerySupport.blankToNull(request.doTuoiKhuyenNghi());
        lich.setVacXin(vacXin);
        lich.setNhanVien(nhanVien);
        lich.setThoiGianTiem(request.thoiGianTiem());
        lich.setDiaDiem(request.diaDiem().trim());
        lich.setSoLuongDuKien(request.soLuongDuKien());
        lich.setDoTuoiKhuyenNghi(doTuoi != null ? doTuoi : vacXin.getDoTuoiTiemChung());
        lich.setGhiChu(QuerySupport.blankToNull(request.ghiChu()));
    }

    private LichTiemChungResponse toScheduleResponse(LichTiemChung lich) {
        return toScheduleResponses(List.of(lich)).getFirst();
    }

    private List<LichTiemChungResponse> toScheduleResponses(List<LichTiemChung> lichs) {
        if (lichs.isEmpty()) {
            return List.of();
        }
        Map<Long, Long> booked = bookedSlotsOf(lichs.stream().map(LichTiemChung::getMaLichTiem).toList());
        return lichs.stream()
                .map(l -> LichTiemChungResponse.fromEntity(l, booked.getOrDefault(l.getMaLichTiem(), 0L)))
                .toList();
    }

    private Map<Long, Long> bookedSlotsOf(Collection<Long> maLichTiems) {
        return dangKyTiemRepository.sumBookedSlotsBySchedule(maLichTiems, TrangThaiDangKy.DA_HUY).stream()
                .collect(Collectors.toMap(DangKyTiemRepository.ScheduleBooking::getMaLichTiem,
                        DangKyTiemRepository.ScheduleBooking::getSoLuong));
    }
}
