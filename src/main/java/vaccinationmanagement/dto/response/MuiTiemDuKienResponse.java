package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MuiTiemDuKienResponse(
        Long maVacXin,
        String tenVacXin,
        String phongTriBenh,
        BigDecimal giaBan,
        LocalDateTime thoiGianTiemDuKien,
        boolean quaHan,
        Long maChiTiet,
        LoaiBanGhi loaiBanGhi
) {

    public static MuiTiemDuKienResponse fromEntity(LichSuTiemKeDon e, LocalDateTime now) {
        VacXin vx = e.getVacXin();
        return new MuiTiemDuKienResponse(
                vx.getMaVacXin(),
                vx.getTenVacXin(),
                vx.getPhongTriBenh(),
                vx.getGiaBan(),
                e.getThoiGianTiemTiepTheo(),
                e.getThoiGianTiemTiepTheo().isBefore(now),
                e.getMaChiTiet(),
                e.getLoaiBanGhi());
    }
}
