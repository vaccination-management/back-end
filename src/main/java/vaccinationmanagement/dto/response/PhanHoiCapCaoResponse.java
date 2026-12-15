package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.PhanHoiCapCao;

import java.time.LocalDateTime;

public record PhanHoiCapCaoResponse(
        Long maPhanHoiCapCao,
        Long maNguoiDung,
        String tenNguoiDung,
        Long maLoaiPhanHoi,
        String tenLoaiPhanHoi,
        String noiDung,
        LocalDateTime ngayGui
) {

    public static PhanHoiCapCaoResponse fromEntity(PhanHoiCapCao e) {
        return new PhanHoiCapCaoResponse(
                e.getMaPhanHoiCapCao(),
                e.getNguoiDung().getMaNguoiDung(),
                e.getNguoiDung().getHoTen(),
                e.getLoaiPhanHoi().getMaLoaiPhanHoi(),
                e.getLoaiPhanHoi().getTenPhanHoi(),
                e.getNoiDung(),
                e.getNgayGui());
    }
}
