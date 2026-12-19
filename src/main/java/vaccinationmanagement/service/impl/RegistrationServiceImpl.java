package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.CompleteRegistrationRequest;
import vaccinationmanagement.dto.request.DangKyTiemRequest;
import vaccinationmanagement.dto.request.DangKyTiemSearchRequest;
import vaccinationmanagement.dto.request.RescheduleRegistrationRequest;
import vaccinationmanagement.dto.response.DangKyTiemResponse;
import vaccinationmanagement.dto.response.KhoVacXinResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.DangKyTiem;
import vaccinationmanagement.entity.HoSoBenhAn;
import vaccinationmanagement.entity.KhoVacXin;
import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.LichTiemChung;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.PhieuNhapXuatKho;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;
import vaccinationmanagement.entity.enumeration.LoaiPhieu;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.config.RegistrationProperties;
import vaccinationmanagement.mail.RegistrationNotifier;
import vaccinationmanagement.repository.DangKyTiemRepository;
import vaccinationmanagement.repository.HoSoBenhAnRepository;
import vaccinationmanagement.repository.KhoVacXinRepository;
import vaccinationmanagement.repository.LichSuTiemKeDonRepository;
import vaccinationmanagement.repository.LichTiemChungRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.PhieuNhapXuatKhoRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.security.SecureTokenGenerator;
import vaccinationmanagement.service.RegistrationService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class RegistrationServiceImpl implements RegistrationService {

    private static final List<String> SORTABLE_FIELDS = List.of("maDangKy", "ngayDangKy");
    private static final Set<TrangThaiDangKy> ACTIVE_STATUSES = TrangThaiDangKy.activeStatuses();
    private static final int SO_MUI_MAC_DINH = 1;

    private final DangKyTiemRepository dangKyTiemRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final VacXinRepository vacXinRepository;
    private final LichTiemChungRepository lichTiemChungRepository;
    private final KhoVacXinRepository khoVacXinRepository;
    private final PhieuNhapXuatKhoRepository phieuNhapXuatKhoRepository;
    private final HoSoBenhAnRepository hoSoBenhAnRepository;
    private final LichSuTiemKeDonRepository lichSuTiemKeDonRepository;
    private final NhanVienRepository nhanVienRepository;
    private final SecureTokenGenerator tokenGenerator;
    private final RegistrationNotifier registrationNotifier;
    private final RegistrationProperties registrationProperties;

    @Override
    @Transactional
    public DangKyTiemResponse createRegistration(DangKyTiemRequest request, Long currentAccountId,
                                                 boolean laKhachHang) {
        NguoiDung nguoiDung = resolveCustomer(request, currentAccountId, laKhachHang);
        VacXin vacXin = vacXinRepository.findActiveVaccineById(request.maVacXin())
                .orElseThrow(() -> new ResourceNotFoundException("vắc xin", request.maVacXin()));
        int soLuong = request.soLuong() != null ? request.soLuong() : SO_MUI_MAC_DINH;

        LichTiemChung lich = null;
        if (request.maLichTiem() != null) {
            lich = reserveScheduleSlots(request.maLichTiem(), vacXin, nguoiDung, soLuong);
        } else if (dangKyTiemRepository.existsRegistrationForVaccineWithoutSchedule(
                nguoiDung.getMaNguoiDung(), vacXin.getMaVacXin(), ACTIVE_STATUSES)) {
            throw new ConflictException("Khách hàng đã có đăng ký đang chờ tiêm vắc xin này");
        }

        DangKyTiem dangKy = dangKyTiemRepository.save(DangKyTiem.builder()
                .nguoiDung(nguoiDung)
                .vacXin(vacXin)
                .lichTiem(lich)
                .ngayDangKy(LocalDateTime.now())
                .soLuong(soLuong)
                .trangThai(TrangThaiDangKy.CHO_XAC_NHAN)
                .build());
        registrationNotifier.notifyRegistrationCustomer(dangKy, "Đăng ký tiêm đã được ghi nhận",
                "Trung tâm đã nhận được đăng ký tiêm của bạn và sẽ xác nhận trong thời gian sớm nhất.");
        return DangKyTiemResponse.fromEntity(dangKy);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DangKyTiemResponse> getMyRegistrations(Long currentAccountId, TrangThaiDangKy trangThai,
                                                               Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        NguoiDung nguoiDung = findOwnCustomer(currentAccountId);
        return PageResponse.from(dangKyTiemRepository.searchRegistrations(
                        null, trangThai, null, null, nguoiDung.getMaNguoiDung(), null, null, pageable)
                .map(DangKyTiemResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DangKyTiemResponse> searchRegistrations(DangKyTiemSearchRequest filter, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        if (filter.tuNgay() != null && filter.denNgay() != null && filter.tuNgay().isAfter(filter.denNgay())) {
            throw new BadRequestException("Từ ngày phải trước hoặc bằng đến ngày");
        }
        return PageResponse.from(dangKyTiemRepository.searchRegistrations(
                        QuerySupport.toLikePattern(filter.keyword()),
                        filter.trangThai(),
                        filter.maVacXin(),
                        filter.maLichTiem(),
                        null,
                        filter.tuNgay() != null ? filter.tuNgay().atStartOfDay() : null,
                        filter.denNgay() != null ? filter.denNgay().plusDays(1).atStartOfDay() : null,
                        pageable)
                .map(DangKyTiemResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public DangKyTiemResponse getRegistrationById(Long maDangKy, Long currentAccountId, boolean laKhachHang) {
        DangKyTiem dangKy = dangKyTiemRepository.findRegistrationById(maDangKy)
                .orElseThrow(() -> new ResourceNotFoundException("đăng ký tiêm", maDangKy));
        ensureVisibleTo(dangKy, currentAccountId, laKhachHang);
        return DangKyTiemResponse.fromEntity(dangKy);
    }

    @Override
    @Transactional
    public DangKyTiemResponse cancelRegistration(Long maDangKy, Long currentAccountId, boolean laKhachHang) {
        DangKyTiem dangKy = lockRegistration(maDangKy);
        ensureVisibleTo(dangKy, currentAccountId, laKhachHang);
        if (!ACTIVE_STATUSES.contains(dangKy.getTrangThai())) {
            throw new ConflictException("Chỉ hủy được đăng ký đang chờ xác nhận hoặc đã xác nhận");
        }
        dangKy.setTrangThai(TrangThaiDangKy.DA_HUY);
        registrationNotifier.notifyRegistrationCustomer(dangKy, "Đăng ký tiêm đã bị hủy",
                "Đăng ký tiêm của bạn đã được hủy. Bạn có thể đăng ký lại một đợt tiêm khác bất cứ lúc nào.");
        return DangKyTiemResponse.fromEntity(dangKy);
    }

    @Override
    @Transactional
    public DangKyTiemResponse rescheduleRegistration(Long maDangKy, RescheduleRegistrationRequest request,
                                                     Long currentAccountId, boolean laKhachHang) {
        DangKyTiem dangKy = lockRegistration(maDangKy);
        ensureVisibleTo(dangKy, currentAccountId, laKhachHang);
        if (!ACTIVE_STATUSES.contains(dangKy.getTrangThai())) {
            throw new ConflictException("Chỉ đổi lịch được đăng ký đang chờ xác nhận hoặc đã xác nhận");
        }
        if (dangKy.getLichTiem() != null && dangKy.getLichTiem().getMaLichTiem().equals(request.maLichTiem())) {
            throw new BadRequestException("Đăng ký đã ở lịch tiêm này");
        }
        LichTiemChung lichMoi = reserveScheduleSlots(
                request.maLichTiem(), dangKy.getVacXin(), dangKy.getNguoiDung(), dangKy.getSoLuong());
        dangKy.setLichTiem(lichMoi);
        dangKy.setTrangThai(TrangThaiDangKy.CHO_XAC_NHAN);
        registrationNotifier.notifyRegistrationCustomer(dangKy, "Đăng ký tiêm đã được đổi lịch",
                "Đăng ký tiêm của bạn đã được chuyển sang đợt tiêm mới bên dưới và đang chờ trung tâm xác nhận lại.");
        return DangKyTiemResponse.fromEntity(dangKy);
    }

    @Override
    @Transactional
    public DangKyTiemResponse confirmRegistration(Long maDangKy) {
        DangKyTiem dangKy = lockRegistration(maDangKy);
        if (dangKy.getTrangThai() != TrangThaiDangKy.CHO_XAC_NHAN) {
            throw new ConflictException("Chỉ xác nhận được đăng ký đang chờ xác nhận");
        }
        dangKy.setTrangThai(TrangThaiDangKy.DA_XAC_NHAN);
        registrationNotifier.notifyRegistrationCustomer(dangKy, "Đăng ký tiêm đã được xác nhận",
                "Trung tâm đã xác nhận đăng ký tiêm của bạn. Vui lòng đến đúng giờ và địa điểm bên dưới.");
        return DangKyTiemResponse.fromEntity(dangKy);
    }

    @Override
    @Transactional
    public DangKyTiemResponse completeRegistration(Long maDangKy, CompleteRegistrationRequest request,
                                                   Long currentAccountId) {
        DangKyTiem dangKy = lockRegistration(maDangKy);
        if (!ACTIVE_STATUSES.contains(dangKy.getTrangThai())) {
            throw new ConflictException("Đăng ký đã tiêm hoặc đã bị hủy");
        }
        NhanVien nhanVien = nhanVienRepository.findByTaiKhoan_MaTaiKhoan(currentAccountId).orElse(null);
        KhoVacXin lot = takeStockForRegistration(dangKy, request.maLoKho());
        phieuNhapXuatKhoRepository.save(PhieuNhapXuatKho.builder()
                .loKho(lot)
                .nhanVien(nhanVien)
                .loaiPhieu(LoaiPhieu.XUAT)
                .ngayThucHien(LocalDateTime.now())
                .soLuong(dangKy.getSoLuong())
                .maYeuCau("DANG-KY-" + maDangKy)
                .maBamYeuCau(tokenGenerator.hash("DANG_KY|" + maDangKy))
                .build());

        nguoiDungRepository.findCustomerByIdForUpdate(dangKy.getNguoiDung().getMaNguoiDung());
        HoSoBenhAn hoSo = hoSoBenhAnRepository
                .findFirstByNguoiDung_MaNguoiDungOrderByMaHoSoDesc(dangKy.getNguoiDung().getMaNguoiDung())
                .orElseGet(() -> hoSoBenhAnRepository.save(HoSoBenhAn.builder()
                        .nguoiDung(dangKy.getNguoiDung())
                        .nhanVien(nhanVien)
                        .ngayLap(LocalDate.now())
                        .build()));
        String lieuLuong = QuerySupport.blankToNull(request.lieuLuong());
        LocalDateTime thoiGianTiem = LocalDateTime.now();
        lichSuTiemKeDonRepository.saveAll(IntStream.range(0, dangKy.getSoLuong())
                .mapToObj(mui -> LichSuTiemKeDon.builder()
                        .hoSo(hoSo)
                        .nhanVien(nhanVien)
                        .vacXin(dangKy.getVacXin())
                        .loKho(lot)
                        .loaiBanGhi(LoaiBanGhi.TIEM)
                        .thoiGianTiem(thoiGianTiem)
                        .diaDiem(dangKy.getLichTiem() != null ? dangKy.getLichTiem().getDiaDiem() : null)
                        .lieuLuong(lieuLuong != null ? lieuLuong : dangKy.getVacXin().getHamLuong())
                        .phanUngSauTiem(QuerySupport.blankToNull(request.phanUngSauTiem()))
                        .thoiGianTiemTiepTheo(request.thoiGianTiemTiepTheo())
                        .build())
                .toList());

        dangKy.setTrangThai(TrangThaiDangKy.DA_TIEM);
        return DangKyTiemResponse.fromEntity(dangKy);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KhoVacXinResponse> getUsableLotsForRegistration(Long maDangKy) {
        DangKyTiem dangKy = dangKyTiemRepository.findRegistrationById(maDangKy)
                .orElseThrow(() -> new ResourceNotFoundException("đăng ký tiêm", maDangKy));
        LocalDate homNay = LocalDate.now();
        return khoVacXinRepository.findUsableLots(dangKy.getVacXin().getMaVacXin(), dangKy.getSoLuong(), homNay)
                .stream()
                .map(lot -> KhoVacXinResponse.fromEntity(lot, homNay))
                .toList();
    }

    @Override
    @Transactional
    public DangKyTiemResponse markRegistrationNoShow(Long maDangKy) {
        DangKyTiem dangKy = lockRegistration(maDangKy);
        if (!ACTIVE_STATUSES.contains(dangKy.getTrangThai())) {
            throw new ConflictException("Chỉ đánh dấu vắng mặt được đăng ký đang chờ xác nhận hoặc đã xác nhận");
        }
        if (dangKy.getLichTiem() == null) {
            throw new BadRequestException("Đăng ký chưa chọn đợt tiêm, không thể đánh dấu vắng mặt");
        }
        if (dangKy.getLichTiem().getThoiGianTiem().isAfter(LocalDateTime.now())) {
            throw new ConflictException("Đợt tiêm chưa diễn ra, chưa thể đánh dấu vắng mặt");
        }
        markNoShow(dangKy);
        return DangKyTiemResponse.fromEntity(dangKy);
    }

    @Override
    @Transactional
    public int markOverdueRegistrationsNoShow() {
        LocalDateTime hanChot = LocalDateTime.now().minus(registrationProperties.noShowGracePeriod());
        int soDangKy = 0;
        for (Long maDangKy : dangKyTiemRepository.findOverdueRegistrationIds(ACTIVE_STATUSES, hanChot)) {
            DangKyTiem dangKy = lockRegistration(maDangKy);
            if (ACTIVE_STATUSES.contains(dangKy.getTrangThai())) {
                markNoShow(dangKy);
                soDangKy++;
            }
        }
        return soDangKy;
    }

    private void markNoShow(DangKyTiem dangKy) {
        dangKy.setTrangThai(TrangThaiDangKy.VANG_MAT);
        registrationNotifier.notifyRegistrationCustomer(dangKy, "Bạn đã vắng mặt buổi tiêm",
                "Trung tâm ghi nhận bạn không đến buổi tiêm bên dưới nên đăng ký đã được đóng. "
                        + "Nếu vẫn muốn tiêm, bạn hãy đăng ký một đợt tiêm mới.");
    }

    private NguoiDung resolveCustomer(DangKyTiemRequest request, Long currentAccountId, boolean laKhachHang) {
        if (laKhachHang) {
            return findOwnCustomer(currentAccountId);
        }
        if (request.maNguoiDung() == null) {
            throw new BadRequestException("Nhân viên đăng ký hộ phải chọn khách hàng (maNguoiDung)");
        }
        return nguoiDungRepository.findActiveCustomerById(request.maNguoiDung())
                .orElseThrow(() -> new ResourceNotFoundException("khách hàng", request.maNguoiDung()));
    }

    private NguoiDung findOwnCustomer(Long currentAccountId) {
        return nguoiDungRepository.findActiveCustomerByAccountId(currentAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("hồ sơ khách hàng của tài khoản", currentAccountId));
    }

    private LichTiemChung reserveScheduleSlots(Long maLichTiem, VacXin vacXin, NguoiDung nguoiDung, int soLuong) {
        LichTiemChung lich = lichTiemChungRepository.findActiveScheduleByIdForUpdate(maLichTiem)
                .orElseThrow(() -> new ResourceNotFoundException("lịch tiêm", maLichTiem));
        if (!lich.getVacXin().getMaVacXin().equals(vacXin.getMaVacXin())) {
            throw new BadRequestException("Lịch tiêm này không dùng vắc xin đã chọn");
        }
        if (!lich.getThoiGianTiem().isAfter(LocalDateTime.now())) {
            throw new ConflictException("Lịch tiêm đã diễn ra, không thể đăng ký");
        }
        if (dangKyTiemRepository.existsRegistrationForSchedule(nguoiDung.getMaNguoiDung(), maLichTiem, ACTIVE_STATUSES)) {
            throw new ConflictException("Khách hàng đã đăng ký lịch tiêm này");
        }
        if (lich.getSoLuongDuKien() != null) {
            long daDangKy = dangKyTiemRepository.sumBookedSlotsBySchedule(List.of(maLichTiem), TrangThaiDangKy.DA_HUY)
                    .stream().mapToLong(DangKyTiemRepository.ScheduleBooking::getSoLuong).sum();
            long conLai = Math.max(0, lich.getSoLuongDuKien() - daDangKy);
            if (soLuong > conLai) {
                throw new ConflictException("Lịch tiêm chỉ còn " + conLai + " chỗ");
            }
        }
        return lich;
    }

    private KhoVacXin takeStockForRegistration(DangKyTiem dangKy, Long maLoKho) {
        int soLuong = dangKy.getSoLuong();
        VacXin vacXin = dangKy.getVacXin();
        LocalDate homNay = LocalDate.now();
        KhoVacXin lot;
        if (maLoKho != null) {
            lot = khoVacXinRepository.findActiveLotByIdForUpdate(maLoKho)
                    .orElseThrow(() -> new ResourceNotFoundException("lô vắc xin", maLoKho));
            if (!lot.getVacXin().getMaVacXin().equals(vacXin.getMaVacXin())) {
                throw new BadRequestException("Lô này không phải vắc xin của đăng ký");
            }
            if (lot.getHanSuDung() != null && lot.getHanSuDung().isBefore(homNay)) {
                throw new ConflictException("Lô vắc xin đã hết hạn sử dụng");
            }
            if (lot.getSoLuongTon() < soLuong) {
                throw new ConflictException("Số lượng vắc xin trong lô không đủ (còn " + lot.getSoLuongTon() + ")");
            }
        } else {
            List<KhoVacXin> usableLots = khoVacXinRepository.findUsableLotsForUpdate(
                    vacXin.getMaVacXin(), soLuong, homNay, PageRequest.of(0, 2));
            if (usableLots.isEmpty()) {
                throw new ConflictException("Không còn lô " + vacXin.getTenVacXin() + " nào còn hạn đủ " + soLuong + " liều");
            }
            if (usableLots.size() > 1) {
                throw new BadRequestException("Vắc xin " + vacXin.getTenVacXin()
                        + " đang có nhiều lô còn hạn, vui lòng chọn lô đã dùng (maLoKho)");
            }
            lot = usableLots.getFirst();
        }
        lot.setSoLuongTon(lot.getSoLuongTon() - soLuong);
        return lot;
    }

    private DangKyTiem lockRegistration(Long maDangKy) {
        return dangKyTiemRepository.findRegistrationByIdForUpdate(maDangKy)
                .orElseThrow(() -> new ResourceNotFoundException("đăng ký tiêm", maDangKy));
    }

    private static void ensureVisibleTo(DangKyTiem dangKy, Long currentAccountId, boolean laKhachHang) {
        if (!laKhachHang) {
            return;
        }
        TaiKhoan taiKhoan = dangKy.getNguoiDung().getTaiKhoan();
        if (taiKhoan == null || !taiKhoan.getMaTaiKhoan().equals(currentAccountId)) {
            throw new ResourceNotFoundException("đăng ký tiêm", dangKy.getMaDangKy());
        }
    }
}
