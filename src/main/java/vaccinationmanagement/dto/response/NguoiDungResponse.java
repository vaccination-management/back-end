package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.GioiTinh;

import java.time.LocalDate;

public record NguoiDungResponse(
        Long maNguoiDung,
        Long maTaiKhoan,
        String tenDangNhap,
        String email,
        String hoTen,
        LocalDate ngaySinh,
        GioiTinh gioiTinh,
        String diaChi,
        String soDienThoai,
        String nguoiGiamHo
) {

    public static NguoiDungResponse fromEntity(NguoiDung e) {
        TaiKhoan tk = e.getTaiKhoan();
        return new NguoiDungResponse(
                e.getMaNguoiDung(),
                tk != null ? tk.getMaTaiKhoan() : null,
                tk != null ? tk.getTenDangNhap() : null,
                tk != null ? tk.getEmail() : null,
                e.getHoTen(),
                e.getNgaySinh(),
                e.getGioiTinh(),
                e.getDiaChi(),
                e.getSoDienThoai(),
                e.getNguoiGiamHo());
    }
}
