package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.ThongTinDichBenh;
import vaccinationmanagement.entity.VacXin;

import java.time.LocalDate;

public record ThongTinDichBenhResponse(
        Long maDichBenh,
        Long maVacXinPhong,
        String tenVacXinPhong,
        LocalDate thoiDiemKhaoSat,
        String diaChi,
        String loaiBenhDich,
        Integer soNguoiBiNhiem,
        String duongLayNhiem,
        String tacHaiSucKhoe,
        String ghiChu
) {

    public static ThongTinDichBenhResponse fromEntity(ThongTinDichBenh e) {
        VacXin vx = e.getVacXinPhong();
        return new ThongTinDichBenhResponse(
                e.getMaDichBenh(),
                vx != null ? vx.getMaVacXin() : null,
                vx != null ? vx.getTenVacXin() : null,
                e.getThoiDiemKhaoSat(),
                e.getDiaChi(),
                e.getLoaiBenhDich(),
                e.getSoNguoiBiNhiem(),
                e.getDuongLayNhiem(),
                e.getTacHaiSucKhoe(),
                e.getGhiChu());
    }
}
