package vaccinationmanagement.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EpidemicControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VacXinRepository vacXinRepository;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private NhanVienRepository nhanVienRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private JwtService jwtService;

    private VacXin vaccine;
    private VacXin otherVaccine;
    private String doctorToken;
    private String supportToken;
    private String customerToken;

    @BeforeEach
    void setUp() {
        vaccine = createVaccine("JUnitDB Vaccine Cúm");
        otherVaccine = createVaccine("JUnitDB Vaccine Sởi");
        doctorToken = bearer(staff("junit_db_bs", RoleNames.NV_Y_TE, "079099990101").getTaiKhoan());
        supportToken = bearer(staff("junit_db_hotro", RoleNames.NV_HO_TRO, "079099990102").getTaiKhoan());
        customerToken = bearer(account("junit_db_khach", RoleNames.NGUOI_DUNG));
    }

    @Test
    void doctorRecordsEpidemicAndPublicSeesIt() throws Exception {
        Long id = createEpidemic(vaccine.getMaVacXin(), "  JUnitDB Quận 7, TP.HCM  ", "  JUnitDB Cúm A  ",
                LocalDate.now().minusDays(2), 120);

        mockMvc.perform(get("/api/v1/epidemics/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diaChi").value("JUnitDB Quận 7, TP.HCM"))
                .andExpect(jsonPath("$.loaiBenhDich").value("JUnitDB Cúm A"))
                .andExpect(jsonPath("$.tenVacXinPhong").value("JUnitDB Vaccine Cúm"))
                .andExpect(jsonPath("$.soNguoiBiNhiem").value(120));

        mockMvc.perform(post("/api/v1/epidemics")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(epidemicJson(null, "JUnitDB Hà Nội", "JUnitDB Sốt xuất huyết",
                                LocalDate.now().minusDays(1), null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maVacXinPhong").doesNotExist());
    }

    @Test
    void createValidatesInputAndRoles() throws Exception {
        mockMvc.perform(post("/api/v1/epidemics")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(epidemicJson(null, "JUnitDB Huế", "JUnitDB Lao", LocalDate.now().plusDays(1), 1)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/epidemics")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(epidemicJson(null, " ", "JUnitDB Lao", LocalDate.now(), 1)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/epidemics")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(epidemicJson(null, "JUnitDB Huế", "JUnitDB Lao", LocalDate.now(), -1)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/epidemics")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(epidemicJson(-1L, "JUnitDB Huế", "JUnitDB Lao", LocalDate.now(), 1)))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/epidemics")
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(epidemicJson(null, "JUnitDB Huế", "JUnitDB Lao", LocalDate.now(), 1)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/epidemics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(epidemicJson(null, "JUnitDB Huế", "JUnitDB Lao", LocalDate.now(), 1)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void publicFiltersByAreaDiseaseVaccineAndDate() throws Exception {
        createEpidemic(vaccine.getMaVacXin(), "JUnitDB Quận 1, TP.HCM", "JUnitDB Cúm A", LocalDate.now().minusDays(30), 50);
        createEpidemic(otherVaccine.getMaVacXin(), "JUnitDB Quận 3, TP.HCM", "JUnitDB Sởi", LocalDate.now().minusDays(5), 300);
        createEpidemic(vaccine.getMaVacXin(), "JUnitDB Đống Đa, Hà Nội", "JUnitDB Cúm B", LocalDate.now().minusDays(1), 10);

        mockMvc.perform(get("/api/v1/epidemics").param("keyword", "junitdb"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(3)))
                .andExpect(jsonPath("$.content[0].loaiBenhDich").value("JUnitDB Cúm B"));
        mockMvc.perform(get("/api/v1/epidemics").param("keyword", "junitdb").param("diaChi", "tp.hcm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
        mockMvc.perform(get("/api/v1/epidemics").param("keyword", "junitdb").param("loaiBenhDich", "cúm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
        mockMvc.perform(get("/api/v1/epidemics").param("maVacXinPhong", otherVaccine.getMaVacXin().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].loaiBenhDich").value("JUnitDB Sởi"));
        mockMvc.perform(get("/api/v1/epidemics")
                        .param("keyword", "junitdb")
                        .param("tuNgay", LocalDate.now().minusDays(7).toString())
                        .param("denNgay", LocalDate.now().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
        mockMvc.perform(get("/api/v1/epidemics").param("keyword", "junitdb").param("sort", "soNguoiBiNhiem,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].soNguoiBiNhiem").value(300));
        mockMvc.perform(get("/api/v1/epidemics").param("tuNgay", "2026-12-10").param("denNgay", "2026-12-01"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/epidemics").param("sort", "diaChi"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void doctorUpdatesAndSoftDeletesEpidemic() throws Exception {
        Long id = createEpidemic(vaccine.getMaVacXin(), "JUnitDB Cần Thơ", "JUnitDB Tay chân miệng",
                LocalDate.now().minusDays(3), 40);
        vaccine.setThoiGianXoa(LocalDateTime.now());
        vacXinRepository.flush();

        mockMvc.perform(put("/api/v1/epidemics/{id}", id)
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(epidemicJson(vaccine.getMaVacXin(), "JUnitDB Cần Thơ", "JUnitDB Tay chân miệng",
                                LocalDate.now().minusDays(3), 65)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soNguoiBiNhiem").value(65))
                .andExpect(jsonPath("$.tenVacXinPhong").value("JUnitDB Vaccine Cúm"));
        mockMvc.perform(put("/api/v1/epidemics/{id}", id)
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(epidemicJson(otherVaccine.getMaVacXin(), "JUnitDB Cần Thơ", "JUnitDB Tay chân miệng",
                                LocalDate.now().minusDays(3), 65)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenVacXinPhong").value("JUnitDB Vaccine Sởi"));
        mockMvc.perform(put("/api/v1/epidemics/{id}", id)
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(epidemicJson(null, "JUnitDB Cần Thơ", "JUnitDB Tay chân miệng",
                                LocalDate.now().minusDays(3), 65)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maVacXinPhong").doesNotExist());

        mockMvc.perform(delete("/api/v1/epidemics/{id}", id).header("Authorization", customerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/epidemics/{id}", id).header("Authorization", doctorToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/epidemics/{id}", id))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/epidemics").param("keyword", "junitdb cần thơ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    private Long createEpidemic(Long maVacXin, String diaChi, String loaiBenh, LocalDate ngay, Integer soNguoi)
            throws Exception {
        String body = mockMvc.perform(post("/api/v1/epidemics")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(epidemicJson(maVacXin, diaChi, loaiBenh, ngay, soNguoi)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.maDichBenh")).longValue();
    }

    private VacXin createVaccine(String ten) {
        return vacXinRepository.save(VacXin.builder().tenVacXin(ten).giaBan(new BigDecimal("200000")).build());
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

    private static String epidemicJson(Long maVacXin, String diaChi, String loaiBenh, LocalDate ngay, Integer soNguoi) {
        return """
                {"maVacXinPhong": %s, "thoiDiemKhaoSat": "%s", "diaChi": "%s", "loaiBenhDich": "%s",
                 "soNguoiBiNhiem": %s, "duongLayNhiem": "Hô hấp", "tacHaiSucKhoe": "Sốt cao", "ghiChu": " "}
                """.formatted(maVacXin, ngay, diaChi, loaiBenh, soNguoi);
    }
}
