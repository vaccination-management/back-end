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
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.KhoVacXinRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InventoryLotControllerTests {

    private static final String MARKER = "junitlot";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VacXinRepository vacXinRepository;

    @Autowired
    private KhoVacXinRepository khoVacXinRepository;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private VacXin vaccine;
    private KhoVacXin fullLot;
    private KhoVacXin lowLot;
    private KhoVacXin emptyLot;
    private KhoVacXin expiredLot;
    private String warehouseToken;
    private String financeToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        vaccine = vacXinRepository.save(VacXin.builder()
                .tenVacXin("JUnitLot Vaccine")
                .nuocSanXuat("Cuba")
                .giaBan(new BigDecimal("300000"))
                .build());
        fullLot = createLot("JL-FULL", 200, LocalDate.now().plusYears(1));
        lowLot = createLot("JL-LOW", 3, LocalDate.now().plusDays(10));
        emptyLot = createLot("JL-EMPTY", 0, LocalDate.now().plusYears(1));
        expiredLot = createLot("JL-EXPIRED", 7, LocalDate.now().minusDays(2));
        warehouseToken = bearer("junit_lot_kho", RoleNames.NV_KHO);
        financeToken = bearer("junit_lot_tc", RoleNames.NV_TAI_CHINH);
        adminToken = bearer("junit_lot_admin", RoleNames.ADMIN);
    }

    @Test
    void searchInventoryLotsComputesStatusAndFiltersByIt() throws Exception {
        mockMvc.perform(get("/api/v1/inventory-lots")
                        .param("keyword", MARKER)
                        .header("Authorization", financeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.content[0].soLo").value("JL-EXPIRED"))
                .andExpect(jsonPath("$.content[0].tinhTrang").value("HET_HAN"))
                .andExpect(jsonPath("$.content[0].nuocSanXuat").value("Cuba"));

        mockMvc.perform(get("/api/v1/inventory-lots")
                        .param("maVacXin", vaccine.getMaVacXin().toString())
                        .param("tinhTrang", "HET_HANG")
                        .header("Authorization", warehouseToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].soLo").value("JL-EMPTY"));

        mockMvc.perform(get("/api/v1/inventory-lots")
                        .param("maVacXin", vaccine.getMaVacXin().toString())
                        .param("tinhTrang", "CON_HANG")
                        .header("Authorization", warehouseToken))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void lowStockAndExpiringEndpointsListMatchingLots() throws Exception {
        mockMvc.perform(get("/api/v1/inventory-lots/low-stock")
                        .param("threshold", "5")
                        .param("size", "100")
                        .header("Authorization", warehouseToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.soLo == 'JL-LOW')]").isNotEmpty())
                .andExpect(jsonPath("$.content[?(@.soLo == 'JL-EXPIRED')]").isEmpty())
                .andExpect(jsonPath("$.content[?(@.soLo == 'JL-EMPTY')]").isEmpty());

        mockMvc.perform(get("/api/v1/inventory-lots/expiring")
                        .param("days", "30")
                        .param("size", "100")
                        .header("Authorization", warehouseToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.soLo == 'JL-LOW')]").isNotEmpty())
                .andExpect(jsonPath("$.content[?(@.soLo == 'JL-FULL')]").isEmpty());

        mockMvc.perform(get("/api/v1/inventory-lots/low-stock")
                        .param("threshold", "0")
                        .header("Authorization", warehouseToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void financeStaffCannotUseWarehouseOnlyEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/inventory-lots/expiring").header("Authorization", financeToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/inventory-lots/{id}", fullLot.getMaLoKho())
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lotJson("JL-FULL", LocalDate.now().plusYears(2))))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateInventoryLotChangesExpiryAndRecordsUpdateTime() throws Exception {
        Long id = fullLot.getMaLoKho();
        jdbcTemplate.update("update kho_vac_xin set thoi_gian_cap_nhat = '2000-01-01' where ma_lo_kho = ?", id);
        LocalDate newExpiry = LocalDate.now().plusYears(2);

        mockMvc.perform(put("/api/v1/inventory-lots/{id}", id)
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lotJson("JL-FULL-2", newExpiry)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soLo").value("JL-FULL-2"))
                .andExpect(jsonPath("$.hanSuDung").value(newExpiry.toString()))
                .andExpect(jsonPath("$.soLuongTon").value(200));

        khoVacXinRepository.flush();
        LocalDateTime thoiGianCapNhat = jdbcTemplate.queryForObject(
                "select thoi_gian_cap_nhat from kho_vac_xin where ma_lo_kho = ?", LocalDateTime.class, id);
        assertThat(thoiGianCapNhat).isAfter(LocalDateTime.of(2000, 1, 2, 0, 0));
    }

    @Test
    void updateInventoryLotWithDuplicateLotNumberReturnsConflict() throws Exception {
        mockMvc.perform(put("/api/v1/inventory-lots/{id}", fullLot.getMaLoKho())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lotJson("JL-LOW", LocalDate.now().plusYears(1))))
                .andExpect(status().isConflict());
    }

    @Test
    void onlyEmptyLotsCanBeDeletedByAdmin() throws Exception {
        mockMvc.perform(delete("/api/v1/inventory-lots/{id}", emptyLot.getMaLoKho())
                        .header("Authorization", warehouseToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/inventory-lots/{id}", fullLot.getMaLoKho())
                        .header("Authorization", adminToken))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/v1/inventory-lots/{id}", emptyLot.getMaLoKho())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/inventory-lots/{id}", emptyLot.getMaLoKho())
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
        assertThat(khoVacXinRepository.findById(emptyLot.getMaLoKho())).get().matches(KhoVacXin::daXoa);
    }

    private KhoVacXin createLot(String soLo, int soLuong, LocalDate hanSuDung) {
        return khoVacXinRepository.save(KhoVacXin.builder()
                .vacXin(vaccine)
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

    private static String lotJson(String soLo, LocalDate hanSuDung) {
        return """
                {"soLo": "%s", "ngayNhan": "%s", "hanSuDung": "%s"}
                """.formatted(soLo, LocalDate.now().minusMonths(1), hanSuDung);
    }
}
