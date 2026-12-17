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
import vaccinationmanagement.entity.KhoVacXin;
import vaccinationmanagement.entity.LichTiemChung;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.KhoVacXinRepository;
import vaccinationmanagement.repository.LichTiemChungRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class VaccineControllerTests {

    private static final String MARKER = "junitvax";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VacXinRepository vacXinRepository;

    @Autowired
    private KhoVacXinRepository khoVacXinRepository;

    @Autowired
    private LichTiemChungRepository lichTiemChungRepository;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private VacXin inStockVaccine;
    private VacXin outOfStockVaccine;
    private String financeToken;
    private String warehouseToken;

    @BeforeEach
    void setUp() {
        inStockVaccine = createVaccine("JUnitVax Alpha", "JUNIT-LIC-001", "Nhật Bản");
        outOfStockVaccine = createVaccine("JUnitVax Beta", "JUNIT-LIC-002", "Hàn Quốc");
        addLot(inStockVaccine, "JUNIT-LOT-A1", 30, LocalDate.now().plusYears(1));
        addLot(inStockVaccine, "JUNIT-LOT-A2", 50, LocalDate.now().minusDays(1));
        addLot(outOfStockVaccine, "JUNIT-LOT-B1", 0, LocalDate.now().plusYears(1));
        financeToken = bearer("junit_vax_finance", RoleNames.NV_TAI_CHINH);
        warehouseToken = bearer("junit_vax_warehouse", RoleNames.NV_KHO);
    }

    @Test
    void searchVaccinesIsPublicAndCountsOnlyUnexpiredStock() throws Exception {
        mockMvc.perform(get("/api/v1/vaccines").param("keyword", MARKER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].tenVacXin").value("JUnitVax Alpha"))
                .andExpect(jsonPath("$.content[0].soLuongTon").value(30))
                .andExpect(jsonPath("$.content[0].tinhTrang").value("CON_HANG"))
                .andExpect(jsonPath("$.content[1].tenVacXin").value("JUnitVax Beta"))
                .andExpect(jsonPath("$.content[1].soLuongTon").value(0))
                .andExpect(jsonPath("$.content[1].tinhTrang").value("HET_HANG"));
    }

    @Test
    void searchVaccinesFiltersByStockAndCountry() throws Exception {
        mockMvc.perform(get("/api/v1/vaccines").param("keyword", MARKER).param("conHang", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].tenVacXin").value("JUnitVax Alpha"));

        mockMvc.perform(get("/api/v1/vaccines").param("keyword", MARKER).param("conHang", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].tenVacXin").value("JUnitVax Beta"));

        mockMvc.perform(get("/api/v1/vaccines").param("keyword", MARKER).param("nuocSanXuat", "hàn"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].tenVacXin").value("JUnitVax Beta"));
    }

    @Test
    void searchVaccinesWithUnknownSortFieldReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/vaccines").param("sort", "soGiayPhep"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getVaccineByIdIsPublic() throws Exception {
        mockMvc.perform(get("/api/v1/vaccines/{id}", inStockVaccine.getMaVacXin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenVacXin").value("JUnitVax Alpha"))
                .andExpect(jsonPath("$.giaBan").value(500000.0))
                .andExpect(jsonPath("$.soLuongTon").value(30));
    }

    @Test
    void getVaccineByIdWithUnknownIdReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/vaccines/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    void financeStaffCreatesVaccineWithDefaultUnit() throws Exception {
        mockMvc.perform(post("/api/v1/vaccines")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vaccineJson("JUnitVax Gamma", "JUNIT-LIC-003", "750000")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maVacXin").isNumber())
                .andExpect(jsonPath("$.tenVacXin").value("JUnitVax Gamma"))
                .andExpect(jsonPath("$.donViTinh").value("Liều"))
                .andExpect(jsonPath("$.giaBan").value(750000))
                .andExpect(jsonPath("$.tinhTrang").value("HET_HANG"));
    }

    @Test
    void warehouseStaffCanCreateAndUpdateButNotDeleteVaccines() throws Exception {
        mockMvc.perform(post("/api/v1/vaccines")
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vaccineJson("JUnitVax Gamma", null, "750000")))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/v1/vaccines/{id}", outOfStockVaccine.getMaVacXin())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vaccineJson("JUnitVax Beta", "JUNIT-LIC-002", "450000")))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/vaccines/{id}", outOfStockVaccine.getMaVacXin())
                        .header("Authorization", warehouseToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void otherStaffAndAnonymousCannotWriteVaccines() throws Exception {
        mockMvc.perform(post("/api/v1/vaccines")
                        .header("Authorization", bearer("junit_vax_medical", RoleNames.NV_Y_TE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vaccineJson("JUnitVax Gamma", null, "750000")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/vaccines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vaccineJson("JUnitVax Gamma", null, "750000")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createVaccineWithInvalidDataReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/vaccines")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenVacXin\": \"\", \"giaBan\": -1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tenVacXin").exists())
                .andExpect(jsonPath("$.errors.giaBan").exists());
    }

    @Test
    void duplicateLicenseNumberReturnsConflict() throws Exception {
        mockMvc.perform(post("/api/v1/vaccines")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vaccineJson("JUnitVax Gamma", "JUNIT-LIC-001", "750000")))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/v1/vaccines/{id}", outOfStockVaccine.getMaVacXin())
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vaccineJson("JUnitVax Beta", "JUNIT-LIC-001", "420000")))
                .andExpect(status().isConflict());
    }

    @Test
    void updateVaccineChangesPriceAndRecordsUpdateTime() throws Exception {
        Long id = outOfStockVaccine.getMaVacXin();
        jdbcTemplate.update("update vac_xin set thoi_gian_cap_nhat = '2000-01-01' where ma_vac_xin = ?", id);

        mockMvc.perform(put("/api/v1/vaccines/{id}", id)
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vaccineJson("JUnitVax Beta", "JUNIT-LIC-002", "420000")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.giaBan").value(420000));

        vacXinRepository.flush();
        LocalDateTime thoiGianCapNhat = jdbcTemplate.queryForObject(
                "select thoi_gian_cap_nhat from vac_xin where ma_vac_xin = ?", LocalDateTime.class, id);
        assertThat(thoiGianCapNhat).isAfter(LocalDateTime.of(2000, 1, 2, 0, 0));
    }

    @Test
    void vaccineWithUsableStockCannotBeDeleted() throws Exception {
        mockMvc.perform(delete("/api/v1/vaccines/{id}", inStockVaccine.getMaVacXin())
                        .header("Authorization", financeToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Vắc xin còn tồn kho, không thể xóa"));
    }

    @Test
    void vaccineWithUpcomingScheduleCannotBeDeleted() throws Exception {
        lichTiemChungRepository.save(LichTiemChung.builder()
                .vacXin(outOfStockVaccine)
                .thoiGianTiem(LocalDateTime.now().plusDays(7))
                .diaDiem("Trạm y tế kiểm thử")
                .build());

        mockMvc.perform(delete("/api/v1/vaccines/{id}", outOfStockVaccine.getMaVacXin())
                        .header("Authorization", financeToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Vắc xin còn lịch tiêm sắp diễn ra, không thể xóa"));
    }

    @Test
    void deletedVaccineIsHiddenButKept() throws Exception {
        mockMvc.perform(delete("/api/v1/vaccines/{id}", outOfStockVaccine.getMaVacXin())
                        .header("Authorization", financeToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/vaccines/{id}", outOfStockVaccine.getMaVacXin()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/vaccines").param("keyword", MARKER))
                .andExpect(jsonPath("$.totalElements").value(1));
        assertThat(vacXinRepository.findById(outOfStockVaccine.getMaVacXin())).get().matches(VacXin::daXoa);
    }

    private VacXin createVaccine(String ten, String soGiayPhep, String nuocSanXuat) {
        return vacXinRepository.save(VacXin.builder()
                .tenVacXin(ten)
                .loaiVacXin("Vắc xin kiểm thử")
                .phongTriBenh("Bệnh kiểm thử")
                .soGiayPhep(soGiayPhep)
                .nuocSanXuat(nuocSanXuat)
                .doTuoiTiemChung("Mọi lứa tuổi")
                .giaBan(new BigDecimal("500000"))
                .donViTinh("Liều")
                .build());
    }

    private void addLot(VacXin vacXin, String soLo, int soLuong, LocalDate hanSuDung) {
        khoVacXinRepository.save(KhoVacXin.builder()
                .vacXin(vacXin)
                .soLo(soLo)
                .ngayNhan(LocalDate.now().minusMonths(1))
                .hanSuDung(hanSuDung)
                .soLuongTon(soLuong)
                .build());
    }

    private String bearer(String username, String roleName) {
        TaiKhoan taiKhoan = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(roleName).orElseThrow())
                .tenDangNhap(username)
                .matKhau("not-used")
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
        return "Bearer " + jwtService.generateAccessToken(taiKhoan);
    }

    private static String vaccineJson(String ten, String soGiayPhep, String giaBan) {
        return """
                {
                  "tenVacXin": "%s",
                  "loaiVacXin": "Vắc xin kiểm thử",
                  "phongTriBenh": "Bệnh kiểm thử",
                  "soGiayPhep": %s,
                  "nuocSanXuat": "Việt Nam",
                  "hamLuong": "0,5 ml/liều",
                  "dieuKienBaoQuan": "2°C - 8°C",
                  "doTuoiTiemChung": "Từ 2 tháng tuổi",
                  "giaBan": %s
                }
                """.formatted(ten, soGiayPhep == null ? "null" : "\"" + soGiayPhep + "\"", giaBan);
    }
}
