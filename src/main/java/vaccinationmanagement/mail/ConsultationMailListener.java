package vaccinationmanagement.mail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConsultationMailListener {

    private final EmailService emailService;

    @Async
    @TransactionalEventListener
    public void onConsultationAnswered(ConsultationAnsweredEvent event) {
        String tieuDe = event.capNhat()
                ? "Trung tâm đã cập nhật câu trả lời cho câu hỏi của bạn"
                : "Trung tâm đã trả lời câu hỏi của bạn";
        Map<String, Object> variables = new HashMap<>();
        variables.put("hoTen", event.hoTen());
        variables.put("maCauHoi", event.maCauHoi());
        variables.put("tieuDe", tieuDe);
        variables.put("noiDungCauHoi", event.noiDungCauHoi());
        variables.put("noiDungTraLoi", event.noiDungTraLoi());
        try {
            emailService.sendTemplate(event.email(), tieuDe, "mail/consultation-answered",
                    "Câu trả lời từ trung tâm tiêm chủng cho câu hỏi #" + event.maCauHoi(), variables);
        } catch (Exception e) {
            log.error("Could not send consultation answer {} to {}", event.maCauHoi(), event.email(), e);
        }
    }
}
