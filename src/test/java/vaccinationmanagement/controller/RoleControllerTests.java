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
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VaiTro;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RoleControllerTests {

    private static final String CUSTOM_ROLE = "JUNIT_KE_TOAN";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private JwtService jwtService;

    private String adminToken;

    @BeforeEach
    void setUp() {
        adminToken = "Bearer " + jwtService.generateAccessToken(createAccount("junit_role_admin", RoleNames.ADMIN));
    }

    @Test
    void nonAdminCannotAccessRoleManagement() throws Exception {
        String staffToken = "Bearer " + jwtService.generateAccessToken(
                createAccount("junit_role_staff", RoleNames.NV_KHO));

        mockMvc.perform(get("/api/v1/roles").header("Authorization", staffToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void getAllRolesContainsSystemRoles() throws Exception {
        mockMvc.perform(get("/api/v1/roles").header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].tenVaiTro")
                        .value(hasItems(RoleNames.ADMIN, RoleNames.NV_Y_TE, RoleNames.NV_KHO,
                                RoleNames.NV_TAI_CHINH, RoleNames.NV_HO_TRO, RoleNames.NGUOI_DUNG)));
    }

    @Test
    void createRoleThenDuplicateNameReturnsConflict() throws Exception {
        mockMvc.perform(post("/api/v1/roles")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleJson(CUSTOM_ROLE, "Kế toán")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maVaiTro").isNumber())
                .andExpect(jsonPath("$.tenVaiTro").value(CUSTOM_ROLE))
                .andExpect(jsonPath("$.moTa").value("Kế toán"));

        mockMvc.perform(post("/api/v1/roles")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleJson(CUSTOM_ROLE, null)))
                .andExpect(status().isConflict());
    }

    @Test
    void createRoleWithInvalidNameReturnsFieldError() throws Exception {
        mockMvc.perform(post("/api/v1/roles")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleJson("kế toán", null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tenVaiTro").exists());
    }

    @Test
    void systemRoleCanUpdateDescriptionButNotName() throws Exception {
        Long adminRoleId = roleId(RoleNames.ADMIN);

        mockMvc.perform(put("/api/v1/roles/{id}", adminRoleId)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleJson(RoleNames.ADMIN, "Quản trị viên")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moTa").value("Quản trị viên"));

        mockMvc.perform(put("/api/v1/roles/{id}", adminRoleId)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleJson("SUPER_ADMIN", null)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void customRoleCanBeRenamedAndDeleted() throws Exception {
        Long customRoleId = createCustomRole();

        mockMvc.perform(put("/api/v1/roles/{id}", customRoleId)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleJson("JUNIT_THU_NGAN", "Thu ngân")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenVaiTro").value("JUNIT_THU_NGAN"));

        mockMvc.perform(delete("/api/v1/roles/{id}", customRoleId).header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/roles/{id}", customRoleId).header("Authorization", adminToken))
                .andExpect(status().isNotFound());
        assertThat(vaiTroRepository.findById(customRoleId)).get().matches(VaiTro::daXoa);
    }

    @Test
    void softDeletedRoleIsHiddenAndKeepsItsName() throws Exception {
        Long customRoleId = createCustomRole();
        mockMvc.perform(delete("/api/v1/roles/{id}", customRoleId).header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/roles").header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.tenVaiTro == '%s')]".formatted(CUSTOM_ROLE)).isEmpty());

        mockMvc.perform(post("/api/v1/roles")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleJson(CUSTOM_ROLE, null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Tên vai trò trùng với một vai trò đã bị xóa"));
    }

    @Test
    void softDeletedRoleCannotBeAssignedToAccount() throws Exception {
        Long customRoleId = createCustomRole();
        TaiKhoan account = createAccount("junit_role_target", RoleNames.NV_Y_TE);
        mockMvc.perform(delete("/api/v1/roles/{id}", customRoleId).header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(patch("/api/v1/accounts/{id}/role", account.getMaTaiKhoan())
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maVaiTro": %d}
                                """.formatted(customRoleId)))
                .andExpect(status().isNotFound());
    }

    @Test
    void systemRoleCannotBeDeleted() throws Exception {
        mockMvc.perform(delete("/api/v1/roles/{id}", roleId(RoleNames.NV_Y_TE)).header("Authorization", adminToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void roleAssignedToAccountCannotBeDeleted() throws Exception {
        Long customRoleId = createCustomRole();
        createAccount("junit_role_user", CUSTOM_ROLE);

        mockMvc.perform(delete("/api/v1/roles/{id}", customRoleId).header("Authorization", adminToken))
                .andExpect(status().isConflict());
    }

    private Long createCustomRole() throws Exception {
        String body = mockMvc.perform(post("/api/v1/roles")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleJson(CUSTOM_ROLE, null)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.maVaiTro")).longValue();
    }

    private Long roleId(String roleName) {
        return vaiTroRepository.findByTenVaiTro(roleName).map(VaiTro::getMaVaiTro).orElseThrow();
    }

    private TaiKhoan createAccount(String username, String roleName) {
        return taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(roleName).orElseThrow())
                .tenDangNhap(username)
                .matKhau("not-used")
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
    }

    private static String roleJson(String tenVaiTro, String moTa) {
        return moTa == null
                ? """
                  {"tenVaiTro": "%s"}
                  """.formatted(tenVaiTro)
                : """
                  {"tenVaiTro": "%s", "moTa": "%s"}
                  """.formatted(tenVaiTro, moTa);
    }
}
