package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.KyThongKe;
import vaccinationmanagement.dto.request.ThongKeRequest;
import vaccinationmanagement.dto.request.ThongKeTonKhoRequest;
import vaccinationmanagement.dto.response.ThongKeDoanhThuResponse;
import vaccinationmanagement.dto.response.ThongKeTiemChungResponse;
import vaccinationmanagement.dto.response.ThongKeTonKhoResponse;
import vaccinationmanagement.dto.response.ThongKeTongQuanResponse;
import vaccinationmanagement.entity.enumeration.TinhTrangVacXin;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;
import vaccinationmanagement.entity.enumeration.TrangThaiGui;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.repository.DangKyTiemRepository;
import vaccinationmanagement.repository.GiaoDichKhachHangRepository;
import vaccinationmanagement.repository.GiaoDichNhaCungCapRepository;
import vaccinationmanagement.repository.KhoVacXinRepository;
import vaccinationmanagement.repository.LichSuTiemKeDonRepository;
import vaccinationmanagement.repository.LichTiemChungRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhacLichTiemRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.PhanHoiSauTiemRepository;
import vaccinationmanagement.repository.PhieuNhapXuatKhoRepository;
import vaccinationmanagement.repository.ThacMacTuVanRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.service.StatisticsService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private static final int NGUONG_SAP_HET_MAC_DINH = 10;
    private static final int SO_NGAY_SAP_HET_HAN_MAC_DINH = 30;
    private static final int SO_NGAY_LICH_TIEM_SAP_TOI = 7;
    private static final int SO_NGAY_PHAN_HOI_GAN_DAY = 7;
    private static final int SO_KY_TOI_DA = 400;

    private final NguoiDungRepository nguoiDungRepository;
    private final NhanVienRepository nhanVienRepository;
    private final VacXinRepository vacXinRepository;
    private final KhoVacXinRepository khoVacXinRepository;
    private final PhieuNhapXuatKhoRepository phieuNhapXuatKhoRepository;
    private final DangKyTiemRepository dangKyTiemRepository;
    private final LichTiemChungRepository lichTiemChungRepository;
    private final LichSuTiemKeDonRepository lichSuTiemKeDonRepository;
    private final GiaoDichKhachHangRepository giaoDichKhachHangRepository;
    private final GiaoDichNhaCungCapRepository giaoDichNhaCungCapRepository;
    private final ThacMacTuVanRepository thacMacTuVanRepository;
    private final PhanHoiSauTiemRepository phanHoiSauTiemRepository;
    private final NhacLichTiemRepository nhacLichTiemRepository;

    @Override
    @Transactional(readOnly = true)
    public ThongKeTongQuanResponse getOverviewStatistics() {
        LocalDateTime now = LocalDateTime.now();
        LocalDate homNay = now.toLocalDate();
        LocalDateTime dauHomNay = homNay.atStartOfDay();
        LocalDateTime dauNgayMai = homNay.plusDays(1).atStartOfDay();
        LocalDateTime dauThang = homNay.withDayOfMonth(1).atStartOfDay();

        List<Long> maVacXins = vacXinRepository.findActiveVaccineIds();
        long soVacXinConHang = maVacXins.isEmpty() ? 0 : khoVacXinRepository
                .sumUsableStockByVaccine(maVacXins, homNay).stream()
                .filter(tonKho -> tonKho.getSoLuongTon() > 0)
                .count();

        return new ThongKeTongQuanResponse(
                now,
                nguoiDungRepository.countActiveCustomers(),
                nhanVienRepository.countActiveEmployees(),
                maVacXins.size(),
                maVacXins.size() - soVacXinConHang,
                dangKyTiemRepository.countRegistrationsByStatus(TrangThaiDangKy.CHO_XAC_NHAN),
                dangKyTiemRepository.countRegistrationsByStatus(TrangThaiDangKy.DA_XAC_NHAN),
                lichTiemChungRepository.countActiveSchedulesBetween(now, now.plusDays(SO_NGAY_LICH_TIEM_SAP_TOI)),
                lichSuTiemKeDonRepository.countShotsBetween(dauHomNay, dauNgayMai),
                lichSuTiemKeDonRepository.countShotsBetween(dauThang, dauNgayMai),
                giaoDichKhachHangRepository.sumCustomerRevenueBetween(dauHomNay, dauNgayMai),
                giaoDichKhachHangRepository.sumCustomerRevenueBetween(dauThang, dauNgayMai),
                khoVacXinRepository.findLowStockLots(NGUONG_SAP_HET_MAC_DINH, homNay, PageRequest.of(0, 1))
                        .getTotalElements(),
                khoVacXinRepository.findExpiringLots(homNay, homNay.plusDays(SO_NGAY_SAP_HET_HAN_MAC_DINH),
                        PageRequest.of(0, 1)).getTotalElements(),
                thacMacTuVanRepository.countUnansweredConsultations(),
                phanHoiSauTiemRepository.countPostVaccinationFeedbacksBetween(
                        now.minusDays(SO_NGAY_PHAN_HOI_GAN_DAY), now),
                nhacLichTiemRepository.countRemindersByStatus(TrangThaiGui.THAT_BAI));
    }

    @Override
    @Transactional(readOnly = true)
    public ThongKeDoanhThuResponse getRevenueStatistics(ThongKeRequest request) {
        LocalDate tuNgay = resolveFromDate(request.tuNgay());
        LocalDate denNgay = resolveToDate(tuNgay, request.denNgay());
        KyThongKe nhomTheo = request.nhomTheo() != null ? request.nhomTheo() : KyThongKe.NGAY;
        List<LocalDate> cacKy = buildPeriodStarts(tuNgay, denNgay, nhomTheo);
        LocalDateTime tuThoiDiem = tuNgay.atStartOfDay();
        LocalDateTime truocThoiDiem = denNgay.plusDays(1).atStartOfDay();

        Map<LocalDate, BigDecimal> doanhThu = new HashMap<>();
        Map<LocalDate, Long> soGiaoDich = new HashMap<>();
        for (GiaoDichKhachHangRepository.DailyRevenue ngay
                : giaoDichKhachHangRepository.sumCustomerRevenueByDay(tuThoiDiem, truocThoiDiem)) {
            LocalDate ky = periodStart(LocalDate.of(ngay.getNam(), ngay.getThang(), ngay.getNgay()), nhomTheo);
            doanhThu.merge(ky, ngay.getTongTien(), BigDecimal::add);
            soGiaoDich.merge(ky, ngay.getSoGiaoDich(), Long::sum);
        }
        Map<LocalDate, BigDecimal> chiPhi = new HashMap<>();
        for (GiaoDichNhaCungCapRepository.DailyCost ngay
                : giaoDichNhaCungCapRepository.sumSupplierCostByDay(tuThoiDiem, truocThoiDiem)) {
            LocalDate ky = periodStart(LocalDate.of(ngay.getNam(), ngay.getThang(), ngay.getNgay()), nhomTheo);
            chiPhi.merge(ky, ngay.getTongTien(), BigDecimal::add);
        }

        List<ThongKeDoanhThuResponse.KyDoanhThu> theoKy = new ArrayList<>();
        for (LocalDate ky : cacKy) {
            BigDecimal thu = doanhThu.getOrDefault(ky, BigDecimal.ZERO);
            BigDecimal chi = chiPhi.getOrDefault(ky, BigDecimal.ZERO);
            theoKy.add(new ThongKeDoanhThuResponse.KyDoanhThu(
                    periodLabel(ky, nhomTheo),
                    max(ky, tuNgay),
                    min(periodEnd(ky, nhomTheo), denNgay),
                    thu,
                    chi,
                    thu.subtract(chi),
                    soGiaoDich.getOrDefault(ky, 0L)));
        }
        BigDecimal tongDoanhThu = doanhThu.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tongChiPhi = chiPhi.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        List<ThongKeDoanhThuResponse.DoanhThuVacXin> theoVacXin = giaoDichKhachHangRepository
                .sumCustomerRevenueByVaccine(tuThoiDiem, truocThoiDiem).stream()
                .map(v -> new ThongKeDoanhThuResponse.DoanhThuVacXin(
                        v.getMaVacXin(), v.getTenVacXin(), v.getSoLuong(), v.getTongTien()))
                .toList();
        return new ThongKeDoanhThuResponse(tuNgay, denNgay, nhomTheo, tongDoanhThu, tongChiPhi,
                tongDoanhThu.subtract(tongChiPhi), soGiaoDich.values().stream().mapToLong(Long::longValue).sum(),
                theoKy, theoVacXin);
    }

    @Override
    @Transactional(readOnly = true)
    public ThongKeTiemChungResponse getVaccinationStatistics(ThongKeRequest request) {
        LocalDate tuNgay = resolveFromDate(request.tuNgay());
        LocalDate denNgay = resolveToDate(tuNgay, request.denNgay());
        KyThongKe nhomTheo = request.nhomTheo() != null ? request.nhomTheo() : KyThongKe.NGAY;
        List<LocalDate> cacKy = buildPeriodStarts(tuNgay, denNgay, nhomTheo);
        LocalDateTime tuThoiDiem = tuNgay.atStartOfDay();
        LocalDateTime truocThoiDiem = denNgay.plusDays(1).atStartOfDay();

        Map<LocalDate, Long> soMui = new HashMap<>();
        for (LichSuTiemKeDonRepository.DailyShotCount ngay
                : lichSuTiemKeDonRepository.countShotsByDay(tuThoiDiem, truocThoiDiem)) {
            LocalDate ky = periodStart(LocalDate.of(ngay.getNam(), ngay.getThang(), ngay.getNgay()), nhomTheo);
            soMui.merge(ky, ngay.getSoLuong(), Long::sum);
        }
        List<ThongKeTiemChungResponse.KyTiemChung> theoKy = cacKy.stream()
                .map(ky -> new ThongKeTiemChungResponse.KyTiemChung(
                        periodLabel(ky, nhomTheo),
                        max(ky, tuNgay),
                        min(periodEnd(ky, nhomTheo), denNgay),
                        soMui.getOrDefault(ky, 0L)))
                .toList();
        List<ThongKeTiemChungResponse.MuiTiemVacXin> theoVacXin = lichSuTiemKeDonRepository
                .countShotsByVaccine(tuThoiDiem, truocThoiDiem).stream()
                .map(v -> new ThongKeTiemChungResponse.MuiTiemVacXin(v.getMaVacXin(), v.getTenVacXin(), v.getSoLuong()))
                .toList();
        Map<TrangThaiDangKy, Long> dangKy = new EnumMap<>(TrangThaiDangKy.class);
        Arrays.stream(TrangThaiDangKy.values()).forEach(trangThai -> dangKy.put(trangThai, 0L));
        dangKyTiemRepository.countRegistrationsByStatusBetween(tuThoiDiem, truocThoiDiem)
                .forEach(dem -> dangKy.put(dem.getTrangThai(), dem.getSoLuong()));

        return new ThongKeTiemChungResponse(
                tuNgay,
                denNgay,
                nhomTheo,
                lichSuTiemKeDonRepository.countShotsBetween(tuThoiDiem, truocThoiDiem),
                lichSuTiemKeDonRepository.countVaccinatedCustomersBetween(tuThoiDiem, truocThoiDiem),
                phanHoiSauTiemRepository.countPostVaccinationFeedbacksBetween(tuThoiDiem, truocThoiDiem),
                theoKy,
                theoVacXin,
                dangKy.entrySet().stream()
                        .map(e -> new ThongKeTiemChungResponse.DangKyTheoTrangThai(e.getKey(), e.getValue()))
                        .toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ThongKeTonKhoResponse getInventoryStatistics(ThongKeTonKhoRequest request) {
        LocalDate homNay = LocalDate.now();
        LocalDate tuNgay = resolveFromDate(request.tuNgay());
        LocalDate denNgay = resolveToDate(tuNgay, request.denNgay());
        int nguongSapHet = request.nguongSapHet() != null ? request.nguongSapHet() : NGUONG_SAP_HET_MAC_DINH;
        int soNgaySapHetHan = request.soNgaySapHetHan() != null
                ? request.soNgaySapHetHan()
                : SO_NGAY_SAP_HET_HAN_MAC_DINH;

        Map<Long, PhieuNhapXuatKhoRepository.VaccineStockMovement> nhapXuat = phieuNhapXuatKhoRepository
                .sumStockMovementsByVaccine(tuNgay.atStartOfDay(), denNgay.plusDays(1).atStartOfDay()).stream()
                .collect(Collectors.toMap(PhieuNhapXuatKhoRepository.VaccineStockMovement::getMaVacXin,
                        Function.identity()));
        List<ThongKeTonKhoResponse.TonKhoVacXin> vacXin = khoVacXinRepository.summarizeStockByVaccine(homNay).stream()
                .map(tonKho -> {
                    PhieuNhapXuatKhoRepository.VaccineStockMovement phieu = nhapXuat.get(tonKho.getMaVacXin());
                    return new ThongKeTonKhoResponse.TonKhoVacXin(
                            tonKho.getMaVacXin(),
                            tonKho.getTenVacXin(),
                            tonKho.getDonViTinh(),
                            tonKho.getTonKhaDung(),
                            tonKho.getTonHetHan(),
                            tonKho.getSoLoKhaDung(),
                            tonKho.getHanSuDungGanNhat(),
                            tonKho.getTonKhaDung() > 0 ? TinhTrangVacXin.CON_HANG : TinhTrangVacXin.HET_HANG,
                            phieu != null ? phieu.getSoLuongNhap() : 0,
                            phieu != null ? phieu.getSoLuongXuat() : 0);
                })
                .toList();

        return new ThongKeTonKhoResponse(
                tuNgay,
                denNgay,
                vacXin.stream().mapToLong(ThongKeTonKhoResponse.TonKhoVacXin::tonKhaDung).sum(),
                vacXin.stream().mapToLong(ThongKeTonKhoResponse.TonKhoVacXin::tonHetHan).sum(),
                nhapXuat.values().stream().mapToLong(PhieuNhapXuatKhoRepository.VaccineStockMovement::getSoLuongNhap).sum(),
                nhapXuat.values().stream().mapToLong(PhieuNhapXuatKhoRepository.VaccineStockMovement::getSoLuongXuat).sum(),
                vacXin.stream().filter(v -> v.tinhTrang() == TinhTrangVacXin.HET_HANG).count(),
                nguongSapHet,
                khoVacXinRepository.findLowStockLots(nguongSapHet, homNay, PageRequest.of(0, 1)).getTotalElements(),
                soNgaySapHetHan,
                khoVacXinRepository.findExpiringLots(homNay, homNay.plusDays(soNgaySapHetHan), PageRequest.of(0, 1))
                        .getTotalElements(),
                vacXin);
    }

    private static LocalDate resolveFromDate(LocalDate tuNgay) {
        return tuNgay != null ? tuNgay : LocalDate.now().withDayOfMonth(1);
    }

    private static LocalDate resolveToDate(LocalDate tuNgay, LocalDate denNgay) {
        LocalDate ketThuc = denNgay != null ? denNgay : LocalDate.now();
        if (tuNgay.isAfter(ketThuc)) {
            throw new BadRequestException("Từ ngày phải trước hoặc bằng đến ngày");
        }
        return ketThuc;
    }

    private static List<LocalDate> buildPeriodStarts(LocalDate tuNgay, LocalDate denNgay, KyThongKe nhomTheo) {
        List<LocalDate> cacKy = new ArrayList<>();
        LocalDate cuoi = periodStart(denNgay, nhomTheo);
        for (LocalDate ky = periodStart(tuNgay, nhomTheo); !ky.isAfter(cuoi); ky = periodEnd(ky, nhomTheo).plusDays(1)) {
            if (cacKy.size() == SO_KY_TOI_DA) {
                throw new BadRequestException("Khoảng thời gian quá dài (tối đa " + SO_KY_TOI_DA
                        + " kỳ), hãy thu hẹp khoảng ngày hoặc nhóm theo tháng/năm");
            }
            cacKy.add(ky);
        }
        return cacKy;
    }

    private static LocalDate periodStart(LocalDate ngay, KyThongKe nhomTheo) {
        return switch (nhomTheo) {
            case NGAY -> ngay;
            case THANG -> ngay.withDayOfMonth(1);
            case NAM -> ngay.withDayOfYear(1);
        };
    }

    private static LocalDate periodEnd(LocalDate batDau, KyThongKe nhomTheo) {
        return switch (nhomTheo) {
            case NGAY -> batDau;
            case THANG -> YearMonth.from(batDau).atEndOfMonth();
            case NAM -> batDau.withDayOfYear(batDau.lengthOfYear());
        };
    }

    private static String periodLabel(LocalDate batDau, KyThongKe nhomTheo) {
        return switch (nhomTheo) {
            case NGAY -> batDau.toString();
            case THANG -> YearMonth.from(batDau).toString();
            case NAM -> String.valueOf(batDau.getYear());
        };
    }

    private static LocalDate max(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }

    private static LocalDate min(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? a : b;
    }
}
