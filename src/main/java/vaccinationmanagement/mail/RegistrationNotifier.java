package vaccinationmanagement.mail;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import vaccinationmanagement.entity.DangKyTiem;
import vaccinationmanagement.entity.LichTiemChung;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class RegistrationNotifier {

    private static final Map<TrangThaiDangKy, String> STATUS_LABELS = Map.of(
            TrangThaiDangKy.CHO_XAC_NHAN, "Chờ xác nhận",
            TrangThaiDangKy.DA_XAC_NHAN, "Đã xác nhận",
            TrangThaiDangKy.DA_TIEM, "Đã tiêm",
            TrangThaiDangKy.DA_HUY, "Đã hủy",
            TrangThaiDangKy.VANG_MAT, "Vắng mặt");

    private final ApplicationEventPublisher eventPublisher;

    public void notifyRegistrationCustomer(DangKyTiem dangKy, String tieuDe, String loiNhan) {
        NguoiDung nguoiDung = dangKy.getNguoiDung();
        TaiKhoan taiKhoan = nguoiDung.getTaiKhoan();
        if (taiKhoan == null || taiKhoan.getEmail() == null) {
            return;
        }
        LichTiemChung lich = dangKy.getLichTiem();
        eventPublisher.publishEvent(new RegistrationStatusEvent(
                taiKhoan.getEmail(),
                nguoiDung.getHoTen(),
                dangKy.getMaDangKy(),
                tieuDe,
                loiNhan,
                STATUS_LABELS.get(dangKy.getTrangThai()),
                dangKy.getVacXin().getTenVacXin(),
                dangKy.getSoLuong(),
                lich != null ? lich.getThoiGianTiem() : null,
                lich != null ? lich.getDiaDiem() : null));
    }
}
