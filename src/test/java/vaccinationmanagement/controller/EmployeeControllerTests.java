package vaccinationmanagement.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.NhanVienRepository;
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
class EmployeeControllerTests {

    private static final String PASSWORD = "secret123";
    private static final String WAREHOUSE_CMND = "079099990001";
    private static final String ADMIN_CMND = "079099990002";
    private static final String NEW_CMND = "001099990004";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private NhanVienRepository nhanVienRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private NhanVien warehouseEmployee;
    private NhanVien adminEmployee;
    private String adminToken;

    @BeforeEach
    void setUp() {
        warehouseEmployee = createEmployee("junit_emp_kho", RoleNames.NV_KHO, "Trịnh Văn Kho", WAREHOUSE_CMND);
        adminEmployee = createEmployee("junit_emp_admin", RoleNames.ADMIN, "Quản Trị Kiểm Thử", ADMIN_CMND);
        adminToken = bearer(adminEmployee.getTaiKhoan());
    }

    @Test
    void nonAdminCannotManageEmployees() throws Exception {
        mockMvc.perform(get("/api/v1/employees").header("Authorization", bearer(warehouseEmployee.getTaiKhoan())))
                .andExpect(status().isForbidden());
    }

    @Test
    void createEmployeeCreatesAccountWithRoleThatCanLogIn() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson("junit_emp_new", "Junit_Emp_New@example.com", roleId(RoleNames.NV_TAI_CHINH), NEW_CMND)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maNhanVien").isNumber())
                .andExpect(jsonPath("$.maTaiKhoan").isNumber())
                .andExpect(jsonPath("$.tenDangNhap").value("junit_emp_new"))
                .andExpect(jsonPath("$.email").value("junit_emp_new@example.com"))
                .andExpect(jsonPath("$.tenVaiTro").value(RoleNames.NV_TAI_CHINH))
                .andExpect(jsonPath("$.trangThai").value("HOAT_DONG"))
                .andExpect(jsonPath("$.hoTen").value("Đặng Thu Ngân"))
                .andExpect(jsonPath("$.cmnd").value(NEW_CMND))
                .andExpect(jsonPath("$.matKhau").doesNotExist());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenDangNhap": "junit_emp_new", "matKhau": "%s"}
                                """.formatted(PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taiKhoan.tenVaiTro").value(RoleNames.NV_TAI_CHINH));
    }

    @Test
    void createEmployeeWithCustomerRoleReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson("junit_emp_new", null, roleId(RoleNames.NGUOI_DUNG), NEW_CMND)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createEmployeeWithUnknownRoleReturnsNotFound() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson("junit_emp_new", null, Long.MAX_VALUE, NEW_CMND)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createEmployeeWithTakenUsernameEmailOrCmndReturnsConflict() throws Exception {
        Long roleId = roleId(RoleNames.NV_Y_TE);

        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson("junit_emp_kho", null, roleId, NEW_CMND)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Tên đăng nhập đã tồn tại"));

        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson("junit_emp_new", "junit_emp_kho@example.com", roleId, NEW_CMND)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email đã được sử dụng"));

        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson("junit_emp_new", null, roleId, WAREHOUSE_CMND)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("CMND/CCCD đã được sử dụng"));
    }

    @Test
    void createEmployeeWithMissingFieldsReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cmnd\": \"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tenDangNhap").exists())
                .andExpect(jsonPath("$.errors.matKhau").exists())
                .andExpect(jsonPath("$.errors.maVaiTro").exists())
                .andExpect(jsonPath("$.errors.hoTen").exists())
                .andExpect(jsonPath("$.errors.cmnd").exists())
                .andExpect(jsonPath("$.errors.diaChi").exists());
    }

    @Test
    void searchEmployeesFiltersByKeywordAndRole() throws Exception {
        mockMvc.perform(get("/api/v1/employees")
                        .param("keyword", "junit_emp")
                        .param("vaiTro", "nv_kho")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].hoTen").value("Trịnh Văn Kho"))
                .andExpect(jsonPath("$.content[0].tenVaiTro").value(RoleNames.NV_KHO));

        mockMvc.perform(get("/api/v1/employees")
                        .param("keyword", WAREHOUSE_CMND)
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getEmployeeByIdWithUnknownIdReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/employees/{id}", Long.MAX_VALUE).header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateEmployeeChangesProfileAndRecordsUpdateTime() throws Exception {
        Long id = warehouseEmployee.getMaNhanVien();
        jdbcTemplate.update("update nhan_vien set thoi_gian_cap_nhat = '2000-01-01' where ma_nhan_vien = ?", id);

        mockMvc.perform(put("/api/v1/employees/{id}", id)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("Trịnh Văn Kho Mới", WAREHOUSE_CMND)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hoTen").value("Trịnh Văn Kho Mới"))
                .andExpect(jsonPath("$.diaChi").value("Gò Vấp, TP.HCM"));

        nhanVienRepository.flush();
        LocalDateTime thoiGianCapNhat = jdbcTemplate.queryForObject(
                "select thoi_gian_cap_nhat from nhan_vien where ma_nhan_vien = ?", LocalDateTime.class, id);
        assertThat(thoiGianCapNhat).isAfter(LocalDateTime.of(2000, 1, 2, 0, 0));
    }

    @Test
    void updateEmployeeWithAnotherEmployeesCmndReturnsConflict() throws Exception {
        mockMvc.perform(put("/api/v1/employees/{id}", warehouseEmployee.getMaNhanVien())
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("Trịnh Văn Kho", ADMIN_CMND)))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteEmployeeSoftDeletesEmployeeAndAccount() throws Exception {
        mockMvc.perform(delete("/api/v1/employees/{id}", warehouseEmployee.getMaNhanVien())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/employees/{id}", warehouseEmployee.getMaNhanVien())
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenDangNhap": "junit_emp_kho", "matKhau": "%s"}
                                """.formatted(PASSWORD)))
                .andExpect(status().isUnauthorized());
        assertThat(nhanVienRepository.findById(warehouseEmployee.getMaNhanVien())).get().matches(NhanVien::daXoa);
        assertThat(taiKhoanRepository.findById(warehouseEmployee.getTaiKhoan().getMaTaiKhoan()))
                .get().matches(TaiKhoan::daXoa);
    }

    @Test
    void adminCannotDeleteOwnEmployeeProfile() throws Exception {
        mockMvc.perform(delete("/api/v1/employees/{id}", adminEmployee.getMaNhanVien())
                        .header("Authorization", adminToken))
                .andExpect(status().isBadRequest());
    }

    private NhanVien createEmployee(String username, String roleName, String hoTen, String cmnd) {
        TaiKhoan taiKhoan = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(roleName).orElseThrow())
                .tenDangNhap(username)
                .email(username + "@example.com")
                .matKhau(passwordEncoder.encode(PASSWORD))
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
        return nhanVienRepository.save(NhanVien.builder()
                .taiKhoan(taiKhoan)
                .hoTen(hoTen)
                .cmnd(cmnd)
                .diaChi("TP.HCM")
                .build());
    }

    private Long roleId(String roleName) {
        return vaiTroRepository.findByTenVaiTro(roleName).orElseThrow().getMaVaiTro();
    }

    private String bearer(TaiKhoan taiKhoan) {
        return "Bearer " + jwtService.generateAccessToken(taiKhoan);
    }

    private static String createJson(String username, String email, Long maVaiTro, String cmnd) {
        return """
                {
                  "tenDangNhap": "%s",
                  "matKhau": "%s",
                  "email": %s,
                  "maVaiTro": %d,
                  "hoTen": "Đặng Thu Ngân",
                  "cmnd": "%s",
                  "diaChi": "Q.1, TP.HCM",
                  "moTa": "Thu ngân ca sáng"
                }
                """.formatted(username, PASSWORD, email == null ? "null" : "\"" + email + "\"", maVaiTro, cmnd);
    }

    private static String updateJson(String hoTen, String cmnd) {
        return """
                {"hoTen": "%s", "cmnd": "%s", "diaChi": "Gò Vấp, TP.HCM", "moTa": "Chuyển sang kho 2"}
                """.formatted(hoTen, cmnd);
    }
}
