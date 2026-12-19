package vaccinationmanagement.mail;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.VacXin;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class VaccinationReminderMailer {

    private static final String SUBJECT = "Nhắc lịch tiêm chủng";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale VIETNAMESE = Locale.forLanguageTag("vi-VN");

    private final EmailService emailService;

    public void sendVaccinationReminder(String email, String hoTen, String ghiChu, List<LichSuTiemKeDon> muiDuKien,
                                        List<LichSuTiemKeDon> lichSuTiem)
            throws MessagingException, UnsupportedEncodingException {
        LocalDateTime now = LocalDateTime.now();
        BigDecimal tongChiPhi = muiDuKien.stream()
                .map(lichSu -> lichSu.getVacXin().getGiaBan())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> variables = new HashMap<>();
        variables.put("hoTen", hoTen);
        variables.put("ghiChu", ghiChu);
        variables.put("muiDuKien", muiDuKien.stream().map(lichSu -> plannedDoseRow(lichSu, now)).toList());
        variables.put("tongChiPhi", tongChiPhi.signum() > 0 ? formatPrice(tongChiPhi) : null);
        variables.put("lichSuTiem", lichSuTiem.stream().map(VaccinationReminderMailer::historyRow).toList());
        String preheader = muiDuKien.isEmpty()
                ? "Thông tin tiêm chủng của bạn tại trung tâm"
                : "Bạn có " + muiDuKien.size() + " mũi tiêm sắp tới";
        emailService.sendTemplate(email, SUBJECT, "mail/vaccination-reminder", preheader, variables);
    }

    private static Map<String, Object> plannedDoseRow(LichSuTiemKeDon lichSu, LocalDateTime now) {
        VacXin vacXin = lichSu.getVacXin();
        Map<String, Object> row = new HashMap<>();
        row.put("tenVacXin", vacXin.getTenVacXin());
        row.put("phongTriBenh", vacXin.getPhongTriBenh());
        row.put("ngayDuKien", lichSu.getThoiGianTiemTiepTheo().format(DATE_FORMAT));
        row.put("quaHan", lichSu.getThoiGianTiemTiepTheo().isBefore(now));
        row.put("gia", vacXin.getGiaBan() != null ? formatPrice(vacXin.getGiaBan()) : null);
        return row;
    }

    private static Map<String, Object> historyRow(LichSuTiemKeDon lichSu) {
        Map<String, Object> row = new HashMap<>();
        row.put("ngayTiem", lichSu.getThoiGianTiem() != null ? lichSu.getThoiGianTiem().format(DATE_FORMAT) : null);
        row.put("tenVacXin", lichSu.getVacXin().getTenVacXin());
        row.put("lieuLuong", lichSu.getLieuLuong());
        row.put("diaDiem", lichSu.getDiaDiem());
        return row;
    }

    private static String formatPrice(BigDecimal gia) {
        return NumberFormat.getNumberInstance(VIETNAMESE).format(gia) + " đ";
    }
}
