package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.DangKyTiem;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.GioiTinh;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record DangKyTheoLichResponse(
        Long maDangKy,
        Long maNguoiDung,
        String hoTen,
        LocalDate ngaySinh,
        GioiTinh gioiTinh,
        String soDienThoai,
        String email,
        String nguoiGiamHo,
        LocalDateTime ngayDangKy,
        Integer soLuong,
        TrangThaiDangKy trangThai
) {

    public static DangKyTheoLichResponse fromEntity(DangKyTiem e) {
        NguoiDung nd = e.getNguoiDung();
        TaiKhoan tk = nd.getTaiKhoan();
        return new DangKyTheoLichResponse(
                e.getMaDangKy(),
                nd.getMaNguoiDung(),
                nd.getHoTen(),
                nd.getNgaySinh(),
                nd.getGioiTinh(),
                nd.getSoDienThoai(),
                tk != null ? tk.getEmail() : null,
                nd.getNguoiGiamHo(),
                e.getNgayDangKy(),
                e.getSoLuong(),
                e.getTrangThai());
    }
}
