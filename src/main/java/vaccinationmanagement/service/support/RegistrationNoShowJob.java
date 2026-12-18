package vaccinationmanagement.service.support;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vaccinationmanagement.service.RegistrationService;

@Slf4j
@Component
@RequiredArgsConstructor
public class RegistrationNoShowJob {

    private final RegistrationService registrationService;

    @Scheduled(cron = "${app.registration.no-show-cron}")
    public void markOverdueRegistrationsNoShow() {
        try {
            int soDangKy = registrationService.markOverdueRegistrationsNoShow();
            if (soDangKy > 0) {
                log.info("Marked {} overdue registrations as no-show", soDangKy);
            }
        } catch (Exception e) {
            log.error("Could not mark overdue registrations as no-show", e);
        }
    }
}
