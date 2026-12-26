package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.NguoiDung;

public record KhachHangThuTienResponse(
        Long maNguoiDung,
        String hoTen,
        String soDienThoai,
        String email
) {

    public static KhachHangThuTienResponse fromEntity(NguoiDung e) {
        return new KhachHangThuTienResponse(
                e.getMaNguoiDung(),
                e.getHoTen(),
                e.getSoDienThoai(),
                e.getTaiKhoan() != null ? e.getTaiKhoan().getEmail() : null);
    }
}
