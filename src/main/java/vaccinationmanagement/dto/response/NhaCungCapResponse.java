package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.NhaCungCap;

public record NhaCungCapResponse(
        Long maNhaCungCap,
        String tenNhaCungCap,
        String soDienThoai,
        String email,
        String diaChi
) {

    public static NhaCungCapResponse fromEntity(NhaCungCap e) {
        return new NhaCungCapResponse(
                e.getMaNhaCungCap(), e.getTenNhaCungCap(), e.getSoDienThoai(), e.getEmail(), e.getDiaChi());
    }
}
