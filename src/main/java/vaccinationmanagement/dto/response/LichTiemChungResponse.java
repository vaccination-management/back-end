package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.LichTiemChung;
import vaccinationmanagement.entity.NhanVien;

import java.time.LocalDateTime;

public record LichTiemChungResponse(
        Long maLichTiem,
        Long maVacXin,
        String tenVacXin,
        Long maNhanVien,
        String tenNhanVien,
        LocalDateTime thoiGianTiem,
        String diaDiem,
        Integer soLuongDuKien,
        String doTuoiKhuyenNghi,
        String ghiChu
) {

    public static LichTiemChungResponse fromEntity(LichTiemChung e) {
        NhanVien nv = e.getNhanVien();
        return new LichTiemChungResponse(
                e.getMaLichTiem(),
                e.getVacXin().getMaVacXin(),
                e.getVacXin().getTenVacXin(),
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null,
                e.getThoiGianTiem(),
                e.getDiaDiem(),
                e.getSoLuongDuKien(),
                e.getDoTuoiKhuyenNghi(),
                e.getGhiChu());
    }
}
