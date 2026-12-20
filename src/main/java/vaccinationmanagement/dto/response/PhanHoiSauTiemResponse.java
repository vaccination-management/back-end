package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.KhoVacXin;
import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.PhanHoiSauTiem;
import vaccinationmanagement.entity.VacXin;

import java.time.LocalDateTime;

public record PhanHoiSauTiemResponse(
        Long maPhanHoi,
        Long maNguoiDung,
        String tenNguoiDung,
        String soDienThoai,
        Long maChiTiet,
        Long maVacXin,
        String tenVacXin,
        Long maLoKho,
        String soLo,
        LocalDateTime thoiGianTiem,
        String diaDiemTiem,
        String nhanVienPhuTrach,
        String ketQuaTrieuChung,
        LocalDateTime ngayGui
) {

    public static PhanHoiSauTiemResponse fromEntity(PhanHoiSauTiem e) {
        NguoiDung nd = e.getNguoiDung();
        VacXin vx = e.getVacXin();
        LichSuTiemKeDon lichSu = e.getLichSuTiem();
        KhoVacXin lo = lichSu != null ? lichSu.getLoKho() : null;
        return new PhanHoiSauTiemResponse(
                e.getMaPhanHoi(),
                nd.getMaNguoiDung(),
                nd.getHoTen(),
                nd.getSoDienThoai(),
                lichSu != null ? lichSu.getMaChiTiet() : null,
                vx != null ? vx.getMaVacXin() : null,
                vx != null ? vx.getTenVacXin() : null,
                lo != null ? lo.getMaLoKho() : null,
                lo != null ? lo.getSoLo() : null,
                e.getThoiGianTiem(),
                e.getDiaDiemTiem(),
                e.getNhanVienPhuTrach(),
                e.getKetQuaTrieuChung(),
                e.getNgayGui());
    }
}
