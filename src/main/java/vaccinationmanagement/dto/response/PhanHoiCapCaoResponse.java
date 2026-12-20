package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.PhanHoiCapCao;
import vaccinationmanagement.entity.TaiKhoan;

import java.time.LocalDateTime;

public record PhanHoiCapCaoResponse(
        Long maPhanHoiCapCao,
        Long maNguoiDung,
        String tenNguoiDung,
        String soDienThoai,
        String email,
        Long maLoaiPhanHoi,
        String tenLoaiPhanHoi,
        String noiDung,
        LocalDateTime ngayGui
) {

    public static PhanHoiCapCaoResponse fromEntity(PhanHoiCapCao e) {
        NguoiDung nd = e.getNguoiDung();
        TaiKhoan tk = nd.getTaiKhoan();
        return new PhanHoiCapCaoResponse(
                e.getMaPhanHoiCapCao(),
                nd.getMaNguoiDung(),
                nd.getHoTen(),
                nd.getSoDienThoai(),
                tk != null ? tk.getEmail() : null,
                e.getLoaiPhanHoi().getMaLoaiPhanHoi(),
                e.getLoaiPhanHoi().getTenPhanHoi(),
                e.getNoiDung(),
                e.getNgayGui());
    }
}
