package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.PhieuNhapXuatKho;
import vaccinationmanagement.entity.enumeration.LoaiPhieu;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PhieuNhapXuatKhoResponse(
        Long maPhieuKho,
        Long maLoKho,
        String soLo,
        String tenVacXin,
        Long maNhanVien,
        String tenNhanVien,
        LoaiPhieu loaiPhieu,
        LocalDateTime ngayThucHien,
        Integer soLuong,
        BigDecimal donGiaNhap
) {

    public static PhieuNhapXuatKhoResponse fromEntity(PhieuNhapXuatKho e) {
        NhanVien nv = e.getNhanVien();
        return new PhieuNhapXuatKhoResponse(
                e.getMaPhieuKho(),
                e.getLoKho().getMaLoKho(),
                e.getLoKho().getSoLo(),
                e.getLoKho().getVacXin().getTenVacXin(),
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null,
                e.getLoaiPhieu(),
                e.getNgayThucHien(),
                e.getSoLuong(),
                e.getDonGiaNhap());
    }
}
