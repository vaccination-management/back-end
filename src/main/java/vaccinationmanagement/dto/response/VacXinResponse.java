package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.VacXin;

import java.time.LocalDate;

public record VacXinResponse(
        Long maVacXin,
        String tenVacXin,
        String loaiVacXin,
        String phongTriBenh,
        String soGiayPhep,
        String nuocSanXuat,
        String hamLuong,
        LocalDate hanSuDung,
        String dieuKienBaoQuan,
        String doTuoiTiemChung,
        String tinhTrang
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
                e.getHanSuDung(),
                e.getDieuKienBaoQuan(),
                e.getDoTuoiTiemChung(),
                e.getTinhTrang());
    }
}
