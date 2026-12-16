package vaccinationmanagement.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AccountControllerTests {

    private static final String PASSWORD = "secret123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private NhanVienRepository nhanVienRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private TaiKhoan admin;
    private TaiKhoan customer;
    private TaiKhoan staff;
    private String adminToken;

    @BeforeEach
    void setUp() {
        admin = createAccount("junit_acc_admin", RoleNames.ADMIN);
        customer = createAccount("junit_acc_customer", RoleNames.NGUOI_DUNG);
        staff = createAccount("junit_acc_staff", RoleNames.NHAN_VIEN);
        nguoiDungRepository.save(NguoiDung.builder()
                .taiKhoan(customer)
                .hoTen("Khách Hàng Tìm Kiếm")
                .soDienThoai("0999000333")
                .build());
        nhanVienRepository.save(NhanVien.builder()
                .taiKhoan(staff)
                .hoTen("Nhân Viên Kiểm Thử")
                .cmnd("079099999901")
                .build());
        adminToken = jwtService.generateAccessToken(admin);
    }

    @Test
    void nonAdminCannotAccessAccountManagement() throws Exception {
        mockMvc.perform(get("/api/v1/accounts").header("Authorization", bearer(staff)))
                .andExpect(status().isForbidden());
    }

    @Test
    void searchAccountsFiltersByKeywordAndRole() throws Exception {
        mockMvc.perform(get("/api/v1/accounts")
                        .param("keyword", "junit_acc")
                        .param("vaiTro", RoleNames.NGUOI_DUNG)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].tenDangNhap").value("junit_acc_customer"))
                .andExpect(jsonPath("$.content[0].hoTen").value("Khách Hàng Tìm Kiếm"))
                .andExpect(jsonPath("$.content[0].soDienThoai").value("0999000333"));
    }

    @Test
    void searchAccountsMatchesFullNameAndPhoneNumber() throws Exception {
        mockMvc.perform(get("/api/v1/accounts")
                        .param("keyword", "nhân viên kiểm thử")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].cmnd").value("079099999901"));

        mockMvc.perform(get("/api/v1/accounts")
                        .param("keyword", "0999000333")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].tenDangNhap").value("junit_acc_customer"));
    }

    @Test
    void searchAccountsWithUnknownSortFieldReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/accounts")
                        .param("sort", "matKhau,asc")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchAccountsWithInvalidStatusReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/accounts")
                        .param("trangThai", "KHONG_CO")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Tham số 'trangThai' không hợp lệ"));
    }

    @Test
    void getAccountByIdReturnsStaffProfile() throws Exception {
        mockMvc.perform(get("/api/v1/accounts/{id}", staff.getMaTaiKhoan())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenVaiTro").value(RoleNames.NHAN_VIEN))
                .andExpect(jsonPath("$.hoTen").value("Nhân Viên Kiểm Thử"))
                .andExpect(jsonPath("$.maNhanVien").isNumber())
                .andExpect(jsonPath("$.matKhau").doesNotExist());
    }

    @Test
    void getAccountByIdWithUnknownIdReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/accounts/{id}", Long.MAX_VALUE)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void lockingAccountRevokesSessionsAndBlocksLogin() throws Exception {
        String loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("junit_acc_customer")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String refreshToken = JsonPath.read(loginResponse, "$.refreshToken");

        mockMvc.perform(patch("/api/v1/accounts/{id}/status", customer.getMaTaiKhoan())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"trangThai": "BI_KHOA"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("BI_KHOA"));

        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken": "%s"}
                                """.formatted(refreshToken)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("junit_acc_customer")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCannotLockOwnAccount() throws Exception {
        mockMvc.perform(patch("/api/v1/accounts/{id}/status", admin.getMaTaiKhoan())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"trangThai": "BI_KHOA"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateAccountStatusWithoutStatusReturnsFieldError() throws Exception {
        mockMvc.perform(patch("/api/v1/accounts/{id}/status", customer.getMaTaiKhoan())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.trangThai").exists());
    }

    @Test
    void staffAccountCanBePromotedToAdmin() throws Exception {
        Long adminRoleId = vaiTroRepository.findByTenVaiTro(RoleNames.ADMIN).orElseThrow().getMaVaiTro();

        mockMvc.perform(patch("/api/v1/accounts/{id}/role", staff.getMaTaiKhoan())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleJson(adminRoleId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenVaiTro").value(RoleNames.ADMIN))
                .andExpect(jsonPath("$.maVaiTro").value(adminRoleId));
    }

    @Test
    void customerAccountCannotGetStaffRole() throws Exception {
        Long staffRoleId = vaiTroRepository.findByTenVaiTro(RoleNames.NHAN_VIEN).orElseThrow().getMaVaiTro();

        mockMvc.perform(patch("/api/v1/accounts/{id}/role", customer.getMaTaiKhoan())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleJson(staffRoleId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminCannotChangeOwnRole() throws Exception {
        Long staffRoleId = vaiTroRepository.findByTenVaiTro(RoleNames.NHAN_VIEN).orElseThrow().getMaVaiTro();

        mockMvc.perform(patch("/api/v1/accounts/{id}/role", admin.getMaTaiKhoan())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleJson(staffRoleId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateAccountRoleWithUnknownRoleReturnsNotFound() throws Exception {
        mockMvc.perform(patch("/api/v1/accounts/{id}/role", staff.getMaTaiKhoan())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roleJson(Long.MAX_VALUE)))
                .andExpect(status().isNotFound());
    }

    private TaiKhoan createAccount(String username, String roleName) {
        return taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(roleName).orElseThrow())
                .tenDangNhap(username)
                .email(username + "@example.com")
                .matKhau(passwordEncoder.encode(PASSWORD))
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
    }

    private String bearer(TaiKhoan taiKhoan) {
        return "Bearer " + jwtService.generateAccessToken(taiKhoan);
    }

    private static String loginJson(String username) {
        return """
                {"tenDangNhap": "%s", "matKhau": "%s"}
                """.formatted(username, PASSWORD);
    }

    private static String roleJson(Long maVaiTro) {
        return """
                {"maVaiTro": %d}
                """.formatted(maVaiTro);
    }
}
