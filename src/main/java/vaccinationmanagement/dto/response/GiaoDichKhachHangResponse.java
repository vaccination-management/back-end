package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.GiaoDichKhachHang;
import vaccinationmanagement.entity.NhanVien;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GiaoDichKhachHangResponse(
        Long maGiaoDich,
        Long maNguoiDung,
        String tenNguoiDung,
        Long maNhanVien,
        String tenNhanVien,
        Long maVacXin,
        String tenVacXin,
        String maHoaDon,
        LocalDateTime ngayGiaoDich,
        Integer soLuong,
        BigDecimal gia
) {

    public static GiaoDichKhachHangResponse fromEntity(GiaoDichKhachHang e) {
        NhanVien nv = e.getNhanVien();
        return new GiaoDichKhachHangResponse(
                e.getMaGiaoDich(),
                e.getNguoiDung().getMaNguoiDung(),
                e.getNguoiDung().getHoTen(),
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null,
                e.getVacXin().getMaVacXin(),
                e.getVacXin().getTenVacXin(),
                e.getMaHoaDon(),
                e.getNgayGiaoDich(),
                e.getSoLuong(),
                e.getGia());
    }
}
