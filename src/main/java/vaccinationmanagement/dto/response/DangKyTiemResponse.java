package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.DangKyTiem;
import vaccinationmanagement.entity.LichTiemChung;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DangKyTiemResponse(
        Long maDangKy,
        TrangThaiDangKy trangThai,
        LocalDateTime ngayDangKy,
        Integer soLuong,
        Long maNguoiDung,
        String tenNguoiDung,
        String soDienThoai,
        Long maVacXin,
        String tenVacXin,
        BigDecimal giaBan,
        BigDecimal thanhTien,
        Long maLichTiem,
        LocalDateTime thoiGianTiem,
        String diaDiem
) {

    public static DangKyTiemResponse fromEntity(DangKyTiem e) {
        NguoiDung nd = e.getNguoiDung();
        VacXin v = e.getVacXin();
        LichTiemChung lich = e.getLichTiem();
        BigDecimal thanhTien = v.getGiaBan() != null && e.getSoLuong() != null
                ? v.getGiaBan().multiply(BigDecimal.valueOf(e.getSoLuong()))
                : null;
        return new DangKyTiemResponse(
                e.getMaDangKy(),
                e.getTrangThai(),
                e.getNgayDangKy(),
                e.getSoLuong(),
                nd.getMaNguoiDung(),
                nd.getHoTen(),
                nd.getSoDienThoai(),
                v.getMaVacXin(),
                v.getTenVacXin(),
                v.getGiaBan(),
                thanhTien,
                lich != null ? lich.getMaLichTiem() : null,
                lich != null ? lich.getThoiGianTiem() : null,
                lich != null ? lich.getDiaDiem() : null);
    }
}
