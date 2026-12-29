package vaccinationmanagement.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;
import vaccinationmanagement.config.AppMailProperties;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Year;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class EmailService {

    private static final Locale VIETNAMESE = Locale.forLanguageTag("vi-VN");
    private static final String BREVO_API_URL = "https://api.brevo.com/v3";

    private final JavaMailSender mailSender;
    private final ITemplateEngine templateEngine;
    private final AppMailProperties mailProperties;
    private final RestClient brevoClient;

    public EmailService(JavaMailSender mailSender, ITemplateEngine templateEngine, AppMailProperties mailProperties) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.mailProperties = mailProperties;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(20));
        this.brevoClient = RestClient.builder().baseUrl(BREVO_API_URL).requestFactory(requestFactory).build();
    }

    public void sendTemplate(String to, String subject, String template, String preheader,
                             Map<String, Object> variables) throws MessagingException, UnsupportedEncodingException {
        String html = render(template, subject, preheader, variables);
        if (mailProperties.usesBrevoApi()) {
            sendWithBrevo(to, subject, html);
            return;
        }
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());
        helper.setFrom(mailProperties.from(), mailProperties.fromName());
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(html, true);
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

    private void sendWithBrevo(String to, String subject, String html) {
        Map<String, Object> body = Map.of(
                "sender", Map.of("name", mailProperties.fromName(), "email", mailProperties.from()),
                "to", List.of(Map.of("email", to)),
                "subject", subject,
                "htmlContent", html);
        brevoClient.post()
                .uri("/smtp/email")
                .header("api-key", mailProperties.brevoApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }
}
