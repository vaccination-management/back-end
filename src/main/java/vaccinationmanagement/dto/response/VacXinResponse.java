package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.VacXin;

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
        String donViTinh
) {

    public static VacXinResponse fromEntity(VacXin e) {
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
                e.getDonViTinh());
    }
}
