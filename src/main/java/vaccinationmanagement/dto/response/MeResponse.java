package vaccinationmanagement.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import vaccinationmanagement.entity.enumeration.GioiTinh;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MeResponse(
        Long maTaiKhoan,
        String tenDangNhap,
        String email,
        String tenVaiTro,
        TrangThaiTaiKhoan trangThai,
        Long maNguoiDung,
        Long maNhanVien,
        String hoTen,
        LocalDate ngaySinh,
        GioiTinh gioiTinh,
        String diaChi,
        String soDienThoai,
        String cmnd
) {
}
