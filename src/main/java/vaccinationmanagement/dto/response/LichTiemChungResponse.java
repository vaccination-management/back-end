package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.LichTiemChung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.VacXin;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LichTiemChungResponse(
        Long maLichTiem,
        LocalDateTime thoiGianTiem,
        String diaDiem,
        Long maVacXin,
        String tenVacXin,
        String loaiVacXin,
        String phongTriBenh,
        BigDecimal giaBan,
        String doTuoiKhuyenNghi,
        Integer soLuongDuKien,
        long soChoDaDangKy,
        Integer soChoConLai,
        Long maNhanVien,
        String tenNhanVien,
        String ghiChu
) {

    public static LichTiemChungResponse fromEntity(LichTiemChung e, long soChoDaDangKy) {
        VacXin v = e.getVacXin();
        NhanVien nv = e.getNhanVien();
        Integer soChoConLai = e.getSoLuongDuKien() != null
                ? (int) Math.max(0, e.getSoLuongDuKien() - soChoDaDangKy)
                : null;
        return new LichTiemChungResponse(
                e.getMaLichTiem(),
                e.getThoiGianTiem(),
                e.getDiaDiem(),
                v.getMaVacXin(),
                v.getTenVacXin(),
                v.getLoaiVacXin(),
                v.getPhongTriBenh(),
                v.getGiaBan(),
                e.getDoTuoiKhuyenNghi(),
                e.getSoLuongDuKien(),
                soChoDaDangKy,
                soChoConLai,
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null,
                e.getGhiChu());
    }
}
