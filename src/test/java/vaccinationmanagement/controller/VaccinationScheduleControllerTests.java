package vaccinationmanagement.controller;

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
import vaccinationmanagement.entity.LichTiemChung;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.DangKyTiemRepository;
import vaccinationmanagement.repository.LichTiemChungRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class VaccinationScheduleControllerTests {

    private static final String MARKER = "junitlich";
    private static final LocalDateTime NEXT_WEEK = LocalDateTime.now().plusDays(7).truncatedTo(ChronoUnit.MINUTES);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VacXinRepository vacXinRepository;

    @Autowired
    private LichTiemChungRepository lichTiemChungRepository;

    @Autowired
    private DangKyTiemRepository dangKyTiemRepository;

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

    private VacXin vaccine;
    private VacXin otherVaccine;
    private LichTiemChung bookedSchedule;
    private LichTiemChung emptySchedule;
    private LichTiemChung pastSchedule;
    private NhanVien doctor;
    private NhanVien warehouseStaff;
    private String adminToken;
    private String doctorToken;

    @BeforeEach
    void setUp() {
        vaccine = createVaccine("JUnitLich Vaccine A", "Từ 2 tháng tuổi");
        otherVaccine = createVaccine("JUnitLich Vaccine B", "Mọi lứa tuổi");
        doctor = createStaff("junit_lich_bs", RoleNames.NV_Y_TE, "Bác Sĩ Kiểm Thử", "079099993001");
        warehouseStaff = createStaff("junit_lich_kho", RoleNames.NV_KHO, "Kho Kiểm Thử", "079099993002");
        adminToken = bearer(createStaff("junit_lich_admin", RoleNames.ADMIN, "Admin Kiểm Thử", "079099993003").getTaiKhoan());
        doctorToken = bearer(doctor.getTaiKhoan());

        bookedSchedule = createSchedule(vaccine, NEXT_WEEK, "JUnitLich Trạm A", 10);
        emptySchedule = createSchedule(vaccine, NEXT_WEEK.plusDays(1), "JUnitLich Trạm B", 20);
        pastSchedule = createSchedule(vaccine, LocalDateTime.now().minusDays(1), "JUnitLich Trạm C", 5);

        NguoiDung customer = nguoiDungRepository.save(NguoiDung.builder()
                .hoTen("Khách Đăng Ký Lịch")
                .ngaySinh(LocalDate.of(2020, 5, 1))
                .soDienThoai("0999000888")
                .nguoiGiamHo("Cha Kiểm Thử")
                .build());
        register(customer, bookedSchedule, TrangThaiDangKy.CHO_XAC_NHAN);
        register(customer, bookedSchedule, TrangThaiDangKy.DA_XAC_NHAN);
        register(customer, bookedSchedule, TrangThaiDangKy.DA_HUY);
    }

    @Test
    void searchSchedulesIsPublicShowsUpcomingWithRemainingSlots() throws Exception {
        mockMvc.perform(get("/api/v1/vaccination-schedules").param("keyword", MARKER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].diaDiem").value("JUnitLich Trạm A"))
                .andExpect(jsonPath("$.content[0].soChoDaDangKy").value(2))
                .andExpect(jsonPath("$.content[0].soChoConLai").value(8))
                .andExpect(jsonPath("$.content[0].giaBan").value(500000.0))
                .andExpect(jsonPath("$.content[1].soChoConLai").value(20));

        mockMvc.perform(get("/api/v1/vaccination-schedules")
                        .param("keyword", MARKER)
                        .param("tuNgay", LocalDate.now().minusDays(2).toString()))
                .andExpect(jsonPath("$.totalElements").value(3));

        mockMvc.perform(get("/api/v1/vaccination-schedules")
                        .param("diaDiem", "trạm b")
                        .param("maVacXin", vaccine.getMaVacXin().toString()))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getScheduleByIdIsPublic() throws Exception {
        mockMvc.perform(get("/api/v1/vaccination-schedules/{id}", bookedSchedule.getMaLichTiem()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenVacXin").value("JUnitLich Vaccine A"))
                .andExpect(jsonPath("$.tenNhanVien").value("Bác Sĩ Kiểm Thử"))
                .andExpect(jsonPath("$.soChoConLai").value(8));
    }

    @Test
    void adminCreatesScheduleWithDefaultAgeFromVaccine() throws Exception {
        mockMvc.perform(post("/api/v1/vaccination-schedules")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), doctor.getMaNhanVien(), NEXT_WEEK.plusDays(3), 30)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maLichTiem").isNumber())
                .andExpect(jsonPath("$.doTuoiKhuyenNghi").value("Từ 2 tháng tuổi"))
                .andExpect(jsonPath("$.tenNhanVien").value("Bác Sĩ Kiểm Thử"))
                .andExpect(jsonPath("$.soChoConLai").value(30));
    }

    @Test
    void createScheduleValidatesStaffVaccineAndTime() throws Exception {
        mockMvc.perform(post("/api/v1/vaccination-schedules")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), warehouseStaff.getMaNhanVien(), NEXT_WEEK, 10)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Nhân viên phụ trách lịch tiêm phải là nhân viên y tế"));

        mockMvc.perform(post("/api/v1/vaccination-schedules")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(Long.MAX_VALUE, null, NEXT_WEEK, 10)))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/vaccination-schedules")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"diaDiem\": \"\", \"soLuongDuKien\": 0, \"thoiGianTiem\": \"2000-01-01T08:00:00\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.maVacXin").exists())
                .andExpect(jsonPath("$.errors.thoiGianTiem").exists())
                .andExpect(jsonPath("$.errors.diaDiem").exists())
                .andExpect(jsonPath("$.errors.soLuongDuKien").exists());
    }

    @Test
    void duplicateScheduleReturnsConflictButOtherPlaceIsAllowed() throws Exception {
        mockMvc.perform(post("/api/v1/vaccination-schedules")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), null, NEXT_WEEK, 10, "junitlich trạm a")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Đã có lịch tiêm vắc xin này tại địa điểm và thời gian này (mã lịch "
                        + bookedSchedule.getMaLichTiem() + ")"));

        mockMvc.perform(post("/api/v1/vaccination-schedules")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), null, NEXT_WEEK, 10, "JUnitLich Trạm E")))
                .andExpect(status().isCreated());
    }

    @Test
    void updatingScheduleIntoAnotherOneReturnsConflict() throws Exception {
        mockMvc.perform(put("/api/v1/vaccination-schedules/{id}", emptySchedule.getMaLichTiem())
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), null, NEXT_WEEK, 20, "JUnitLich Trạm A")))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/v1/vaccination-schedules/{id}", bookedSchedule.getMaLichTiem())
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), doctor.getMaNhanVien(), NEXT_WEEK, 12, "JUnitLich Trạm A")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soLuongDuKien").value(12));
    }

    @Test
    void doctorCannotBeInTwoPlacesAtTheSameTime() throws Exception {
        mockMvc.perform(post("/api/v1/vaccination-schedules")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(otherVaccine.getMaVacXin(), doctor.getMaNhanVien(), NEXT_WEEK, 10,
                                "JUnitLich Trạm Khác")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Nhân viên phụ trách đã có lịch tiêm khác cùng thời gian tại "
                        + "địa điểm khác (mã lịch " + bookedSchedule.getMaLichTiem() + ")"));

        mockMvc.perform(post("/api/v1/vaccination-schedules")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(otherVaccine.getMaVacXin(), doctor.getMaNhanVien(), NEXT_WEEK, 10,
                                "JUnitLich Trạm A")))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/v1/vaccination-schedules/{id}", emptySchedule.getMaLichTiem())
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), doctor.getMaNhanVien(), NEXT_WEEK, 20,
                                "JUnitLich Trạm B")))
                .andExpect(status().isConflict());
    }

    @Test
    void medicalStaffCreatesAndUpdatesSchedulesButOnlyAdminDeletes() throws Exception {
        mockMvc.perform(post("/api/v1/vaccination-schedules")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), null, NEXT_WEEK.plusDays(5), 10, "JUnitLich Trạm Y Tế")))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/v1/vaccination-schedules/{id}", emptySchedule.getMaLichTiem())
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), null, NEXT_WEEK.plusDays(1), 25, "JUnitLich Trạm B")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soLuongDuKien").value(25));

        mockMvc.perform(delete("/api/v1/vaccination-schedules/{id}", emptySchedule.getMaLichTiem())
                        .header("Authorization", doctorToken))
                .andExpect(status().isForbidden());

        String warehouseToken = bearer(warehouseStaff.getTaiKhoan());
        mockMvc.perform(post("/api/v1/vaccination-schedules")
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), null, NEXT_WEEK.plusDays(6), 10, "JUnitLich Trạm Kho")))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/vaccination-schedules/{id}", emptySchedule.getMaLichTiem())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), null, NEXT_WEEK.plusDays(1), 30, "JUnitLich Trạm B")))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateScheduleRespectsBookedSlots() throws Exception {
        Long id = bookedSchedule.getMaLichTiem();

        mockMvc.perform(put("/api/v1/vaccination-schedules/{id}", id)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), null, NEXT_WEEK, 1)))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/v1/vaccination-schedules/{id}", id)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(otherVaccine.getMaVacXin(), null, NEXT_WEEK, 10)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Lịch tiêm đã có người đăng ký, không thể đổi vắc xin"));
    }

    @Test
    void updateScheduleChangesFieldsAndRecordsUpdateTime() throws Exception {
        Long id = emptySchedule.getMaLichTiem();
        jdbcTemplate.update("update lich_tiem_chung set thoi_gian_cap_nhat = '2000-01-01' where ma_lich_tiem = ?", id);

        mockMvc.perform(put("/api/v1/vaccination-schedules/{id}", id)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(otherVaccine.getMaVacXin(), doctor.getMaNhanVien(), NEXT_WEEK.plusDays(5), 40)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenVacXin").value("JUnitLich Vaccine B"))
                .andExpect(jsonPath("$.soLuongDuKien").value(40));

        lichTiemChungRepository.flush();
        LocalDateTime thoiGianCapNhat = jdbcTemplate.queryForObject(
                "select thoi_gian_cap_nhat from lich_tiem_chung where ma_lich_tiem = ?", LocalDateTime.class, id);
        assertThat(thoiGianCapNhat).isAfter(LocalDateTime.of(2000, 1, 2, 0, 0));
    }

    @Test
    void pastScheduleCannotBeUpdatedOrDeleted() throws Exception {
        mockMvc.perform(put("/api/v1/vaccination-schedules/{id}", pastSchedule.getMaLichTiem())
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleJson(vaccine.getMaVacXin(), null, NEXT_WEEK, 10)))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/v1/vaccination-schedules/{id}", pastSchedule.getMaLichTiem())
                        .header("Authorization", adminToken))
                .andExpect(status().isConflict());
    }

    @Test
    void scheduleWithRegistrationsCannotBeDeleted() throws Exception {
        mockMvc.perform(delete("/api/v1/vaccination-schedules/{id}", bookedSchedule.getMaLichTiem())
                        .header("Authorization", adminToken))
                .andExpect(status().isConflict());
    }

    @Test
    void deletedScheduleIsHiddenAndNoLongerBlocksVaccineDeletion() throws Exception {
        LichTiemChung onlySchedule = createSchedule(otherVaccine, NEXT_WEEK, "JUnitLich Trạm D", 10);
        mockMvc.perform(delete("/api/v1/vaccines/{id}", otherVaccine.getMaVacXin()).header("Authorization", adminToken))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/v1/vaccination-schedules/{id}", onlySchedule.getMaLichTiem())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/vaccination-schedules/{id}", onlySchedule.getMaLichTiem()))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/v1/vaccines/{id}", otherVaccine.getMaVacXin()).header("Authorization", adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void medicalStaffSeesRegistrationsOfSchedule() throws Exception {
        mockMvc.perform(get("/api/v1/vaccination-schedules/{id}/registrations", bookedSchedule.getMaLichTiem())
                        .header("Authorization", doctorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].hoTen").value("Khách Đăng Ký Lịch"))
                .andExpect(jsonPath("$.content[0].soDienThoai").value("0999000888"))
                .andExpect(jsonPath("$.content[0].nguoiGiamHo").value("Cha Kiểm Thử"));

        mockMvc.perform(get("/api/v1/vaccination-schedules/{id}/registrations", bookedSchedule.getMaLichTiem())
                        .param("trangThai", "DA_HUY")
                        .header("Authorization", doctorToken))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void registrationsOfScheduleRequireMedicalStaffOrAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/vaccination-schedules/{id}/registrations", bookedSchedule.getMaLichTiem()))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/vaccination-schedules/{id}/registrations", bookedSchedule.getMaLichTiem())
                        .header("Authorization", bearer(warehouseStaff.getTaiKhoan())))
                .andExpect(status().isForbidden());
    }

    @Test
    void medicalStaffListShowsOnlyActiveMedicalStaff() throws Exception {
        NhanVien locked = createStaff("junit_lich_bs_khoa", RoleNames.NV_Y_TE, "Bác Sĩ Bị Khóa", "079099993004");
        locked.getTaiKhoan().setTrangThai(TrangThaiTaiKhoan.BI_KHOA);
        taiKhoanRepository.save(locked.getTaiKhoan());

        mockMvc.perform(get("/api/v1/vaccination-schedules/lookups/medical-staff").header("Authorization", doctorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].hoTen").value(hasItem("Bác Sĩ Kiểm Thử")))
                .andExpect(jsonPath("$[*].hoTen").value(not(hasItem("Bác Sĩ Bị Khóa"))))
                .andExpect(jsonPath("$[*].hoTen").value(not(hasItem("Kho Kiểm Thử"))))
                .andExpect(jsonPath("$[*].hoTen").value(not(hasItem("Admin Kiểm Thử"))))
                .andExpect(jsonPath("$[0].cmnd").doesNotExist());

        mockMvc.perform(get("/api/v1/vaccination-schedules/lookups/medical-staff").header("Authorization", adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/vaccination-schedules/lookups/medical-staff"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/vaccination-schedules/lookups/medical-staff")
                        .header("Authorization", bearer(warehouseStaff.getTaiKhoan())))
                .andExpect(status().isForbidden());
    }

    private VacXin createVaccine(String ten, String doTuoi) {
        return vacXinRepository.save(VacXin.builder()
                .tenVacXin(ten)
                .phongTriBenh("Bệnh kiểm thử")
                .doTuoiTiemChung(doTuoi)
                .giaBan(new BigDecimal("500000"))
                .build());
    }

    private NhanVien createStaff(String username, String roleName, String hoTen, String cmnd) {
        TaiKhoan taiKhoan = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(roleName).orElseThrow())
                .tenDangNhap(username)
                .matKhau("not-used")
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
        return nhanVienRepository.save(NhanVien.builder().taiKhoan(taiKhoan).hoTen(hoTen).cmnd(cmnd).build());
    }

    private LichTiemChung createSchedule(VacXin vacXin, LocalDateTime thoiGian, String diaDiem, int soLuong) {
        return lichTiemChungRepository.save(LichTiemChung.builder()
                .vacXin(vacXin)
                .nhanVien(doctor)
                .thoiGianTiem(thoiGian)
                .diaDiem(diaDiem)
                .soLuongDuKien(soLuong)
                .build());
    }

    private void register(NguoiDung nguoiDung, LichTiemChung lich, TrangThaiDangKy trangThai) {
        dangKyTiemRepository.save(DangKyTiem.builder()
                .nguoiDung(nguoiDung)
                .lichTiem(lich)
                .vacXin(lich.getVacXin())
                .ngayDangKy(LocalDateTime.now())
                .soLuong(1)
                .trangThai(trangThai)
                .build());
    }

    private String bearer(TaiKhoan taiKhoan) {
        return "Bearer " + jwtService.generateAccessToken(taiKhoan);
    }

    private static String scheduleJson(Long maVacXin, Long maNhanVien, LocalDateTime thoiGian, int soLuong) {
        return scheduleJson(maVacXin, maNhanVien, thoiGian, soLuong, "JUnitLich Trạm Mới");
    }

    private static String scheduleJson(Long maVacXin, Long maNhanVien, LocalDateTime thoiGian, int soLuong,
                                       String diaDiem) {
        return """
                {
                  "maVacXin": %d,
                  "maNhanVien": %s,
                  "thoiGianTiem": "%s",
                  "diaDiem": "%s",
                  "soLuongDuKien": %d
                }
                """.formatted(maVacXin, maNhanVien == null ? "null" : maNhanVien.toString(), thoiGian, diaDiem, soLuong);
    }
}
