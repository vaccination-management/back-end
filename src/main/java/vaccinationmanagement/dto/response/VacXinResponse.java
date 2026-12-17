package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TinhTrangVacXin;

import java.math.BigDecimal;

public record VacXinResponse(
        Long maVacXin,
        String tenVacXin,
        String loaiVacXin,
        String phongTriBenh,
        String soGiayPhep,
        String nuocSanXuat,
        String hamLuong,
        String dieuKienBaoQuan,
        String doTuoiTiemChung,
        BigDecimal giaBan,
        String donViTinh,
        long soLuongTon,
        TinhTrangVacXin tinhTrang
) {

    public static VacXinResponse fromEntity(VacXin e, long soLuongTon) {
        return new VacXinResponse(
                e.getMaVacXin(),
                e.getTenVacXin(),
                e.getLoaiVacXin(),
                e.getPhongTriBenh(),
                e.getSoGiayPhep(),
                e.getNuocSanXuat(),
                e.getHamLuong(),
                e.getDieuKienBaoQuan(),
                e.getDoTuoiTiemChung(),
                e.getGiaBan(),
                e.getDonViTinh(),
                soLuongTon,
                soLuongTon > 0 ? TinhTrangVacXin.CON_HANG : TinhTrangVacXin.HET_HANG);
    }
}
