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
import vaccinationmanagement.entity.LichTiemChung;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.LichTiemChungRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RegistrationEmailTests {

    private static final String CUSTOMER_USERNAME = "junit_dkmail_khach";
    private static final String SUPPORT_USERNAME = "junit_dkmail_hotro";
    private static final String ADMIN_USERNAME = "junit_dkmail_admin";
    private static final String CUSTOMER_EMAIL = "junit_dkmail_khach@example.com";
    private static final String VACCINE_NAME = "JUnitDKMail Vaccine";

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
    private VacXinRepository vacXinRepository;

    @Autowired
    private LichTiemChungRepository lichTiemChungRepository;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private JavaMailSender mailSender;

    private LichTiemChung schedule;
    private String customerToken;
    private String supportToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        deleteTestData();
        when(mailSender.createMimeMessage()).thenAnswer(invocation -> new MimeMessage((Session) null));

        TaiKhoan customerAccount = account(CUSTOMER_USERNAME, RoleNames.NGUOI_DUNG, CUSTOMER_EMAIL);
        nguoiDungRepository.save(NguoiDung.builder().taiKhoan(customerAccount).hoTen("Khách Nhận Email").build());
        VacXin vaccine = vacXinRepository.save(VacXin.builder()
                .tenVacXin(VACCINE_NAME).giaBan(new BigDecimal("300000")).build());
        schedule = lichTiemChungRepository.save(LichTiemChung.builder()
                .vacXin(vaccine)
                .thoiGianTiem(LocalDateTime.of(2030, 1, 15, 8, 0))
                .diaDiem("JUnitDKMail Trạm A")
                .soLuongDuKien(10)
                .build());
        customerToken = "Bearer " + jwtService.generateAccessToken(customerAccount);
        supportToken = "Bearer " + jwtService.generateAccessToken(account(SUPPORT_USERNAME, RoleNames.NV_HO_TRO, null));
        adminToken = "Bearer " + jwtService.generateAccessToken(account(ADMIN_USERNAME, RoleNames.ADMIN, null));
    }

    @AfterEach
    void deleteTestData() {
        jdbcTemplate.update("""
                delete from dang_ky_tiem where ma_vac_xin in (select ma_vac_xin from vac_xin where ten_vac_xin = ?)
                """, VACCINE_NAME);
        jdbcTemplate.update("""
                delete from lich_tiem_chung where ma_vac_xin in (select ma_vac_xin from vac_xin where ten_vac_xin = ?)
                """, VACCINE_NAME);
        jdbcTemplate.update("delete from vac_xin where ten_vac_xin = ?", VACCINE_NAME);
        jdbcTemplate.update("""
                delete from nguoi_dung where ma_tai_khoan in (select ma_tai_khoan from tai_khoan where ten_dang_nhap = ?)
                """, CUSTOMER_USERNAME);
        jdbcTemplate.update("delete from tai_khoan where ten_dang_nhap in (?, ?, ?)",
                CUSTOMER_USERNAME, SUPPORT_USERNAME, ADMIN_USERNAME);
    }

    @Test
    void customerReceivesEmailsWhenRegisteringAndWhenConfirmed() throws Exception {
        String body = mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maVacXin": %d, "maLichTiem": %d}
                                """.formatted(schedule.getVacXin().getMaVacXin(), schedule.getMaLichTiem())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Number maDangKy = JsonPath.read(body, "$.maDangKy");

        mockMvc.perform(patch("/api/v1/registrations/{id}/confirm", maDangKy.longValue())
                        .header("Authorization", supportToken))
                .andExpect(status().isOk());

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, timeout(5000).times(2)).send(captor.capture());
        List<MimeMessage> emails = captor.getAllValues();
        assertThat(emails).extracting(MimeMessage::getSubject)
                .containsExactlyInAnyOrder("Đăng ký tiêm đã được ghi nhận", "Đăng ký tiêm đã được xác nhận");
        MimeMessage received = emails.getFirst();
        assertThat(received.getRecipients(Message.RecipientType.TO)[0].toString()).isEqualTo(CUSTOMER_EMAIL);
        assertThat((String) received.getContent())
                .contains("Khách Nhận Email", VACCINE_NAME, "JUnitDKMail Trạm A", "08:00 ngày 15/01/2030");
    }

    @Test
    void customerIsEmailedWhenScheduleTimeOrPlaceChanges() throws Exception {
        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maVacXin": %d, "maLichTiem": %d}
                                """.formatted(schedule.getVacXin().getMaVacXin(), schedule.getMaLichTiem())))
                .andExpect(status().isCreated());
        verify(mailSender, timeout(5000).times(1)).send(any(MimeMessage.class));

        mockMvc.perform(put("/api/v1/vaccination-schedules/{id}", schedule.getMaLichTiem())
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson("2030-01-16T09:30:00", "JUnitDKMail Trạm B", null)))
                .andExpect(status().isOk());
        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, timeout(5000).times(2)).send(captor.capture());
        MimeMessage changed = captor.getAllValues().stream()
                .filter(email -> subjectOf(email).equals("Lịch tiêm của bạn đã thay đổi"))
                .findFirst().orElseThrow();
        assertThat((String) changed.getContent()).contains("09:30 ngày 16/01/2030", "JUnitDKMail Trạm B");

        mockMvc.perform(put("/api/v1/vaccination-schedules/{id}", schedule.getMaLichTiem())
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson("2030-01-16T09:30:00", "JUnitDKMail Trạm B", "Chỉ sửa ghi chú")))
                .andExpect(status().isOk());
        verify(mailSender, after(1000).times(2)).send(any(MimeMessage.class));
    }

    private String scheduleJson(String thoiGianTiem, String diaDiem, String ghiChu) {
        return """
                {"maVacXin": %d, "thoiGianTiem": "%s", "diaDiem": "%s", "soLuongDuKien": 10, "ghiChu": %s}
                """.formatted(schedule.getVacXin().getMaVacXin(), thoiGianTiem, diaDiem,
                ghiChu != null ? "\"" + ghiChu + "\"" : "null");
    }

    private static String subjectOf(MimeMessage email) {
        try {
            return email.getSubject();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private TaiKhoan account(String username, String roleName, String email) {
        return taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(roleName).orElseThrow())
                .tenDangNhap(username)
                .email(email)
                .matKhau("not-used")
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
    }
}
