package vaccinationmanagement.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.GioiTinh;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TaiKhoanChiTietResponse(
        Long maTaiKhoan,
        String tenDangNhap,
        String email,
        Long maVaiTro,
        String tenVaiTro,
        TrangThaiTaiKhoan trangThai,
        Long maNguoiDung,
        Long maNhanVien,
        String hoTen,
        LocalDate ngaySinh,
        GioiTinh gioiTinh,
        String diaChi,
        String soDienThoai,
        String nguoiGiamHo,
        String cmnd
) {

    public static TaiKhoanChiTietResponse of(TaiKhoan taiKhoan, NguoiDung nguoiDung, NhanVien nhanVien) {
        return new TaiKhoanChiTietResponse(
                taiKhoan.getMaTaiKhoan(),
                taiKhoan.getTenDangNhap(),
                taiKhoan.getEmail(),
                taiKhoan.getVaiTro().getMaVaiTro(),
                taiKhoan.getVaiTro().getTenVaiTro(),
                taiKhoan.getTrangThai(),
                nguoiDung != null ? nguoiDung.getMaNguoiDung() : null,
                nhanVien != null ? nhanVien.getMaNhanVien() : null,
                nguoiDung != null ? nguoiDung.getHoTen() : nhanVien != null ? nhanVien.getHoTen() : null,
                nguoiDung != null ? nguoiDung.getNgaySinh() : null,
                nguoiDung != null ? nguoiDung.getGioiTinh() : null,
                nguoiDung != null ? nguoiDung.getDiaChi() : nhanVien != null ? nhanVien.getDiaChi() : null,
                nguoiDung != null ? nguoiDung.getSoDienThoai() : null,
                nguoiDung != null ? nguoiDung.getNguoiGiamHo() : null,
                nhanVien != null ? nhanVien.getCmnd() : null);
    }
}
