package vaccinationmanagement.dto.response;

import vaccinationmanagement.dto.request.KyThongKe;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;

import java.time.LocalDate;
import java.util.List;

public record ThongKeTiemChungResponse(
        LocalDate tuNgay,
        LocalDate denNgay,
        KyThongKe nhomTheo,
        long tongMuiTiem,
        long soNguoiDuocTiem,
        long soPhanHoiSauTiem,
        List<KyTiemChung> theoKy,
        List<MuiTiemVacXin> theoVacXin,
        List<DangKyTheoTrangThai> dangKyTheoTrangThai
) {

    public record KyTiemChung(String ky, LocalDate tuNgay, LocalDate denNgay, long soMuiTiem) {
    }

    public record MuiTiemVacXin(Long maVacXin, String tenVacXin, long soMuiTiem) {
    }

    public record DangKyTheoTrangThai(TrangThaiDangKy trangThai, long soLuong) {
    }
}
