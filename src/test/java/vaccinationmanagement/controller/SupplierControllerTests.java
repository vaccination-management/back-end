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
import vaccinationmanagement.entity.NhaCungCap;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.NhaCungCapRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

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
class SupplierControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NhaCungCapRepository nhaCungCapRepository;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private NhaCungCap supplier;
    private String financeToken;
    private String warehouseToken;

    @BeforeEach
    void setUp() {
        supplier = nhaCungCapRepository.save(NhaCungCap.builder()
                .tenNhaCungCap("JUnitNCC Dược Phẩm Một")
                .soDienThoai("02899990001")
                .email("junitncc1@example.com")
                .diaChi("Q.1, TP.HCM")
                .build());
        financeToken = bearer("junit_ncc_tc", RoleNames.NV_TAI_CHINH);
        warehouseToken = bearer("junit_ncc_kho", RoleNames.NV_KHO);
    }

    @Test
    void searchSuppliersByKeyword() throws Exception {
        mockMvc.perform(get("/api/v1/suppliers")
                        .param("keyword", "junitncc")
                        .header("Authorization", warehouseToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].tenNhaCungCap").value("JUnitNCC Dược Phẩm Một"));

        mockMvc.perform(get("/api/v1/suppliers")
                        .param("keyword", "02899990001")
                        .header("Authorization", financeToken))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void financeStaffCreatesSupplier() throws Exception {
        mockMvc.perform(post("/api/v1/suppliers")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(supplierJson("JUnitNCC Sinh Phẩm Hai", "JunitNCC2@Example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maNhaCungCap").isNumber())
                .andExpect(jsonPath("$.email").value("junitncc2@example.com"));
    }

    @Test
    void duplicateSupplierNameReturnsConflict() throws Exception {
        mockMvc.perform(post("/api/v1/suppliers")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(supplierJson("junitncc dược phẩm một", null)))
                .andExpect(status().isConflict());
    }

    @Test
    void createSupplierWithInvalidDataReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/suppliers")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenNhaCungCap\": \"\", \"soDienThoai\": \"123\", \"email\": \"abc\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tenNhaCungCap").exists())
                .andExpect(jsonPath("$.errors.soDienThoai").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void warehouseStaffCanViewButNotChangeSuppliers() throws Exception {
        mockMvc.perform(get("/api/v1/suppliers/{id}", supplier.getMaNhaCungCap())
                        .header("Authorization", warehouseToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/suppliers")
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(supplierJson("JUnitNCC Ba", null)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/suppliers")
                        .header("Authorization", bearer("junit_ncc_yte", RoleNames.NV_Y_TE)))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateSupplierRecordsUpdateTime() throws Exception {
        Long id = supplier.getMaNhaCungCap();
        jdbcTemplate.update("update nha_cung_cap set thoi_gian_cap_nhat = '2000-01-01' where ma_nha_cung_cap = ?", id);

        mockMvc.perform(put("/api/v1/suppliers/{id}", id)
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(supplierJson("JUnitNCC Dược Phẩm Một", "moi@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("moi@example.com"));

        nhaCungCapRepository.flush();
        LocalDateTime thoiGianCapNhat = jdbcTemplate.queryForObject(
                "select thoi_gian_cap_nhat from nha_cung_cap where ma_nha_cung_cap = ?", LocalDateTime.class, id);
        assertThat(thoiGianCapNhat).isAfter(LocalDateTime.of(2000, 1, 2, 0, 0));
    }

    @Test
    void deletedSupplierIsHidden() throws Exception {
        mockMvc.perform(delete("/api/v1/suppliers/{id}", supplier.getMaNhaCungCap())
                        .header("Authorization", financeToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/suppliers/{id}", supplier.getMaNhaCungCap())
                        .header("Authorization", financeToken))
                .andExpect(status().isNotFound());
        assertThat(nhaCungCapRepository.findById(supplier.getMaNhaCungCap())).get().matches(NhaCungCap::daXoa);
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

    private static String supplierJson(String ten, String email) {
        return """
                {"tenNhaCungCap": "%s", "soDienThoai": "02899990009", "email": %s, "diaChi": "Thủ Đức, TP.HCM"}
                """.formatted(ten, email == null ? "null" : "\"" + email + "\"");
    }
}
