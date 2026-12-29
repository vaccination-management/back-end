package vaccinationmanagement.controller;

import com.jayway.jsonpath.JsonPath;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.entity.HoSoBenhAn;
import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhacLichTiem;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;
import vaccinationmanagement.entity.enumeration.TrangThaiGui;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.HoSoBenhAnRepository;
import vaccinationmanagement.repository.LichSuTiemKeDonRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhacLichTiemRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;
import vaccinationmanagement.service.support.VaccinationReminderJob;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReminderControllerTests {

    private static final String CUSTOMER_EMAIL = "junit_nl_khach@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VacXinRepository vacXinRepository;

    @Autowired
    private HoSoBenhAnRepository hoSoBenhAnRepository;

    @Autowired
    private LichSuTiemKeDonRepository lichSuTiemKeDonRepository;

    @Autowired
    private NhacLichTiemRepository nhacLichTiemRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private NhanVienRepository nhanVienRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private VaccinationReminderJob vaccinationReminderJob;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private JavaMailSender mailSender;

    private NguoiDung customer;
    private NguoiDung otherCustomer;
    private NguoiDung walkInCustomer;
    private String customerToken;
    private String otherCustomerToken;
    private String supportToken;
    private String doctorToken;

    @BeforeEach
    void setUp() {
        when(mailSender.createMimeMessage()).thenAnswer(invocation -> new MimeMessage((Session) null));

        TaiKhoan customerAccount = account("junit_nl_khach", RoleNames.NGUOI_DUNG, CUSTOMER_EMAIL);
        customer = customer(customerAccount, "Khách Nhắc Lịch", "0999000961");
        TaiKhoan otherAccount = account("junit_nl_khach2", RoleNames.NGUOI_DUNG, "junit_nl_khach2@example.com");
        otherCustomer = customer(otherAccount, "Khách Khác", "0999000962");
        walkInCustomer = customer(null, "Khách Vãng Lai", "0999000963");

        customerToken = bearer(customerAccount);
        otherCustomerToken = bearer(otherAccount);
        supportToken = bearer(staff("junit_nl_hotro", RoleNames.NV_HO_TRO, "079099996001").getTaiKhoan());
        doctorToken = bearer(staff("junit_nl_bs", RoleNames.NV_Y_TE, "079099996002").getTaiKhoan());
    }

    @Test
    void supportCreatesReminderUsingCustomerEmailByDefault() throws Exception {
        mockMvc.perform(post("/api/v1/reminders")
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reminderJson(customer.getMaNguoiDung(), null, null, "  Nhớ mang sổ tiêm  ")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(CUSTOMER_EMAIL))
                .andExpect(jsonPath("$.trangThaiGui").value("CHO_GUI"))
                .andExpect(jsonPath("$.thoiGianGui").isNotEmpty())
                .andExpect(jsonPath("$.ghiChu").value("Nhớ mang sổ tiêm"))
                .andExpect(jsonPath("$.tenNhanVien").value("Nhân Viên junit_nl_hotro"));

        mockMvc.perform(post("/api/v1/reminders")
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reminderJson(walkInCustomer.getMaNguoiDung(), null, null, null)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/reminders")
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reminderJson(walkInCustomer.getMaNguoiDung(), "vanglai@example.com", null, null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("vanglai@example.com"));

        mockMvc.perform(post("/api/v1/reminders")
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reminderJson(walkInCustomer.getMaNguoiDung(), "khong-hop-le", null, null)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/reminders")
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reminderJson(-1L, "a@example.com", null, null)))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/reminders")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reminderJson(customer.getMaNguoiDung(), null, null, null)))
                .andExpect(status().isCreated());

        String financeToken = bearer(staff("junit_nl_tc", RoleNames.NV_TAI_CHINH, "079099996003").getTaiKhoan());
        mockMvc.perform(post("/api/v1/reminders")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reminderJson(customer.getMaNguoiDung(), null, null, null)))
                .andExpect(status().isForbidden());
    }

    @Test
    void sendEmailsPlannedDosesPriceAndHistoryOnlyOnce() throws Exception {
        VacXin vaccine = createVaccine("JUnitNL Vaccine Sắp Tiêm", "300000");
        VacXin finishedVaccine = createVaccine("JUnitNL Vaccine Đã Đủ", "150000");
        HoSoBenhAn hoSo = hoSoBenhAnRepository.save(HoSoBenhAn.builder()
                .nguoiDung(customer).ngayLap(LocalDate.now().minusYears(1)).build());
        LocalDateTime now = LocalDateTime.now().withNano(0);
        saveHistory(hoSo, vaccine, LoaiBanGhi.TIEM, now.minusDays(30), now.plusDays(10), "Trạm JUnitNL");
        saveHistory(hoSo, finishedVaccine, LoaiBanGhi.TIEM, now.minusDays(60), null, null);
        Long id = createReminder(customer.getMaNguoiDung(), "Bé cần tiêm mũi nhắc lại");

        mockMvc.perform(post("/api/v1/reminders/{id}/send", id).header("Authorization", supportToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThaiGui").value("DA_GUI"))
                .andExpect(jsonPath("$.thoiGianDaGui").isNotEmpty())
                .andExpect(jsonPath("$.loiGui").doesNotExist());

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(captor.capture());
        MimeMessage email = captor.getValue();
        String html = (String) email.getContent();
        assertThat(email.getSubject()).isEqualTo("Nhắc lịch tiêm chủng");
        assertThat(email.getRecipients(Message.RecipientType.TO)[0].toString()).isEqualTo(CUSTOMER_EMAIL);
        assertThat(html)
                .contains("Khách Nhắc Lịch")
                .contains("Bé cần tiêm mũi nhắc lại")
                .contains("JUnitNL Vaccine Sắp Tiêm")
                .contains("300.000 đ")
                .contains(now.plusDays(10).toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .contains("JUnitNL Vaccine Đã Đủ")
                .contains("Trạm JUnitNL")
                .doesNotContain("150.000 đ");

        mockMvc.perform(post("/api/v1/reminders/{id}/send", id).header("Authorization", supportToken))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/v1/reminders/{id}", id)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reminderJson(customer.getMaNguoiDung(), null, null, null)))
                .andExpect(status().isConflict());
    }

    @Test
    void failedSendIsRecordedAndCanBeFixedThenResent() throws Exception {
        Long id = createReminder(customer.getMaNguoiDung(), null);
        doThrow(new MailSendException("SMTP server unavailable")).when(mailSender).send(any(MimeMessage.class));

        mockMvc.perform(post("/api/v1/reminders/{id}/send", id).header("Authorization", supportToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThaiGui").value("THAT_BAI"))
                .andExpect(jsonPath("$.loiGui").value("SMTP server unavailable"))
                .andExpect(jsonPath("$.thoiGianDaGui").doesNotExist());

        mockMvc.perform(put("/api/v1/reminders/{id}", id)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reminderJson(customer.getMaNguoiDung(), "junit_nl_moi@example.com", null, null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThaiGui").value("CHO_GUI"))
                .andExpect(jsonPath("$.email").value("junit_nl_moi@example.com"))
                .andExpect(jsonPath("$.loiGui").doesNotExist());

        doNothing().when(mailSender).send(any(MimeMessage.class));
        mockMvc.perform(post("/api/v1/reminders/{id}/send", id).header("Authorization", supportToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThaiGui").value("DA_GUI"));
    }

    @Test
    void staffSearchesAndCustomerSeesOnlyOwnReminders() throws Exception {
        Long id = createReminder(customer.getMaNguoiDung(), null);
        createReminder(otherCustomer.getMaNguoiDung(), null);

        mockMvc.perform(get("/api/v1/reminders")
                        .header("Authorization", supportToken)
                        .param("keyword", "0999000961")
                        .param("trangThaiGui", "CHO_GUI"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].maNhacLich").value(id));

        mockMvc.perform(get("/api/v1/reminders")
                        .header("Authorization", supportToken)
                        .param("maNguoiDung", customer.getMaNguoiDung().toString())
                        .param("trangThaiGui", "DA_GUI"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));

        mockMvc.perform(get("/api/v1/reminders")
                        .header("Authorization", supportToken)
                        .param("tuNgay", "2026-12-10")
                        .param("denNgay", "2026-12-01"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/reminders/{id}", id).header("Authorization", supportToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenNguoiDung").value("Khách Nhắc Lịch"));

        mockMvc.perform(get("/api/v1/reminders/me").header("Authorization", customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].maNhacLich").value(id));

        mockMvc.perform(get("/api/v1/reminders/me").header("Authorization", otherCustomerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        mockMvc.perform(get("/api/v1/reminders").header("Authorization", customerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteHidesReminder() throws Exception {
        Long id = createReminder(customer.getMaNguoiDung(), null);

        mockMvc.perform(delete("/api/v1/reminders/{id}", id).header("Authorization", supportToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/reminders/{id}", id).header("Authorization", supportToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/reminders/{id}/send", id).header("Authorization", supportToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/reminders/me").header("Authorization", customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void jobSendsOnlyDuePendingRemindersOfActiveCustomers() {
        NhacLichTiem due = saveReminder(customer, LocalDateTime.now().minusMinutes(5), TrangThaiGui.CHO_GUI);
        NhacLichTiem future = saveReminder(customer, LocalDateTime.now().plusDays(1), TrangThaiGui.CHO_GUI);
        NhacLichTiem failed = saveReminder(customer, LocalDateTime.now().minusDays(1), TrangThaiGui.THAT_BAI);
        NguoiDung deletedCustomer = customer(null, "Khách Đã Xóa", "0999000964");
        deletedCustomer.setThoiGianXoa(LocalDateTime.now());
        NhacLichTiem ofDeleted = saveReminder(deletedCustomer, LocalDateTime.now().minusMinutes(5), TrangThaiGui.CHO_GUI);
        nhacLichTiemRepository.flush();

        vaccinationReminderJob.sendDueReminders();
        nhacLichTiemRepository.flush();

        assertThat(due.getTrangThaiGui()).isEqualTo(TrangThaiGui.DA_GUI);
        assertThat(due.getThoiGianDaGui()).isNotNull();
        assertThat(future.getTrangThaiGui()).isEqualTo(TrangThaiGui.CHO_GUI);
        assertThat(failed.getTrangThaiGui()).isEqualTo(TrangThaiGui.THAT_BAI);
        assertThat(ofDeleted.getTrangThaiGui()).isEqualTo(TrangThaiGui.CHO_GUI);
    }

    @Test
    void customerCannotManageReminders() throws Exception {
        Long id = createReminder(customer.getMaNguoiDung(), null);

        mockMvc.perform(post("/api/v1/reminders/{id}/send", id).header("Authorization", customerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/reminders/{id}", id).header("Authorization", customerToken))
                .andExpect(status().isForbidden());
        verify(mailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void automaticReminderIsCreatedOnceForDosesDueWithinThreeDays() throws Exception {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        HoSoBenhAn hoSo = medicalRecord(customer);
        LichSuTiemKeDon dueShot = saveHistory(hoSo, createVaccine("JUnitNL Auto Sắp Tiêm", "300000"),
                LoaiBanGhi.TIEM, now.minusDays(30), now.plusDays(2), null);
        LichSuTiemKeDon duePrescription = saveHistory(hoSo, createVaccine("JUnitNL Auto Kê Đơn", "200000"),
                LoaiBanGhi.KE_DON, now.minusDays(1), now.plusDays(1), null);
        LichSuTiemKeDon later = saveHistory(hoSo, createVaccine("JUnitNL Auto Còn Xa", "100000"),
                LoaiBanGhi.TIEM, now.minusDays(30), now.plusDays(5), null);
        LichSuTiemKeDon overdue = saveHistory(hoSo, createVaccine("JUnitNL Auto Quá Hẹn", "100000"),
                LoaiBanGhi.TIEM, now.minusDays(60), now.minusDays(2), null);
        VacXin fulfilledVaccine = createVaccine("JUnitNL Auto Đã Tiêm", "100000");
        LichSuTiemKeDon fulfilled = saveHistory(hoSo, fulfilledVaccine, LoaiBanGhi.KE_DON,
                now.minusDays(10), now.plusDays(1), null);
        saveHistory(hoSo, fulfilledVaccine, LoaiBanGhi.TIEM, now.minusDays(1), null, null);
        lichSuTiemKeDonRepository.flush();

        vaccinationReminderJob.createAutomaticReminders();
        vaccinationReminderJob.createAutomaticReminders();
        nhacLichTiemRepository.flush();

        assertThat(automaticReminderCount(customer)).isEqualTo(1);
        assertThat(dueShot.getThoiGianNhacTuDong()).isNotNull();
        assertThat(duePrescription.getThoiGianNhacTuDong()).isNotNull();
        assertThat(later.getThoiGianNhacTuDong()).isNull();
        assertThat(overdue.getThoiGianNhacTuDong()).isNull();
        assertThat(fulfilled.getThoiGianNhacTuDong()).isNull();

        mockMvc.perform(get("/api/v1/reminders")
                        .header("Authorization", supportToken)
                        .param("maNguoiDung", customer.getMaNguoiDung().toString())
                        .param("tuDong", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].tuDong").value(true))
                .andExpect(jsonPath("$.content[0].trangThaiGui").value("CHO_GUI"))
                .andExpect(jsonPath("$.content[0].email").value(CUSTOMER_EMAIL))
                .andExpect(jsonPath("$.content[0].maNhanVien").doesNotExist());

        mockMvc.perform(get("/api/v1/reminders")
                        .header("Authorization", supportToken)
                        .param("maNguoiDung", customer.getMaNguoiDung().toString())
                        .param("tuDong", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void automaticReminderWithoutEmailIsFlaggedForStaff() {
        HoSoBenhAn hoSo = medicalRecord(walkInCustomer);
        saveHistory(hoSo, createVaccine("JUnitNL Auto Vãng Lai", "100000"), LoaiBanGhi.KE_DON,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), null);
        lichSuTiemKeDonRepository.flush();

        vaccinationReminderJob.createAutomaticReminders();
        nhacLichTiemRepository.flush();

        assertThat(jdbcTemplate.queryForObject("""
                select count(*) from nhac_lich_tiem
                where ma_nguoi_dung = ? and tu_dong = ? and trang_thai_gui = 'THAT_BAI' and email is null
                  and loi_gui = N'Khách hàng chưa có email, cần liên hệ trực tiếp'
                """, Integer.class, walkInCustomer.getMaNguoiDung(), true)).isEqualTo(1);
    }

    @Test
    void automaticReminderSkipsCustomerWithRecentReminder() throws Exception {
        createReminder(customer.getMaNguoiDung(), "Nhân viên đã hẹn");
        LichSuTiemKeDon plan = saveHistory(medicalRecord(customer), createVaccine("JUnitNL Auto Đã Có Nhắc", "100000"),
                LoaiBanGhi.KE_DON, LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), null);
        lichSuTiemKeDonRepository.flush();

        vaccinationReminderJob.createAutomaticReminders();
        nhacLichTiemRepository.flush();

        assertThat(automaticReminderCount(customer)).isZero();
        assertThat(plan.getThoiGianNhacTuDong()).isNotNull();
    }

    @Test
    void changingPlannedDateClearsAutomaticReminderMark() throws Exception {
        VacXin vaccine = createVaccine("JUnitNL Auto Đổi Hẹn", "100000");
        LocalDateTime tiemLuc = LocalDateTime.now().minusDays(1).withNano(0);
        LichSuTiemKeDon plan = saveHistory(medicalRecord(customer), vaccine, LoaiBanGhi.TIEM, tiemLuc,
                tiemLuc.plusDays(2), null);
        plan.setThoiGianNhacTuDong(LocalDateTime.now());
        lichSuTiemKeDonRepository.flush();

        mockMvc.perform(put("/api/v1/vaccination-histories/{id}", plan.getMaChiTiet())
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maVacXin": %d, "thoiGianTiem": "%s", "thoiGianTiemTiepTheo": "%s"}
                                """.formatted(vaccine.getMaVacXin(), tiemLuc, tiemLuc.plusDays(20))))
                .andExpect(status().isOk());

        assertThat(plan.getThoiGianNhacTuDong()).isNull();
    }

    private HoSoBenhAn medicalRecord(NguoiDung nguoiDung) {
        return hoSoBenhAnRepository.save(HoSoBenhAn.builder()
                .nguoiDung(nguoiDung).ngayLap(LocalDate.now().minusYears(1)).build());
    }

    private int automaticReminderCount(NguoiDung nguoiDung) {
        return jdbcTemplate.queryForObject(
                "select count(*) from nhac_lich_tiem where ma_nguoi_dung = ? and tu_dong = ? and thoi_gian_xoa is null",
                Integer.class, nguoiDung.getMaNguoiDung(), true);
    }

    private Long createReminder(Long maNguoiDung, String ghiChu) throws Exception {
        String body = mockMvc.perform(post("/api/v1/reminders")
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reminderJson(maNguoiDung, null, LocalDateTime.now().plusDays(3).withNano(0), ghiChu)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.maNhacLich")).longValue();
    }

    private NhacLichTiem saveReminder(NguoiDung nguoiDung, LocalDateTime thoiGianGui, TrangThaiGui trangThai) {
        return nhacLichTiemRepository.save(NhacLichTiem.builder()
                .nguoiDung(nguoiDung).email("junit_nl_job@example.com")
                .thoiGianGui(thoiGianGui).trangThaiGui(trangThai).build());
    }

    private LichSuTiemKeDon saveHistory(HoSoBenhAn hoSo, VacXin vacXin, LoaiBanGhi loai, LocalDateTime thoiGianTiem,
                                        LocalDateTime thoiGianTiemTiepTheo, String diaDiem) {
        return lichSuTiemKeDonRepository.save(LichSuTiemKeDon.builder()
                .hoSo(hoSo).vacXin(vacXin).loaiBanGhi(loai).thoiGianTiem(thoiGianTiem)
                .thoiGianTiemTiepTheo(thoiGianTiemTiepTheo).diaDiem(diaDiem).lieuLuong("0,5 ml").build());
    }

    private VacXin createVaccine(String ten, String giaBan) {
        return vacXinRepository.save(VacXin.builder()
                .tenVacXin(ten).hamLuong("0,5 ml/liều").giaBan(new BigDecimal(giaBan)).build());
    }

    private NguoiDung customer(TaiKhoan taiKhoan, String hoTen, String soDienThoai) {
        return nguoiDungRepository.save(NguoiDung.builder()
                .taiKhoan(taiKhoan).hoTen(hoTen).soDienThoai(soDienThoai).build());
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

    private NhanVien staff(String username, String roleName, String cmnd) {
        return nhanVienRepository.save(NhanVien.builder()
                .taiKhoan(account(username, roleName, null)).hoTen("Nhân Viên " + username).cmnd(cmnd).build());
    }

    private String bearer(TaiKhoan taiKhoan) {
        return "Bearer " + jwtService.generateAccessToken(taiKhoan);
    }

    private static String reminderJson(Long maNguoiDung, String email, LocalDateTime thoiGianGui, String ghiChu) {
        return """
                {"maNguoiDung": %d, "email": %s, "thoiGianGui": %s, "ghiChu": %s}
                """.formatted(maNguoiDung, quoted(email), quoted(thoiGianGui), quoted(ghiChu));
    }

    private static String quoted(Object value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}
