package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.DangKyTiem;
import vaccinationmanagement.entity.LichTiemChung;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;

import java.time.LocalDateTime;

public record DangKyTiemResponse(
        Long maDangKy,
        Long maNguoiDung,
        String tenNguoiDung,
        Long maLichTiem,
        LocalDateTime thoiGianTiem,
        String diaDiem,
        Long maVacXin,
        String tenVacXin,
        LocalDateTime ngayDangKy,
        Integer soLuong,
        TrangThaiDangKy trangThai
) {

    public static DangKyTiemResponse fromEntity(DangKyTiem e) {
        LichTiemChung lich = e.getLichTiem();
        return new DangKyTiemResponse(
                e.getMaDangKy(),
                e.getNguoiDung().getMaNguoiDung(),
                e.getNguoiDung().getHoTen(),
                lich != null ? lich.getMaLichTiem() : null,
                lich != null ? lich.getThoiGianTiem() : null,
                lich != null ? lich.getDiaDiem() : null,
                e.getVacXin().getMaVacXin(),
                e.getVacXin().getTenVacXin(),
                e.getNgayDangKy(),
                e.getSoLuong(),
                e.getTrangThai());
    }
}
