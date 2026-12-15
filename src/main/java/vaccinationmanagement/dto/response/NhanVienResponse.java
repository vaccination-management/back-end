package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;

public record NhanVienResponse(
        Long maNhanVien,
        Long maTaiKhoan,
        String tenDangNhap,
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
                e.getHoTen(),
                e.getCmnd(),
                e.getDiaChi(),
                e.getMoTa());
    }
}
