package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.GiaoDichNhaCungCap;
import vaccinationmanagement.entity.NhanVien;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GiaoDichNhaCungCapResponse(
        Long maGiaoDich,
        Long maNhaCungCap,
        String tenNhaCungCap,
        Long maVacXin,
        String tenVacXin,
        Long maNhanVien,
        String tenNhanVien,
        String maHoaDon,
        LocalDateTime ngayGiaoDich,
        Integer soLuong,
        BigDecimal gia
) {

    public static GiaoDichNhaCungCapResponse fromEntity(GiaoDichNhaCungCap e) {
        NhanVien nv = e.getNhanVien();
        return new GiaoDichNhaCungCapResponse(
                e.getMaGiaoDich(),
                e.getNhaCungCap().getMaNhaCungCap(),
                e.getNhaCungCap().getTenNhaCungCap(),
                e.getVacXin().getMaVacXin(),
                e.getVacXin().getTenVacXin(),
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null,
                e.getMaHoaDon(),
                e.getNgayGiaoDich(),
                e.getSoLuong(),
                e.getGia());
    }
}
