package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.ThacMacTuVan;

import java.time.LocalDateTime;

public record ThacMacTuVanResponse(
        Long maCauHoi,
        Long maNguoiDung,
        String tenNguoiDung,
        Long maNhanVien,
        String tenNhanVien,
        String email,
        String noiDungCauHoi,
        String noiDungTraLoi,
        LocalDateTime ngayTao,
        boolean laCauHoiThuongGap
) {

    public static ThacMacTuVanResponse fromEntity(ThacMacTuVan e) {
        NguoiDung nd = e.getNguoiDung();
        NhanVien nv = e.getNhanVien();
        return new ThacMacTuVanResponse(
                e.getMaCauHoi(),
                nd != null ? nd.getMaNguoiDung() : null,
                nd != null ? nd.getHoTen() : null,
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null,
                e.getEmail(),
                e.getNoiDungCauHoi(),
                e.getNoiDungTraLoi(),
                e.getNgayTao(),
                e.isLaCauHoiThuongGap());
    }
}
