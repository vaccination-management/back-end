package vaccinationmanagement.service.support;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vaccinationmanagement.service.ReminderService;

@Slf4j
@Component
@RequiredArgsConstructor
public class VaccinationReminderJob {

    private final ReminderService reminderService;

    @Scheduled(cron = "${app.reminder.send-cron}")
    public void sendDueReminders() {
        int daGui = 0;
        for (Long maNhacLich : reminderService.findDueReminderIds()) {
            try {
                if (reminderService.sendDueReminder(maNhacLich)) {
                    daGui++;
                }
            } catch (Exception e) {
                log.error("Could not process vaccination reminder {}", maNhacLich, e);
            }
        }
        if (daGui > 0) {
            log.info("Sent {} due vaccination reminders", daGui);
        }
    }

    @Scheduled(cron = "${app.reminder.auto-cron}")
    public void createAutomaticReminders() {
        int daTao = 0;
        for (Long maHoSo : reminderService.findMedicalRecordIdsNeedingAutomaticReminder()) {
            try {
                if (reminderService.createAutomaticReminder(maHoSo)) {
                    daTao++;
                }
            } catch (Exception e) {
                log.error("Could not create automatic reminder for medical record {}", maHoSo, e);
            }
        }
        if (daTao > 0) {
            log.info("Created {} automatic vaccination reminders", daTao);
        }
    }
}
