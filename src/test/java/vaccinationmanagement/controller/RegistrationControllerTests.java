package vaccinationmanagement.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.entity.DangKyTiem;
import vaccinationmanagement.entity.KhoVacXin;
import vaccinationmanagement.entity.LichTiemChung;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.DangKyTiemRepository;
import vaccinationmanagement.repository.KhoVacXinRepository;
import vaccinationmanagement.repository.LichTiemChungRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;
import vaccinationmanagement.service.RegistrationService;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RegistrationControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VacXinRepository vacXinRepository;

    @Autowired
    private LichTiemChungRepository lichTiemChungRepository;

    @Autowired
    private DangKyTiemRepository dangKyTiemRepository;

    @Autowired
    private KhoVacXinRepository khoVacXinRepository;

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
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private RegistrationService registrationService;

    private VacXin vaccine;
    private VacXin otherVaccine;
    private LichTiemChung scheduleA;
    private LichTiemChung scheduleB;
    private LichTiemChung fullSchedule;
    private LichTiemChung pastSchedule;
    private LichTiemChung otherVaccineSchedule;
    private KhoVacXin longLot;
    private KhoVacXin soonLot;
    private KhoVacXin expiredLot;
    private NguoiDung customer;
    private NguoiDung otherCustomer;
    private String customerToken;
    private String otherCustomerToken;
    private String supportToken;
    private String doctorToken;

    @BeforeEach
    void setUp() {
        vaccine = createVaccine("JUnitDK Vaccine");
        otherVaccine = createVaccine("JUnitDK Vaccine Khác");
        LocalDateTime nextWeek = LocalDateTime.now().plusDays(7).withNano(0);
        scheduleA = createSchedule(vaccine, nextWeek, "JUnitDK Trạm A", 10);
        scheduleB = createSchedule(vaccine, nextWeek.plusDays(1), "JUnitDK Trạm B", 10);
        fullSchedule = createSchedule(vaccine, nextWeek.plusDays(2), "JUnitDK Trạm Đầy", 1);
        pastSchedule = createSchedule(vaccine, LocalDateTime.now().minusDays(1), "JUnitDK Trạm Cũ", 10);
        otherVaccineSchedule = createSchedule(otherVaccine, nextWeek, "JUnitDK Trạm A", 10);
        longLot = createLot(vaccine, "JDK-LONG", 50, LocalDate.now().plusYears(2));
        soonLot = createLot(vaccine, "JDK-SOON", 5, LocalDate.now().plusMonths(6));
        expiredLot = createLot(vaccine, "JDK-EXPIRED", 100, LocalDate.now().minusDays(1));

        TaiKhoan customerAccount = account("junit_dk_khach", RoleNames.NGUOI_DUNG);
        customer = nguoiDungRepository.save(NguoiDung.builder()
                .taiKhoan(customerAccount).hoTen("Khách Đăng Ký").soDienThoai("0999000901").build());
        TaiKhoan otherAccount = account("junit_dk_khach2", RoleNames.NGUOI_DUNG);
        otherCustomer = nguoiDungRepository.save(NguoiDung.builder()
                .taiKhoan(otherAccount).hoTen("Khách Khác").soDienThoai("0999000902").build());
        dangKyTiemRepository.save(DangKyTiem.builder()
                .nguoiDung(otherCustomer).vacXin(vaccine).lichTiem(fullSchedule)
                .ngayDangKy(LocalDateTime.now()).soLuong(1).trangThai(TrangThaiDangKy.CHO_XAC_NHAN).build());

        customerToken = bearer(customerAccount);
        otherCustomerToken = bearer(otherAccount);
        supportToken = bearer(staff("junit_dk_hotro", RoleNames.NV_HO_TRO, "079099994001").getTaiKhoan());
        doctorToken = bearer(staff("junit_dk_bs", RoleNames.NV_Y_TE, "079099994002").getTaiKhoan());
    }

    @Test
    void customerRegistersForScheduleAndSeesItInOwnList() throws Exception {
        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), scheduleA.getMaLichTiem(), 2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.trangThai").value("CHO_XAC_NHAN"))
                .andExpect(jsonPath("$.maNguoiDung").value(customer.getMaNguoiDung()))
                .andExpect(jsonPath("$.soLuong").value(2))
                .andExpect(jsonPath("$.thanhTien").value(600000.0))
                .andExpect(jsonPath("$.diaDiem").value("JUnitDK Trạm A"));

        mockMvc.perform(get("/api/v1/registrations/me").header("Authorization", customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
        mockMvc.perform(get("/api/v1/vaccination-schedules/{id}", scheduleA.getMaLichTiem()))
                .andExpect(jsonPath("$.soChoConLai").value(8));
    }

    @Test
    void registrationRulesForSchedules() throws Exception {
        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), fullSchedule.getMaLichTiem())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Lịch tiêm chỉ còn 0 chỗ"));

        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), pastSchedule.getMaLichTiem())))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), otherVaccineSchedule.getMaLichTiem())))
                .andExpect(status().isBadRequest());

        register(customerToken, scheduleA.getMaLichTiem());
        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), scheduleA.getMaLichTiem())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Khách hàng đã đăng ký lịch tiêm này"));

        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), scheduleB.getMaLichTiem(), 6)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.soLuong").exists());
        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", otherCustomerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), scheduleB.getMaLichTiem(), 5)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), scheduleB.getMaLichTiem(), 5)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", otherCustomerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), null, 1)))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/v1/vaccination-schedules/{id}", scheduleB.getMaLichTiem()))
                .andExpect(jsonPath("$.soChoConLai").value(0));
    }

    @Test
    void completeConsumesEveryShotOfTheRegistration() throws Exception {
        String body = mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), scheduleA.getMaLichTiem(), 2)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Long id = ((Number) JsonPath.read(body, "$.maDangKy")).longValue();

        mockMvc.perform(patch("/api/v1/registrations/{id}/complete", id)
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maLoKho\": %d}".formatted(soonLot.getMaLoKho())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("DA_TIEM"));

        khoVacXinRepository.flush();
        assertThat(soLuongTon(soonLot)).isEqualTo(3);
        assertThat(jdbcTemplate.queryForObject(
                "select so_luong from phieu_nhap_xuat_kho where ma_yeu_cau = ?", Integer.class, "DANG-KY-" + id))
                .isEqualTo(2);
        assertThat(jdbcTemplate.queryForObject(
                "select count(*) from lich_su_tiem_ke_don l join ho_so_benh_an h on h.ma_ho_so = l.ma_ho_so "
                        + "where h.ma_nguoi_dung = ? and l.ma_lo_kho = ?",
                Integer.class, customer.getMaNguoiDung(), soonLot.getMaLoKho())).isEqualTo(2);
    }

    @Test
    void vaccineOnlyRegistrationCanNotBeDuplicated() throws Exception {
        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maLichTiem").doesNotExist())
                .andExpect(jsonPath("$.soLuong").value(1));

        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), null)))
                .andExpect(status().isConflict());
    }

    @Test
    void staffRegistersOnBehalfOfCustomer() throws Exception {
        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), scheduleA.getMaLichTiem())))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(customer.getMaNguoiDung(), vaccine.getMaVacXin(), scheduleA.getMaLichTiem())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tenNguoiDung").value("Khách Đăng Ký"));
    }

    @Test
    void customerOnlySeesAndCancelsOwnRegistrations() throws Exception {
        Long id = register(customerToken, scheduleA.getMaLichTiem());

        mockMvc.perform(get("/api/v1/registrations/{id}", id).header("Authorization", otherCustomerToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/v1/registrations/{id}/cancel", id).header("Authorization", otherCustomerToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/registrations/{id}", id).header("Authorization", supportToken))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/registrations/{id}/cancel", id).header("Authorization", customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("DA_HUY"));
        mockMvc.perform(patch("/api/v1/registrations/{id}/cancel", id).header("Authorization", customerToken))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/v1/vaccination-schedules/{id}", scheduleA.getMaLichTiem()))
                .andExpect(jsonPath("$.soChoConLai").value(10));
    }

    @Test
    void staffConfirmsRegistration() throws Exception {
        Long id = register(customerToken, scheduleA.getMaLichTiem());

        mockMvc.perform(patch("/api/v1/registrations/{id}/confirm", id).header("Authorization", customerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/v1/registrations/{id}/confirm", id).header("Authorization", supportToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("DA_XAC_NHAN"));
        mockMvc.perform(patch("/api/v1/registrations/{id}/confirm", id).header("Authorization", supportToken))
                .andExpect(status().isConflict());
    }

    @Test
    void completeRequiresLotWhenSeveralUsableLotsExist() throws Exception {
        Long id = register(customerToken, scheduleA.getMaLichTiem());

        mockMvc.perform(get("/api/v1/registrations/{id}/usable-lots", id).header("Authorization", doctorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].maLoKho").value(soonLot.getMaLoKho()))
                .andExpect(jsonPath("$[1].maLoKho").value(longLot.getMaLoKho()));
        mockMvc.perform(get("/api/v1/registrations/{id}/usable-lots", id).header("Authorization", supportToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/v1/registrations/{id}/complete", id).header("Authorization", doctorToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Vắc xin JUnitDK Vaccine đang có nhiều lô còn hạn, vui lòng chọn lô đã dùng (maLoKho)"));
        khoVacXinRepository.flush();
        assertThat(soLuongTon(soonLot)).isEqualTo(5);
        assertThat(soLuongTon(longLot)).isEqualTo(50);
    }

    @Test
    void completeUsesTheOnlyUsableLotAndRecordsHistory() throws Exception {
        Long id = register(customerToken, scheduleA.getMaLichTiem());
        longLot.setSoLuongTon(0);
        khoVacXinRepository.flush();

        mockMvc.perform(patch("/api/v1/registrations/{id}/complete", id)
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phanUngSauTiem\": \"Không có phản ứng\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("DA_TIEM"));

        khoVacXinRepository.flush();
        assertThat(soLuongTon(soonLot)).isEqualTo(4);
        assertThat(soLuongTon(longLot)).isEqualTo(0);
        assertThat(soLuongTon(expiredLot)).isEqualTo(100);
        assertThat(jdbcTemplate.queryForObject(
                "select count(*) from phieu_nhap_xuat_kho where ma_yeu_cau = ? and loai_phieu = 'XUAT'",
                Integer.class, "DANG-KY-" + id)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject("""
                select count(*) from lich_su_tiem_ke_don l join ho_so_benh_an h on h.ma_ho_so = l.ma_ho_so
                where h.ma_nguoi_dung = ? and l.loai_ban_ghi = 'TIEM' and l.phan_ung_sau_tiem = N'Không có phản ứng'
                  and l.ma_lo_kho = ?
                """, Integer.class, customer.getMaNguoiDung(), soonLot.getMaLoKho())).isEqualTo(1);

        mockMvc.perform(patch("/api/v1/registrations/{id}/complete", id).header("Authorization", doctorToken))
                .andExpect(status().isConflict());
    }

    @Test
    void completeValidatesChosenLot() throws Exception {
        Long id = register(customerToken, scheduleA.getMaLichTiem());
        KhoVacXin otherVaccineLot = createLot(otherVaccine, "JDK-OTHER", 10, LocalDate.now().plusYears(1));

        mockMvc.perform(patch("/api/v1/registrations/{id}/complete", id)
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maLoKho\": %d}".formatted(otherVaccineLot.getMaLoKho())))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/v1/registrations/{id}/complete", id)
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maLoKho\": %d}".formatted(expiredLot.getMaLoKho())))
                .andExpect(status().isConflict());
        mockMvc.perform(patch("/api/v1/registrations/{id}/complete", id).header("Authorization", supportToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/v1/registrations/{id}/complete", id)
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maLoKho\": %d}".formatted(longLot.getMaLoKho())))
                .andExpect(status().isOk());
        khoVacXinRepository.flush();
        assertThat(soLuongTon(longLot)).isEqualTo(49);
        assertThat(soLuongTon(soonLot)).isEqualTo(5);
        assertThat(jdbcTemplate.queryForObject("""
                select l.ma_lo_kho from lich_su_tiem_ke_don l join ho_so_benh_an h on h.ma_ho_so = l.ma_ho_so
                where h.ma_nguoi_dung = ?
                """, Long.class, customer.getMaNguoiDung())).isEqualTo(longLot.getMaLoKho());
    }

    @Test
    void completeFailsWhenNoUsableStock() throws Exception {
        String body = mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, otherVaccine.getMaVacXin(), otherVaccineSchedule.getMaLichTiem())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Number id = JsonPath.read(body, "$.maDangKy");

        mockMvc.perform(patch("/api/v1/registrations/{id}/complete", id.longValue()).header("Authorization", doctorToken))
                .andExpect(status().isConflict());
    }

    @Test
    void rescheduleMovesRegistrationAndFreesOldSlot() throws Exception {
        Long id = register(customerToken, scheduleA.getMaLichTiem());
        mockMvc.perform(patch("/api/v1/registrations/{id}/confirm", id).header("Authorization", supportToken))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/registrations/{id}/reschedule", id)
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rescheduleJson(scheduleB.getMaLichTiem())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maLichTiem").value(scheduleB.getMaLichTiem()))
                .andExpect(jsonPath("$.trangThai").value("CHO_XAC_NHAN"));

        mockMvc.perform(get("/api/v1/vaccination-schedules/{id}", scheduleA.getMaLichTiem()))
                .andExpect(jsonPath("$.soChoConLai").value(10));
        mockMvc.perform(get("/api/v1/vaccination-schedules/{id}", scheduleB.getMaLichTiem()))
                .andExpect(jsonPath("$.soChoConLai").value(9));
    }

    @Test
    void rescheduleToFullScheduleKeepsOriginalRegistration() throws Exception {
        Long id = register(customerToken, scheduleA.getMaLichTiem());

        mockMvc.perform(patch("/api/v1/registrations/{id}/reschedule", id)
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rescheduleJson(fullSchedule.getMaLichTiem())))
                .andExpect(status().isConflict());
        mockMvc.perform(patch("/api/v1/registrations/{id}/reschedule", id)
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rescheduleJson(scheduleA.getMaLichTiem())))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/registrations/{id}", id).header("Authorization", customerToken))
                .andExpect(jsonPath("$.maLichTiem").value(scheduleA.getMaLichTiem()));
    }

    @Test
    void rescheduleAssignsScheduleToVaccineOnlyRegistrationButNotToFinishedOnes() throws Exception {
        String body = mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), null)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Long id = ((Number) JsonPath.read(body, "$.maDangKy")).longValue();

        mockMvc.perform(patch("/api/v1/registrations/{id}/reschedule", id)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rescheduleJson(scheduleB.getMaLichTiem())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diaDiem").value("JUnitDK Trạm B"));

        mockMvc.perform(patch("/api/v1/registrations/{id}/complete", id)
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maLoKho\": %d}".formatted(soonLot.getMaLoKho())))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/registrations/{id}/reschedule", id)
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rescheduleJson(scheduleA.getMaLichTiem())))
                .andExpect(status().isConflict());
    }

    @Test
    void staffSearchesRegistrations() throws Exception {
        register(customerToken, scheduleA.getMaLichTiem());

        mockMvc.perform(get("/api/v1/registrations")
                        .param("maVacXin", vaccine.getMaVacXin().toString())
                        .param("trangThai", "CHO_XAC_NHAN")
                        .param("keyword", "0999000901")
                        .header("Authorization", doctorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
        mockMvc.perform(get("/api/v1/registrations").header("Authorization", customerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void staffMarksNoShowOnlyAfterScheduleHasPassed() throws Exception {
        Long upcoming = register(customerToken, scheduleA.getMaLichTiem());
        Long passed = saveRegistration(pastSchedule, TrangThaiDangKy.DA_XAC_NHAN).getMaDangKy();
        Long vaccineOnly = saveRegistration(null, TrangThaiDangKy.CHO_XAC_NHAN).getMaDangKy();

        mockMvc.perform(patch("/api/v1/registrations/{id}/no-show", passed).header("Authorization", customerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/v1/registrations/{id}/no-show", upcoming).header("Authorization", supportToken))
                .andExpect(status().isConflict());
        mockMvc.perform(patch("/api/v1/registrations/{id}/no-show", vaccineOnly).header("Authorization", supportToken))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/registrations/{id}/no-show", passed).header("Authorization", supportToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("VANG_MAT"));
        mockMvc.perform(patch("/api/v1/registrations/{id}/no-show", passed).header("Authorization", supportToken))
                .andExpect(status().isConflict());
        mockMvc.perform(patch("/api/v1/registrations/{id}/complete", passed).header("Authorization", doctorToken))
                .andExpect(status().isConflict());
        mockMvc.perform(patch("/api/v1/registrations/{id}/cancel", passed).header("Authorization", customerToken))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/v1/registrations/me")
                        .param("trangThai", "VANG_MAT")
                        .header("Authorization", customerToken))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void overdueRegistrationsAreMarkedNoShowAfterGracePeriod() {
        LichTiemChung longAgo = createSchedule(vaccine, LocalDateTime.now().minusDays(3), "JUnitDK Trạm Quá Hạn", 10);
        LichTiemChung justEnded = createSchedule(vaccine, LocalDateTime.now().minusHours(2), "JUnitDK Trạm Vừa Xong", 10);
        DangKyTiem overdue = saveRegistration(longAgo, TrangThaiDangKy.DA_XAC_NHAN);
        DangKyTiem withinGrace = saveRegistration(justEnded, TrangThaiDangKy.CHO_XAC_NHAN);
        DangKyTiem cancelled = saveRegistration(longAgo, TrangThaiDangKy.DA_HUY);
        DangKyTiem upcoming = saveRegistration(scheduleA, TrangThaiDangKy.DA_XAC_NHAN);

        assertThat(registrationService.markOverdueRegistrationsNoShow()).isGreaterThanOrEqualTo(1);

        assertThat(overdue.getTrangThai()).isEqualTo(TrangThaiDangKy.VANG_MAT);
        assertThat(withinGrace.getTrangThai()).isEqualTo(TrangThaiDangKy.CHO_XAC_NHAN);
        assertThat(cancelled.getTrangThai()).isEqualTo(TrangThaiDangKy.DA_HUY);
        assertThat(upcoming.getTrangThai()).isEqualTo(TrangThaiDangKy.DA_XAC_NHAN);
    }

    private DangKyTiem saveRegistration(LichTiemChung lich, TrangThaiDangKy trangThai) {
        return dangKyTiemRepository.save(DangKyTiem.builder()
                .nguoiDung(customer).vacXin(vaccine).lichTiem(lich)
                .ngayDangKy(LocalDateTime.now().minusDays(5)).soLuong(1).trangThai(trangThai).build());
    }

    private Long register(String token, Long maLichTiem) throws Exception {
        String body = mockMvc.perform(post("/api/v1/registrations")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(null, vaccine.getMaVacXin(), maLichTiem)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.maDangKy")).longValue();
    }

    private int soLuongTon(KhoVacXin lot) {
        return jdbcTemplate.queryForObject("select so_luong_ton from kho_vac_xin where ma_lo_kho = ?",
                Integer.class, lot.getMaLoKho());
    }

    private VacXin createVaccine(String ten) {
        return vacXinRepository.save(VacXin.builder()
                .tenVacXin(ten).hamLuong("0,5 ml/liều").giaBan(new BigDecimal("300000")).build());
    }

    private LichTiemChung createSchedule(VacXin vacXin, LocalDateTime thoiGian, String diaDiem, int soLuong) {
        return lichTiemChungRepository.save(LichTiemChung.builder()
                .vacXin(vacXin).thoiGianTiem(thoiGian).diaDiem(diaDiem).soLuongDuKien(soLuong).build());
    }

    private KhoVacXin createLot(VacXin vacXin, String soLo, int soLuong, LocalDate hanSuDung) {
        return khoVacXinRepository.save(KhoVacXin.builder()
                .vacXin(vacXin).soLo(soLo).ngayNhan(LocalDate.now().minusMonths(1))
                .hanSuDung(hanSuDung).soLuongTon(soLuong).build());
    }

    private TaiKhoan account(String username, String roleName) {
        return taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(roleName).orElseThrow())
                .tenDangNhap(username)
                .matKhau("not-used")
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
    }

    private NhanVien staff(String username, String roleName, String cmnd) {
        return nhanVienRepository.save(NhanVien.builder()
                .taiKhoan(account(username, roleName)).hoTen("Nhân Viên " + username).cmnd(cmnd).build());
    }

    private String bearer(TaiKhoan taiKhoan) {
        return "Bearer " + jwtService.generateAccessToken(taiKhoan);
    }

    private static String registrationJson(Long maNguoiDung, Long maVacXin, Long maLichTiem) {
        return registrationJson(maNguoiDung, maVacXin, maLichTiem, null);
    }

    private static String registrationJson(Long maNguoiDung, Long maVacXin, Long maLichTiem, Integer soLuong) {
        return """
                {"maNguoiDung": %s, "maVacXin": %d, "maLichTiem": %s, "soLuong": %s}
                """.formatted(maNguoiDung, maVacXin, maLichTiem, soLuong);
    }

    private static String rescheduleJson(Long maLichTiem) {
        return """
                {"maLichTiem": %d}
                """.formatted(maLichTiem);
    }
}
