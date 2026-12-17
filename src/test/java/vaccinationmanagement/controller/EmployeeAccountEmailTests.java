package vaccinationmanagement.controller;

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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeAccountEmailTests {

    private static final String ADMIN_USERNAME = "junit_eae_admin";
    private static final String STAFF_USERNAME = "junit_eae_staff";
    private static final String STAFF_EMAIL = "junit_eae_staff@example.com";
    private static final String NO_EMAIL_USERNAME = "junit_eae_noemail";
    private static final String TEMP_PASSWORD = "matKhauTam123";
    private static final String NEW_PASSWORD = "matKhauRieng456";
    private static final Pattern RESET_TOKEN = Pattern.compile("token=([A-Za-z0-9_-]+)");
    private static final String TEST_ACCOUNTS = "select ma_tai_khoan from tai_khoan where ten_dang_nhap in (?, ?, ?)";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private JavaMailSender mailSender;

    private String adminToken;

    @BeforeEach
    void setUp() {
        deleteTestData();
        when(mailSender.createMimeMessage()).thenAnswer(invocation -> new MimeMessage((Session) null));
        TaiKhoan admin = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(RoleNames.ADMIN).orElseThrow())
                .tenDangNhap(ADMIN_USERNAME)
                .matKhau(passwordEncoder.encode("secret123"))
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
        adminToken = "Bearer " + jwtService.generateAccessToken(admin);
    }

    @AfterEach
    void deleteTestData() {
        Object[] usernames = {ADMIN_USERNAME, STAFF_USERNAME, NO_EMAIL_USERNAME};
        jdbcTemplate.update("delete from password_reset_token where ma_tai_khoan in (" + TEST_ACCOUNTS + ")", usernames);
        jdbcTemplate.update("delete from refresh_token where ma_tai_khoan in (" + TEST_ACCOUNTS + ")", usernames);
        jdbcTemplate.update("delete from nhan_vien where ma_tai_khoan in (" + TEST_ACCOUNTS + ")", usernames);
        jdbcTemplate.update("delete from tai_khoan where ten_dang_nhap in (?, ?, ?)", usernames);
    }

    @Test
    void newEmployeeCanLogInWithTemporaryPasswordAndChangeItFromEmail() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson(STAFF_USERNAME, STAFF_EMAIL, "079099990011")))
                .andExpect(status().isCreated());

        login(STAFF_USERNAME, TEMP_PASSWORD, 200);

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, timeout(5000)).send(captor.capture());
        MimeMessage email = captor.getValue();
        String html = (String) email.getContent();
        assertThat(email.getSubject()).isEqualTo("Tài khoản nhân viên của bạn đã được tạo");
        assertThat(email.getRecipients(Message.RecipientType.TO)[0].toString()).isEqualTo(STAFF_EMAIL);
        assertThat(html).contains("Lâm Thị Y Tá", STAFF_USERNAME, "Nhân viên y tế", "24 giờ", "/reset-password?token=");
        assertThat(html).doesNotContain(TEMP_PASSWORD);

        Matcher matcher = RESET_TOKEN.matcher(html);
        assertThat(matcher.find()).isTrue();
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token": "%s", "matKhauMoi": "%s", "xacNhanMatKhauMoi": "%s"}
                                """.formatted(matcher.group(1), NEW_PASSWORD, NEW_PASSWORD)))
                .andExpect(status().isOk());

        login(STAFF_USERNAME, TEMP_PASSWORD, 401);
        login(STAFF_USERNAME, NEW_PASSWORD, 200);
    }

    @Test
    void employeeWithoutEmailGetsNoEmail() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson(NO_EMAIL_USERNAME, null, "079099990012")))
                .andExpect(status().isCreated());

        verify(mailSender, after(1500).never()).send(any(MimeMessage.class));
        login(NO_EMAIL_USERNAME, TEMP_PASSWORD, 200);
    }

    private void login(String username, String password, int expectedStatus) throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenDangNhap": "%s", "matKhau": "%s"}
                                """.formatted(username, password)))
                .andExpect(status().is(expectedStatus));
    }

    private Long roleId(String roleName) {
        return vaiTroRepository.findByTenVaiTro(roleName).orElseThrow().getMaVaiTro();
    }

    private String createJson(String username, String email, String cmnd) {
        return """
                {
                  "tenDangNhap": "%s",
                  "matKhau": "%s",
                  "email": %s,
                  "maVaiTro": %d,
                  "hoTen": "Lâm Thị Y Tá",
                  "cmnd": "%s",
                  "diaChi": "Q.5, TP.HCM"
                }
                """.formatted(username, TEMP_PASSWORD, email == null ? "null" : "\"" + email + "\"",
                roleId(RoleNames.NV_Y_TE), cmnd);
    }
}
