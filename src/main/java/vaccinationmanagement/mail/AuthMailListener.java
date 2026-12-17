package vaccinationmanagement.mail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthMailListener {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm 'ngày' dd/MM/yyyy");

    private final EmailService emailService;

    @Async
    @TransactionalEventListener
    public void onPasswordResetRequested(PasswordResetRequestedEvent event) {
        try {
            emailService.sendTemplate(
                    event.email(),
                    "Đặt lại mật khẩu tài khoản tiêm chủng",
                    "mail/password-reset",
                    "Liên kết đặt lại mật khẩu có hiệu lực trong " + event.expiresInMinutes() + " phút.",
                    Map.of(
                            "hoTen", event.hoTen(),
                            "tenDangNhap", event.tenDangNhap(),
                            "resetLink", event.resetLink(),
                            "expiresInMinutes", event.expiresInMinutes()));
        } catch (Exception e) {
            log.error("Could not send password reset email to {}", event.email(), e);
        }
    }

    @Async
    @TransactionalEventListener
    public void onCustomerAccountCreated(CustomerAccountCreatedEvent event) {
        String hieuLuc = formatValidity(event.validity());
        try {
            emailService.sendTemplate(
                    event.email(),
                    "Tài khoản tiêm chủng của bạn đã được tạo",
                    "mail/account-created",
                    "Đặt mật khẩu để bắt đầu sử dụng tài khoản. Liên kết có hiệu lực trong " + hieuLuc + ".",
                    Map.of(
                            "hoTen", event.hoTen(),
                            "tenDangNhap", event.tenDangNhap(),
                            "setupLink", event.setupLink(),
                            "hieuLuc", hieuLuc));
        } catch (Exception e) {
            log.error("Could not send account created email to {}", event.email(), e);
        }
    }

    @Async
    @TransactionalEventListener
    public void onEmployeeAccountCreated(EmployeeAccountCreatedEvent event) {
        String hieuLuc = formatValidity(event.validity());
        try {
            emailService.sendTemplate(
                    event.email(),
                    "Tài khoản nhân viên của bạn đã được tạo",
                    "mail/employee-account-created",
                    "Hãy đổi mật khẩu tạm do quản trị viên cấp. Liên kết có hiệu lực trong " + hieuLuc + ".",
                    Map.of(
                            "hoTen", event.hoTen(),
                            "tenDangNhap", event.tenDangNhap(),
                            "vaiTro", event.vaiTro(),
                            "changePasswordLink", event.changePasswordLink(),
                            "hieuLuc", hieuLuc));
        } catch (Exception e) {
            log.error("Could not send employee account created email to {}", event.email(), e);
        }
    }

    @Async
    @TransactionalEventListener
    public void onPasswordChanged(PasswordChangedEvent event) {
        try {
            emailService.sendTemplate(
                    event.email(),
                    "Mật khẩu tài khoản tiêm chủng đã được thay đổi",
                    "mail/password-changed",
                    "Mật khẩu tài khoản " + event.tenDangNhap() + " vừa được thay đổi.",
                    Map.of(
                            "hoTen", event.hoTen(),
                            "tenDangNhap", event.tenDangNhap(),
                            "thoiGian", event.thoiGian().format(TIME_FORMAT),
                            "hinhThuc", event.quaEmail() ? "Đặt lại mật khẩu qua email" : "Đổi mật khẩu trong tài khoản"));
        } catch (Exception e) {
            log.error("Could not send password changed email to {}", event.email(), e);
        }
    }

    private static String formatValidity(Duration validity) {
        long minutes = validity.toMinutes();
        return minutes % 60 == 0 ? (minutes / 60) + " giờ" : minutes + " phút";
    }
}
