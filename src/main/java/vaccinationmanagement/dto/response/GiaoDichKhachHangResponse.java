package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.GiaoDichKhachHang;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.VacXin;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public record GiaoDichKhachHangResponse(
        Long maGiaoDich,
        String maHoaDon,
        LocalDateTime ngayGiaoDich,
        Long maNguoiDung,
        String tenNguoiDung,
        String soDienThoai,
        String diaChi,
        String nguoiGiamHo,
        Long maVacXin,
        String tenVacXin,
        String donViTinh,
        Integer soLuong,
        BigDecimal donGia,
        BigDecimal gia,
        Long maNhanVien,
        String tenNhanVien
) {

    public static GiaoDichKhachHangResponse fromEntity(GiaoDichKhachHang e) {
        NguoiDung nd = e.getNguoiDung();
        VacXin vx = e.getVacXin();
        NhanVien nv = e.getNhanVien();
        BigDecimal donGia = e.getGia() != null && e.getSoLuong() != null && e.getSoLuong() > 0
                ? e.getGia().divide(BigDecimal.valueOf(e.getSoLuong()), 2, RoundingMode.HALF_UP)
                : null;
        return new GiaoDichKhachHangResponse(
                e.getMaGiaoDich(),
                e.getMaHoaDon(),
                e.getNgayGiaoDich(),
                nd.getMaNguoiDung(),
                nd.getHoTen(),
                nd.getSoDienThoai(),
                nd.getDiaChi(),
                nd.getNguoiGiamHo(),
                vx.getMaVacXin(),
                vx.getTenVacXin(),
                vx.getDonViTinh(),
                e.getSoLuong(),
                donGia,
                e.getGia(),
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null);
    }
}
