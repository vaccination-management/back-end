package vaccinationmanagement.service.support;

import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public final class NextDosePlanner {

    private static final Comparator<LichSuTiemKeDon> RECORDED_ORDER = Comparator
            .comparing(LichSuTiemKeDon::getThoiGianTiem, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(LichSuTiemKeDon::getMaChiTiet);

    private NextDosePlanner() {
    }

    public static List<LichSuTiemKeDon> findPendingDosePlans(Collection<LichSuTiemKeDon> lichSuTiem) {
        return lichSuTiem.stream()
                .filter(lichSu -> lichSu.getVacXin() != null)
                .collect(Collectors.groupingBy(lichSu -> lichSu.getVacXin().getMaVacXin()))
                .values().stream()
                .map(NextDosePlanner::findPendingDosePlan)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing(LichSuTiemKeDon::getThoiGianTiemTiepTheo))
                .toList();
    }

    private static Optional<LichSuTiemKeDon> findPendingDosePlan(List<LichSuTiemKeDon> cungVacXin) {
        return cungVacXin.stream()
                .filter(lichSu -> lichSu.getThoiGianTiemTiepTheo() != null)
                .max(RECORDED_ORDER)
                .filter(keHoach -> cungVacXin.stream().noneMatch(lichSu ->
                        lichSu.getLoaiBanGhi() == LoaiBanGhi.TIEM && RECORDED_ORDER.compare(lichSu, keHoach) > 0));
    }
}
