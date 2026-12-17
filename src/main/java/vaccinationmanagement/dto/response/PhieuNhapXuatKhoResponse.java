package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.KhoVacXin;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.PhieuNhapXuatKho;
import vaccinationmanagement.entity.enumeration.LoaiPhieu;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PhieuNhapXuatKhoResponse(
        Long maPhieuKho,
        LoaiPhieu loaiPhieu,
        LocalDateTime ngayThucHien,
        Integer soLuong,
        BigDecimal donGiaNhap,
        BigDecimal thanhTien,
        Long maLoKho,
        String soLo,
        Long maVacXin,
        String tenVacXin,
        Integer soLuongTonHienTai,
        Long maNhanVien,
        String tenNhanVien
) {

    public static PhieuNhapXuatKhoResponse fromEntity(PhieuNhapXuatKho e) {
        KhoVacXin lo = e.getLoKho();
        NhanVien nv = e.getNhanVien();
        BigDecimal thanhTien = e.getDonGiaNhap() != null
                ? e.getDonGiaNhap().multiply(BigDecimal.valueOf(e.getSoLuong()))
                : null;
        return new PhieuNhapXuatKhoResponse(
                e.getMaPhieuKho(),
                e.getLoaiPhieu(),
                e.getNgayThucHien(),
                e.getSoLuong(),
                e.getDonGiaNhap(),
                thanhTien,
                lo.getMaLoKho(),
                lo.getSoLo(),
                lo.getVacXin().getMaVacXin(),
                lo.getVacXin().getTenVacXin(),
                lo.getSoLuongTon(),
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null);
    }
}
