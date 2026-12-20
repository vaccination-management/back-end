package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.ThacMacTuVan;

import java.time.LocalDateTime;

public record ThacMacTuVanResponse(
        Long maCauHoi,
        Long maNguoiDung,
        String tenNguoiDung,
        String email,
        String noiDungCauHoi,
        LocalDateTime ngayTao,
        String noiDungTraLoi,
        LocalDateTime thoiGianTraLoi,
        Long maNhanVien,
        String tenNhanVien,
        boolean laCauHoiThuongGap
) {

    public static ThacMacTuVanResponse fromEntity(ThacMacTuVan e) {
        NguoiDung nd = e.getNguoiDung();
        NhanVien nv = e.getNhanVien();
        return new ThacMacTuVanResponse(
                e.getMaCauHoi(),
                nd != null ? nd.getMaNguoiDung() : null,
                nd != null ? nd.getHoTen() : null,
                e.getEmail(),
                e.getNoiDungCauHoi(),
                e.getNgayTao(),
                e.getNoiDungTraLoi(),
                e.getThoiGianTraLoi(),
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null,
                e.isLaCauHoiThuongGap());
    }
}
