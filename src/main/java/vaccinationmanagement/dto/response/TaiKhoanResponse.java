package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;

// Never expose the password (matKhau)
public record TaiKhoanResponse(
        Long maTaiKhoan,
        String tenDangNhap,
        String email,
        Long maVaiTro,
        String tenVaiTro,
        TrangThaiTaiKhoan trangThai
) {

    public static TaiKhoanResponse fromEntity(TaiKhoan e) {
        return new TaiKhoanResponse(
                e.getMaTaiKhoan(),
                e.getTenDangNhap(),
                e.getEmail(),
                e.getVaiTro().getMaVaiTro(),
                e.getVaiTro().getTenVaiTro(),
                e.getTrangThai());
    }
}
