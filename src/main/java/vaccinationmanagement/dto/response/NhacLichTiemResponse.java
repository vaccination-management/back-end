package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.NhacLichTiem;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.enumeration.TrangThaiGui;

import java.time.LocalDateTime;

public record NhacLichTiemResponse(
        Long maNhacLich,
        Long maNguoiDung,
        String tenNguoiDung,
        Long maNhanVien,
        String tenNhanVien,
        String email,
        LocalDateTime thoiGianGui,
        TrangThaiGui trangThaiGui,
        boolean tuDong,
        String ghiChu,
        LocalDateTime thoiGianDaGui,
        String loiGui
) {

    public static NhacLichTiemResponse fromEntity(NhacLichTiem e) {
        NhanVien nv = e.getNhanVien();
        return new NhacLichTiemResponse(
                e.getMaNhacLich(),
                e.getNguoiDung().getMaNguoiDung(),
                e.getNguoiDung().getHoTen(),
                nv != null ? nv.getMaNhanVien() : null,
                nv != null ? nv.getHoTen() : null,
                e.getEmail(),
                e.getThoiGianGui(),
                e.getTrangThaiGui(),
                e.isTuDong(),
                e.getGhiChu(),
                e.getThoiGianDaGui(),
                e.getLoiGui());
    }
}
