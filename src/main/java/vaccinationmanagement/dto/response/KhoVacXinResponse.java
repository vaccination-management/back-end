package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.KhoVacXin;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TinhTrangLoKho;

import java.time.LocalDate;

public record KhoVacXinResponse(
        Long maLoKho,
        Long maVacXin,
        String tenVacXin,
        String loaiVacXin,
        String nuocSanXuat,
        String doTuoiTiemChung,
        String soLo,
        LocalDate ngayNhan,
        LocalDate hanSuDung,
        Integer soLuongTon,
        TinhTrangLoKho tinhTrang
) {

    public static KhoVacXinResponse fromEntity(KhoVacXin e, LocalDate homNay) {
        VacXin v = e.getVacXin();
        return new KhoVacXinResponse(
                e.getMaLoKho(),
                v.getMaVacXin(),
                v.getTenVacXin(),
                v.getLoaiVacXin(),
                v.getNuocSanXuat(),
                v.getDoTuoiTiemChung(),
                e.getSoLo(),
                e.getNgayNhan(),
                e.getHanSuDung(),
                e.getSoLuongTon(),
                tinhTrangOf(e, homNay));
    }

    private static TinhTrangLoKho tinhTrangOf(KhoVacXin e, LocalDate homNay) {
        if (e.getHanSuDung() != null && e.getHanSuDung().isBefore(homNay)) {
            return TinhTrangLoKho.HET_HAN;
        }
        return e.getSoLuongTon() != null && e.getSoLuongTon() > 0 ? TinhTrangLoKho.CON_HANG : TinhTrangLoKho.HET_HANG;
    }
}
