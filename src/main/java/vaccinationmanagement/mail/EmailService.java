package vaccinationmanagement.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;
import vaccinationmanagement.config.AppMailProperties;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.time.Year;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmailService {

    private static final Locale VIETNAMESE = Locale.forLanguageTag("vi-VN");

    private final JavaMailSender mailSender;
    private final ITemplateEngine templateEngine;
    private final AppMailProperties mailProperties;

    public void sendTemplate(String to, String subject, String template, String preheader,
                             Map<String, Object> variables) throws MessagingException, UnsupportedEncodingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());
        helper.setFrom(mailProperties.from(), mailProperties.fromName());
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(render(template, subject, preheader, variables), true);
        mailSender.send(message);
    }

    public String render(String template, String subject, String preheader, Map<String, Object> variables) {
        Context context = new Context(VIETNAMESE);
        context.setVariables(variables);
        context.setVariable("subject", subject);
        context.setVariable("preheader", preheader);
        context.setVariable("brandName", mailProperties.fromName());
        context.setVariable("hotline", mailProperties.hotline());
        context.setVariable("year", Year.now().getValue());
        return templateEngine.process(template, context);
    }
}
