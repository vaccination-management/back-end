package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.KhoVacXin;
import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;

import java.time.LocalDateTime;

public record LichSuTiemKeDonResponse(
        Long maChiTiet,
        Long maHoSo,
        Long maNhanVien,
        String tenNhanVien,
        Long maVacXin,
        String tenVacXin,
        Long maLoKho,
        String soLo,
        LoaiBanGhi loaiBanGhi,
        LocalDateTime thoiGianTiem,
        String diaDiem,
        String lieuLuong,
        String phanUngSauTiem,
        LocalDateTime thoiGianTiemTiepTheo
) {

    public static LichSuTiemKeDonResponse fromEntity(LichSuTiemKeDon e) {
        NhanVien nv = e.getNhanVien();
        VacXin vx = e.getVacXin();
        KhoVacXin lo = e.getLoKho();
        return new LichSuTiemKeDonResponse(
                e.getMaChiTiet(),
                e.getHoSo().getMaHoSo(),
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null,
                vx != null ? vx.getMaVacXin() : null,
                vx != null ? vx.getTenVacXin() : null,
                lo != null ? lo.getMaLoKho() : null,
                lo != null ? lo.getSoLo() : null,
                e.getLoaiBanGhi(),
                e.getThoiGianTiem(),
                e.getDiaDiem(),
                e.getLieuLuong(),
                e.getPhanUngSauTiem(),
                e.getThoiGianTiemTiepTheo());
    }
}
