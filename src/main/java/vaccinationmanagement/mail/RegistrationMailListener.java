package vaccinationmanagement.mail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class RegistrationMailListener {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm 'ngày' dd/MM/yyyy");

    private final EmailService emailService;

    @Async
    @TransactionalEventListener
    public void onRegistrationStatusChanged(RegistrationStatusEvent event) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("hoTen", event.hoTen());
        variables.put("maDangKy", event.maDangKy());
        variables.put("tieuDe", event.tieuDe());
        variables.put("loiNhan", event.loiNhan());
        variables.put("trangThai", event.trangThai());
        variables.put("tenVacXin", event.tenVacXin());
        variables.put("soLuong", event.soLuong());
        variables.put("thoiGianTiem", event.thoiGianTiem() != null ? event.thoiGianTiem().format(TIME_FORMAT) : null);
        variables.put("diaDiem", event.diaDiem());
        try {
            emailService.sendTemplate(event.email(), event.tieuDe(), "mail/registration-status", event.loiNhan(),
                    variables);
        } catch (Exception e) {
            log.error("Could not send registration email for registration {} to {}", event.maDangKy(), event.email(), e);
        }
    }
}
