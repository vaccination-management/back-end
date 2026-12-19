package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.HoSoBenhAn;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.enumeration.GioiTinh;

import java.time.LocalDate;

public record HoSoBenhAnResponse(
        Long maHoSo,
        Long maNguoiDung,
        String tenNguoiDung,
        LocalDate ngaySinh,
        GioiTinh gioiTinh,
        String soDienThoai,
        String nguoiGiamHo,
        Long maNhanVien,
        String tenNhanVien,
        LocalDate ngayLap,
        String ghiChu
) {

    public static HoSoBenhAnResponse fromEntity(HoSoBenhAn e) {
        NguoiDung nd = e.getNguoiDung();
        NhanVien nv = e.getNhanVien();
        return new HoSoBenhAnResponse(
                e.getMaHoSo(),
                nd.getMaNguoiDung(),
                nd.getHoTen(),
                nd.getNgaySinh(),
                nd.getGioiTinh(),
                nd.getSoDienThoai(),
                nd.getNguoiGiamHo(),
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null,
                e.getNgayLap(),
                e.getGhiChu());
    }
}
