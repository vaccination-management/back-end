package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.VacXin;

import java.time.LocalDateTime;

public record LichSuTiemKeDonResponse(
        Long maChiTiet,
        Long maHoSo,
        Long maNhanVien,
        String tenNhanVien,
        Long maVacXin,
        String tenVacXin,
        String loaiBanGhi,
        LocalDateTime thoiGianTiem,
        String diaDiem,
        String lieuLuong,
        String phanUngSauTiem,
        LocalDateTime thoiGianTiemTiepTheo
) {

    public static LichSuTiemKeDonResponse fromEntity(LichSuTiemKeDon e) {
        NhanVien nv = e.getNhanVien();
        VacXin vx = e.getVacXin();
        return new LichSuTiemKeDonResponse(
                e.getMaChiTiet(),
                e.getHoSo().getMaHoSo(),
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null,
                vx != null ? vx.getMaVacXin() : null,
                vx != null ? vx.getTenVacXin() : null,
                e.getLoaiBanGhi(),
                e.getThoiGianTiem(),
                e.getDiaDiem(),
                e.getLieuLuong(),
                e.getPhanUngSauTiem(),
                e.getThoiGianTiemTiepTheo());
    }
}
