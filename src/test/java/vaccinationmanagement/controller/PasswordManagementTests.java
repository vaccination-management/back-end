package vaccinationmanagement.controller;

import com.jayway.jsonpath.JsonPath;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PasswordManagementTests {

    private static final String USERNAME = "junit_password";
    private static final String EMAIL = "junit_password@example.com";
    private static final String PASSWORD = "secret123";
    private static final String NEW_PASSWORD = "newSecret456";
    private static final Pattern RESET_TOKEN = Pattern.compile("token=([A-Za-z0-9_-]+)");
    private static final String TEST_ACCOUNT = "select ma_tai_khoan from tai_khoan where ten_dang_nhap = ?";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private JavaMailSender mailSender;

    @BeforeEach
    void setUp() throws Exception {
        deleteTestAccount();
        when(mailSender.createMimeMessage()).thenAnswer(invocation -> new MimeMessage((Session) null));
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenDangNhap": "%s",
                                  "email": "%s",
                                  "matKhau": "%s",
                                  "hoTen": "Trần Thị Kiểm Thử",
                                  "soDienThoai": "0999000222"
                                }
                                """.formatted(USERNAME, EMAIL, PASSWORD)))
                .andExpect(status().isCreated());
    }

    @AfterEach
    void deleteTestAccount() {
        jdbcTemplate.update("delete from password_reset_token where ma_tai_khoan in (" + TEST_ACCOUNT + ")", USERNAME);
        jdbcTemplate.update("delete from refresh_token where ma_tai_khoan in (" + TEST_ACCOUNT + ")", USERNAME);
        jdbcTemplate.update("delete from nguoi_dung where ma_tai_khoan in (" + TEST_ACCOUNT + ")", USERNAME);
        jdbcTemplate.update("delete from tai_khoan where ten_dang_nhap = ?", USERNAME);
    }

    @Test
    void meReturnsAccountAndProfile() throws Exception {
        String accessToken = read(login(PASSWORD), "$.accessToken");

        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenDangNhap").value(USERNAME))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.tenVaiTro").value("NGUOI_DUNG"))
                .andExpect(jsonPath("$.hoTen").value("Trần Thị Kiểm Thử"))
                .andExpect(jsonPath("$.soDienThoai").value("0999000222"))
                .andExpect(jsonPath("$.maNguoiDung").isNumber())
                .andExpect(jsonPath("$.matKhau").doesNotExist());
    }

    @Test
    void changePasswordWithWrongCurrentPasswordReturnsBadRequest() throws Exception {
        String accessToken = read(login(PASSWORD), "$.accessToken");

        mockMvc.perform(put("/api/v1/auth/change-password")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changePasswordJson("wrong-password", NEW_PASSWORD, NEW_PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Mật khẩu hiện tại không đúng"));
    }

    @Test
    void changePasswordWithMismatchedConfirmationReturnsBadRequest() throws Exception {
        String accessToken = read(login(PASSWORD), "$.accessToken");

        mockMvc.perform(put("/api/v1/auth/change-password")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changePasswordJson(PASSWORD, NEW_PASSWORD, "something-else")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Mật khẩu xác nhận không khớp"));
    }

    @Test
    void changePasswordRequiresAuthentication() throws Exception {
        mockMvc.perform(put("/api/v1/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changePasswordJson(PASSWORD, NEW_PASSWORD, NEW_PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changePasswordUpdatesPasswordRevokesSessionsAndSendsNotification() throws Exception {
        MvcResult session = login(PASSWORD);

        mockMvc.perform(put("/api/v1/auth/change-password")
                        .header("Authorization", "Bearer " + read(session, "$.accessToken"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changePasswordJson(PASSWORD, NEW_PASSWORD, NEW_PASSWORD)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"%s\"}".formatted(read(session, "$.refreshToken"))))
                .andExpect(status().isUnauthorized());
        loginExpecting(PASSWORD, 401);
        login(NEW_PASSWORD);

        MimeMessage email = captureSentEmails(1).getFirst();
        assertThat(email.getSubject()).isEqualTo("Mật khẩu tài khoản tiêm chủng đã được thay đổi");
        assertThat(email.getRecipients(Message.RecipientType.TO)[0].toString()).isEqualTo(EMAIL);
        assertThat(html(email)).contains("Trần Thị Kiểm Thử", "Đổi mật khẩu trong tài khoản");
    }

    @Test
    void forgotPasswordWithUnknownEmailReturnsSameMessageAndSendsNothing() throws Exception {
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"nobody@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").isNotEmpty());

        verify(mailSender, after(1500).never()).send(any(MimeMessage.class));
    }

    @Test
    void forgotAndResetPasswordFlow() throws Exception {
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"%s\"}".formatted(EMAIL.toUpperCase())))
                .andExpect(status().isOk());

        MimeMessage resetEmail = captureSentEmails(1).getFirst();
        String resetHtml = html(resetEmail);
        assertThat(resetEmail.getSubject()).isEqualTo("Đặt lại mật khẩu tài khoản tiêm chủng");
        assertThat(resetHtml).contains("Trần Thị Kiểm Thử", USERNAME, "15 phút", "http://localhost:3000/reset-password?token=");

        Matcher matcher = RESET_TOKEN.matcher(resetHtml);
        assertThat(matcher.find()).isTrue();
        String resetToken = matcher.group(1);

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resetPasswordJson(resetToken, NEW_PASSWORD, NEW_PASSWORD)))
                .andExpect(status().isOk());

        loginExpecting(PASSWORD, 401);
        login(NEW_PASSWORD);

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resetPasswordJson(resetToken, "another789", "another789")))
                .andExpect(status().isBadRequest());

        MimeMessage changedEmail = captureSentEmails(2).getLast();
        assertThat(html(changedEmail)).contains("Đặt lại mật khẩu qua email");
    }

    @Test
    void resetPasswordWithInvalidTokenReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resetPasswordJson("invalid-token", NEW_PASSWORD, NEW_PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn"));
    }

    private MvcResult login(String password) throws Exception {
        return loginExpecting(password, 200);
    }

    private MvcResult loginExpecting(String password, int expectedStatus) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenDangNhap\": \"%s\", \"matKhau\": \"%s\"}".formatted(USERNAME, password)))
                .andExpect(status().is(expectedStatus))
                .andReturn();
    }

    private List<MimeMessage> captureSentEmails(int count) {
        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, timeout(5000).times(count)).send(captor.capture());
        return captor.getAllValues();
    }

    private static String html(MimeMessage message) throws Exception {
        return (String) message.getContent();
    }

    private static String read(MvcResult result, String path) throws Exception {
        return JsonPath.read(result.getResponse().getContentAsString(StandardCharsets.UTF_8), path);
    }

    private static String changePasswordJson(String current, String newPassword, String confirmation) {
        return """
                {"matKhauHienTai": "%s", "matKhauMoi": "%s", "xacNhanMatKhauMoi": "%s"}
                """.formatted(current, newPassword, confirmation);
    }

    private static String resetPasswordJson(String token, String newPassword, String confirmation) {
        return """
                {"token": "%s", "matKhauMoi": "%s", "xacNhanMatKhauMoi": "%s"}
                """.formatted(token, newPassword, confirmation);
    }
}
