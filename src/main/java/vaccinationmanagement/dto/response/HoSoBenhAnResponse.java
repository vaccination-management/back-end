package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.HoSoBenhAn;
import vaccinationmanagement.entity.NhanVien;

import java.time.LocalDate;

public record HoSoBenhAnResponse(
        Long maHoSo,
        Long maNguoiDung,
        String tenNguoiDung,
        Long maNhanVien,
        String tenNhanVien,
        LocalDate ngayLap,
        String ghiChu
) {

    public static HoSoBenhAnResponse fromEntity(HoSoBenhAn e) {
        NhanVien nv = e.getNhanVien();
        return new HoSoBenhAnResponse(
                e.getMaHoSo(),
                e.getNguoiDung().getMaNguoiDung(),
                e.getNguoiDung().getHoTen(),
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null,
                e.getNgayLap(),
                e.getGhiChu());
    }
}
