package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.GiaoDichNhaCungCap;
import vaccinationmanagement.entity.NhanVien;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public record GiaoDichNhaCungCapResponse(
        Long maGiaoDich,
        String maHoaDon,
        LocalDateTime ngayGiaoDich,
        Long maNhaCungCap,
        String tenNhaCungCap,
        Long maVacXin,
        String tenVacXin,
        Integer soLuong,
        BigDecimal gia,
        BigDecimal donGia,
        Long maNhanVien,
        String tenNhanVien
) {

    public static GiaoDichNhaCungCapResponse fromEntity(GiaoDichNhaCungCap e) {
        NhanVien nv = e.getNhanVien();
        BigDecimal donGia = e.getGia() != null && e.getSoLuong() != null && e.getSoLuong() > 0
                ? e.getGia().divide(BigDecimal.valueOf(e.getSoLuong()), 2, RoundingMode.HALF_UP)
                : null;
        return new GiaoDichNhaCungCapResponse(
                e.getMaGiaoDich(),
                e.getMaHoaDon(),
                e.getNgayGiaoDich(),
                e.getNhaCungCap().getMaNhaCungCap(),
                e.getNhaCungCap().getTenNhaCungCap(),
                e.getVacXin().getMaVacXin(),
                e.getVacXin().getTenVacXin(),
                e.getSoLuong(),
                e.getGia(),
                donGia,
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null);
    }
}
