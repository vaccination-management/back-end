package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;

public record NhanVienResponse(
        Long maNhanVien,
        Long maTaiKhoan,
        String tenDangNhap,
        String email,
        Long maVaiTro,
        String tenVaiTro,
        TrangThaiTaiKhoan trangThai,
        String hoTen,
        String cmnd,
        String diaChi,
        String moTa
) {

    public static NhanVienResponse fromEntity(NhanVien e) {
        TaiKhoan tk = e.getTaiKhoan();
        return new NhanVienResponse(
                e.getMaNhanVien(),
                tk != null ? tk.getMaTaiKhoan() : null,
                tk != null ? tk.getTenDangNhap() : null,
                tk != null ? tk.getEmail() : null,
                tk != null ? tk.getVaiTro().getMaVaiTro() : null,
                tk != null ? tk.getVaiTro().getTenVaiTro() : null,
                tk != null ? tk.getTrangThai() : null,
                e.getHoTen(),
                e.getCmnd(),
                e.getDiaChi(),
                e.getMoTa());
    }
}
