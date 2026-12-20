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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.ThacMacTuVan;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.ThacMacTuVanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ConsultationEmailTests {

    private static final String QUESTION_PREFIX = "JUnitTVMail";
    private static final String ADMIN_USERNAME = "junit_tvmail_admin";
    private static final String GUEST_EMAIL = "junit_tvmail_guest@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ThacMacTuVanRepository thacMacTuVanRepository;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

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
                .matKhau("not-used")
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
        adminToken = "Bearer " + jwtService.generateAccessToken(admin);
    }

    @AfterEach
    void deleteTestData() {
        jdbcTemplate.update("delete from thac_mac_tu_van where noi_dung_cau_hoi like ?", QUESTION_PREFIX + "%");
        jdbcTemplate.update("delete from tai_khoan where ten_dang_nhap = ?", ADMIN_USERNAME);
    }

    @Test
    void answeringEmailsTheQuestionAndAnswerToTheAsker() throws Exception {
        ThacMacTuVan cauHoi = thacMacTuVanRepository.save(ThacMacTuVan.builder()
                .email(GUEST_EMAIL)
                .noiDungCauHoi(QUESTION_PREFIX + " Trẻ sốt có tiêm được không?")
                .ngayTao(LocalDateTime.now())
                .build());

        answer(cauHoi.getMaCauHoi(), "Nên hoãn tiêm đến khi hết sốt.");
        answer(cauHoi.getMaCauHoi(), "Nên hoãn tiêm đến khi hết sốt ít nhất 48 giờ.");

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, timeout(5000).times(2)).send(captor.capture());
        List<MimeMessage> emails = captor.getAllValues();
        assertThat(emails).extracting(MimeMessage::getSubject).containsExactlyInAnyOrder(
                "Trung tâm đã trả lời câu hỏi của bạn",
                "Trung tâm đã cập nhật câu trả lời cho câu hỏi của bạn");
        for (MimeMessage email : emails) {
            assertThat(email.getRecipients(Message.RecipientType.TO)[0].toString()).isEqualTo(GUEST_EMAIL);
            assertThat((String) email.getContent())
                    .contains("Trẻ sốt có tiêm được không?")
                    .contains("quý khách");
        }
        assertThat(emails).anySatisfy(email ->
                assertThat((String) email.getContent()).contains("ít nhất 48 giờ"));
    }

    private void answer(Long maCauHoi, String traLoi) throws Exception {
        mockMvc.perform(patch("/api/v1/consultations/{id}/answer", maCauHoi)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"noiDungTraLoi\": \"" + traLoi + "\"}"))
                .andExpect(status().isOk());
    }
}
