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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerAccountCreationTests {

    private static final String SUPPORT_USERNAME = "junit_acs_support";
    private static final String CUSTOMER_USERNAME = "junit_acs_customer";
    private static final String CUSTOMER_EMAIL = "junit_acs_customer@example.com";
    private static final String CUSTOMER_PHONE = "0999000777";
    private static final String NEW_PASSWORD = "matKhauMoi123";
    private static final Pattern RESET_TOKEN = Pattern.compile("token=([A-Za-z0-9_-]+)");
    private static final String TEST_ACCOUNTS = "select ma_tai_khoan from tai_khoan where ten_dang_nhap in (?, ?)";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private JavaMailSender mailSender;

    private NguoiDung walkInCustomer;
    private String supportToken;

    @BeforeEach
    void setUp() {
        deleteTestData();
        when(mailSender.createMimeMessage()).thenAnswer(invocation -> new MimeMessage((Session) null));

        TaiKhoan support = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(RoleNames.NV_HO_TRO).orElseThrow())
                .tenDangNhap(SUPPORT_USERNAME)
                .email(SUPPORT_USERNAME + "@example.com")
                .matKhau(passwordEncoder.encode("secret123"))
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
        supportToken = "Bearer " + jwtService.generateAccessToken(support);

        walkInCustomer = nguoiDungRepository.save(NguoiDung.builder()
                .hoTen("Hồ Khách Tại Quầy")
                .soDienThoai(CUSTOMER_PHONE)
                .build());
    }

    @AfterEach
    void deleteTestData() {
        jdbcTemplate.update("delete from password_reset_token where ma_tai_khoan in (" + TEST_ACCOUNTS + ")",
                SUPPORT_USERNAME, CUSTOMER_USERNAME);
        jdbcTemplate.update("delete from refresh_token where ma_tai_khoan in (" + TEST_ACCOUNTS + ")",
                SUPPORT_USERNAME, CUSTOMER_USERNAME);
        jdbcTemplate.update("delete from nguoi_dung where so_dien_thoai = ?", CUSTOMER_PHONE);
        jdbcTemplate.update("delete from tai_khoan where ten_dang_nhap in (?, ?)", SUPPORT_USERNAME, CUSTOMER_USERNAME);
    }

    @Test
    void supportStaffCreatesAccountAndCustomerSetsPasswordFromEmail() throws Exception {
        mockMvc.perform(post("/api/v1/users/{id}/account", walkInCustomer.getMaNguoiDung())
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenDangNhap": "%s", "email": "%s"}
                                """.formatted(CUSTOMER_USERNAME, CUSTOMER_EMAIL.toUpperCase())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maNguoiDung").value(walkInCustomer.getMaNguoiDung()))
                .andExpect(jsonPath("$.maTaiKhoan").isNumber())
                .andExpect(jsonPath("$.tenDangNhap").value(CUSTOMER_USERNAME))
                .andExpect(jsonPath("$.email").value(CUSTOMER_EMAIL));

        MimeMessage email = captureSentEmail();
        String html = (String) email.getContent();
        assertThat(email.getSubject()).isEqualTo("Tài khoản tiêm chủng của bạn đã được tạo");
        assertThat(email.getRecipients(Message.RecipientType.TO)[0].toString()).isEqualTo(CUSTOMER_EMAIL);
        assertThat(html).contains("Hồ Khách Tại Quầy", CUSTOMER_USERNAME, "24 giờ", "/reset-password?token=");

        Matcher matcher = RESET_TOKEN.matcher(html);
        assertThat(matcher.find()).isTrue();

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token": "%s", "matKhauMoi": "%s", "xacNhanMatKhauMoi": "%s"}
                                """.formatted(matcher.group(1), NEW_PASSWORD, NEW_PASSWORD)))
                .andExpect(status().isOk());

        String loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenDangNhap": "%s", "matKhau": "%s"}
                                """.formatted(CUSTOMER_USERNAME, NEW_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taiKhoan.tenVaiTro").value(RoleNames.NGUOI_DUNG))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + JsonPath.read(loginResponse, "$.accessToken")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maNguoiDung").value(walkInCustomer.getMaNguoiDung()))
                .andExpect(jsonPath("$.hoTen").value("Hồ Khách Tại Quầy"));
    }

    private MimeMessage captureSentEmail() {
        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, timeout(5000)).send(captor.capture());
        return captor.getValue();
    }
}
