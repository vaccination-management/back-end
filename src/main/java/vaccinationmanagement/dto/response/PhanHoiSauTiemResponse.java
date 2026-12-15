package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.PhanHoiSauTiem;
import vaccinationmanagement.entity.VacXin;

import java.time.LocalDateTime;

public record PhanHoiSauTiemResponse(
        Long maPhanHoi,
        Long maNguoiDung,
        String tenNguoiDung,
        Long maVacXin,
        String tenVacXin,
        LocalDateTime thoiGianTiem,
        String diaDiemTiem,
        String nhanVienPhuTrach,
        String ketQuaTrieuChung,
        LocalDateTime ngayGui
) {

    public static PhanHoiSauTiemResponse fromEntity(PhanHoiSauTiem e) {
        VacXin vx = e.getVacXin();
        return new PhanHoiSauTiemResponse(
                e.getMaPhanHoi(),
                e.getNguoiDung().getMaNguoiDung(),
                e.getNguoiDung().getHoTen(),
                vx != null ? vx.getMaVacXin() : null,
                vx != null ? vx.getTenVacXin() : null,
                e.getThoiGianTiem(),
                e.getDiaDiemTiem(),
                e.getNhanVienPhuTrach(),
                e.getKetQuaTrieuChung(),
                e.getNgayGui());
    }
}
