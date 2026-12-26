package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.NhanVien;

public record NhanVienPhuTrachResponse(
        Long maNhanVien,
        String hoTen
) {

    public static NhanVienPhuTrachResponse fromEntity(NhanVien e) {
        return new NhanVienPhuTrachResponse(e.getMaNhanVien(), e.getHoTen());
    }
}
