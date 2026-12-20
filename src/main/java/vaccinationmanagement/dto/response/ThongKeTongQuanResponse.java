package vaccinationmanagement.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ThongKeTongQuanResponse(
        LocalDateTime thoiDiem,
        long soKhachHang,
        long soNhanVien,
        long soVacXin,
        long soVacXinHetHang,
        long soDangKyChoXacNhan,
        long soDangKyDaXacNhan,
        long soLichTiem7NgayToi,
        long soMuiTiemHomNay,
        long soMuiTiemThangNay,
        BigDecimal doanhThuHomNay,
        BigDecimal doanhThuThangNay,
        long soLoSapHetHang,
        long soLoSapHetHan,
        long soCauHoiChuaTraLoi,
        long soPhanHoiSauTiem7NgayQua,
        long soNhacLichThatBai
) {
}
