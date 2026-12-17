package vaccinationmanagement.controller;

import com.jayway.jsonpath.JsonPath;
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
import vaccinationmanagement.entity.HoSoBenhAn;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.HoSoBenhAnRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.nio.charset.StandardCharsets;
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
class CustomerControllerTests {

    private static final String PASSWORD = "secret123";
    private static final String CUSTOMER_PHONE = "0999000444";
    private static final String WALK_IN_PHONE = "0999000555";
    private static final String NEW_PHONE = "0999000666";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private HoSoBenhAnRepository hoSoBenhAnRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private TaiKhoan customerAccount;
    private NguoiDung customer;
    private NguoiDung walkInCustomer;
    private String adminToken;
    private String staffToken;
    private String customerToken;

    @BeforeEach
    void setUp() {
        customerAccount = createAccount("junit_cus_customer", RoleNames.NGUOI_DUNG);
        customer = nguoiDungRepository.save(NguoiDung.builder()
                .taiKhoan(customerAccount)
                .hoTen("Phạm Khách Có Tài Khoản")
                .soDienThoai(CUSTOMER_PHONE)
                .build());
        walkInCustomer = nguoiDungRepository.save(NguoiDung.builder()
                .hoTen("Võ Khách Vãng Lai")
                .soDienThoai(WALK_IN_PHONE)
                .build());
        adminToken = bearer(createAccount("junit_cus_admin", RoleNames.ADMIN));
        staffToken = bearer(createAccount("junit_cus_staff", RoleNames.NV_HO_TRO));
        customerToken = bearer(customerAccount);
    }

    @Test
    void customerCannotListCustomers() throws Exception {
        mockMvc.perform(get("/api/v1/users").header("Authorization", customerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void warehouseAndFinanceStaffCannotListCustomers() throws Exception {
        for (String role : new String[]{RoleNames.NV_KHO, RoleNames.NV_TAI_CHINH}) {
            String token = bearer(createAccount("junit_cus_" + role.toLowerCase(), role));
            mockMvc.perform(get("/api/v1/users").header("Authorization", token))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void medicalStaffCanListCustomers() throws Exception {
        String medicalToken = bearer(createAccount("junit_cus_medical", RoleNames.NV_Y_TE));

        mockMvc.perform(get("/api/v1/users").header("Authorization", medicalToken))
                .andExpect(status().isOk());
    }

    @Test
    void searchCustomersMatchesNamePhoneAndEmail() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .param("keyword", "khách vãng lai")
                        .header("Authorization", staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].maNguoiDung").value(walkInCustomer.getMaNguoiDung()))
                .andExpect(jsonPath("$.content[0].maTaiKhoan").doesNotExist());

        mockMvc.perform(get("/api/v1/users")
                        .param("keyword", CUSTOMER_PHONE)
                        .header("Authorization", staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].email").value("junit_cus_customer@example.com"));

        mockMvc.perform(get("/api/v1/users")
                        .param("keyword", "junit_cus_customer@example")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].tenDangNhap").value("junit_cus_customer"));
    }

    @Test
    void searchCustomersWithUnknownSortFieldReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .param("sort", "soDienThoai")
                        .header("Authorization", staffToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getCustomerByIdReturnsCustomer() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", customer.getMaNguoiDung()).header("Authorization", staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hoTen").value("Phạm Khách Có Tài Khoản"))
                .andExpect(jsonPath("$.maTaiKhoan").value(customerAccount.getMaTaiKhoan()));
    }

    @Test
    void getCustomerByIdWithUnknownIdReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", Long.MAX_VALUE).header("Authorization", staffToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void staffCreatesWalkInCustomerWithoutAccount() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Đỗ Thị Tại Quầy", NEW_PHONE)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maNguoiDung").isNumber())
                .andExpect(jsonPath("$.maTaiKhoan").doesNotExist())
                .andExpect(jsonPath("$.hoTen").value("Đỗ Thị Tại Quầy"))
                .andExpect(jsonPath("$.ngaySinh").value("1995-06-20"))
                .andExpect(jsonPath("$.gioiTinh").value("NU"))
                .andExpect(jsonPath("$.nguoiGiamHo").value("Đỗ Văn Cha"));
    }

    @Test
    void createCustomerWithExistingPhoneReturnsConflict() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Khách Trùng Số", CUSTOMER_PHONE)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Số điện thoại đã được sử dụng"));
    }

    @Test
    void createCustomerWithInvalidDataReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"hoTen": "", "soDienThoai": "12345", "ngaySinh": "2999-01-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.hoTen").exists())
                .andExpect(jsonPath("$.errors.soDienThoai").exists())
                .andExpect(jsonPath("$.errors.ngaySinh").exists());
    }

    @Test
    void updateCustomerRecordsUpdateTime() throws Exception {
        Long id = walkInCustomer.getMaNguoiDung();
        jdbcTemplate.update("update nguoi_dung set thoi_gian_cap_nhat = '2000-01-01' where ma_nguoi_dung = ?", id);

        mockMvc.perform(put("/api/v1/users/{id}", id)
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Võ Khách Vãng Lai", WALK_IN_PHONE)))
                .andExpect(status().isOk());

        nguoiDungRepository.flush();
        LocalDateTime thoiGianCapNhat = jdbcTemplate.queryForObject(
                "select thoi_gian_cap_nhat from nguoi_dung where ma_nguoi_dung = ?", LocalDateTime.class, id);
        assertThat(thoiGianCapNhat).isAfter(LocalDateTime.of(2000, 1, 2, 0, 0));
    }

    @Test
    void staffUpdatesCustomerAndKeepsOwnPhone() throws Exception {
        mockMvc.perform(put("/api/v1/users/{id}", walkInCustomer.getMaNguoiDung())
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Võ Khách Đã Sửa", WALK_IN_PHONE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hoTen").value("Võ Khách Đã Sửa"))
                .andExpect(jsonPath("$.soDienThoai").value(WALK_IN_PHONE));
    }

    @Test
    void updateCustomerWithAnotherCustomersPhoneReturnsConflict() throws Exception {
        mockMvc.perform(put("/api/v1/users/{id}", walkInCustomer.getMaNguoiDung())
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Võ Khách Vãng Lai", CUSTOMER_PHONE)))
                .andExpect(status().isConflict());
    }

    @Test
    void customerUpdatesOwnProfile() throws Exception {
        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Phạm Khách Tự Sửa", NEW_PHONE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maNguoiDung").value(customer.getMaNguoiDung()))
                .andExpect(jsonPath("$.hoTen").value("Phạm Khách Tự Sửa"))
                .andExpect(jsonPath("$.soDienThoai").value(NEW_PHONE));
    }

    @Test
    void staffCannotUseCustomerSelfUpdate() throws Exception {
        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Nhân Viên", null)))
                .andExpect(status().isForbidden());
    }

    @Test
    void medicalStaffCannotCreateCustomerAccount() throws Exception {
        String medicalToken = bearer(createAccount("junit_cus_medical", RoleNames.NV_Y_TE));

        mockMvc.perform(post("/api/v1/users/{id}/account", walkInCustomer.getMaNguoiDung())
                        .header("Authorization", medicalToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(accountJson("junit_cus_new", "junit_cus_new@example.com")))
                .andExpect(status().isForbidden());
    }

    @Test
    void createAccountForCustomerWhoAlreadyHasOneReturnsConflict() throws Exception {
        mockMvc.perform(post("/api/v1/users/{id}/account", customer.getMaNguoiDung())
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(accountJson("junit_cus_new", "junit_cus_new@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Khách hàng đã có tài khoản"));
    }

    @Test
    void createCustomerAccountWithTakenUsernameOrEmailReturnsConflict() throws Exception {
        mockMvc.perform(post("/api/v1/users/{id}/account", walkInCustomer.getMaNguoiDung())
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(accountJson("junit_cus_customer", "junit_cus_new@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Tên đăng nhập đã tồn tại"));

        mockMvc.perform(post("/api/v1/users/{id}/account", walkInCustomer.getMaNguoiDung())
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(accountJson("junit_cus_new", "JUNIT_CUS_CUSTOMER@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email đã được sử dụng"));
    }

    @Test
    void createCustomerAccountWithInvalidDataReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/users/{id}/account", walkInCustomer.getMaNguoiDung())
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(accountJson("a b", "not-an-email")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tenDangNhap").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void createAccountForUnknownCustomerReturnsNotFound() throws Exception {
        mockMvc.perform(post("/api/v1/users/{id}/account", Long.MAX_VALUE)
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(accountJson("junit_cus_new", "junit_cus_new@example.com")))
                .andExpect(status().isNotFound());
    }

    @Test
    void staffCannotDeleteCustomer() throws Exception {
        mockMvc.perform(delete("/api/v1/users/{id}", walkInCustomer.getMaNguoiDung())
                        .header("Authorization", staffToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminDeletesWalkInCustomer() throws Exception {
        mockMvc.perform(delete("/api/v1/users/{id}", walkInCustomer.getMaNguoiDung())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/users/{id}", walkInCustomer.getMaNguoiDung())
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/users")
                        .param("keyword", WALK_IN_PHONE)
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
        assertThat(nguoiDungRepository.findById(walkInCustomer.getMaNguoiDung())).get().matches(NguoiDung::daXoa);
    }

    @Test
    void phoneOfDeletedCustomerCanBeReused() throws Exception {
        mockMvc.perform(delete("/api/v1/users/{id}", walkInCustomer.getMaNguoiDung())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Khách Mới Dùng Lại Số", WALK_IN_PHONE)))
                .andExpect(status().isCreated());
    }

    @Test
    void deletingCustomerWithAccountAlsoDeletesAccountAndSessions() throws Exception {
        String loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenDangNhap": "junit_cus_customer", "matKhau": "%s"}
                                """.formatted(PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String refreshToken = JsonPath.read(loginResponse, "$.refreshToken");

        mockMvc.perform(delete("/api/v1/users/{id}", customer.getMaNguoiDung())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        assertThat(taiKhoanRepository.findById(customerAccount.getMaTaiKhoan())).get().matches(TaiKhoan::daXoa);
        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken": "%s"}
                                """.formatted(refreshToken)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenDangNhap": "junit_cus_customer", "matKhau": "%s"}
                                """.formatted(PASSWORD)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/accounts/{id}", customerAccount.getMaTaiKhoan())
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void customerWithMedicalRecordIsSoftDeletedAndRecordIsKept() throws Exception {
        HoSoBenhAn hoSo = hoSoBenhAnRepository.save(HoSoBenhAn.builder()
                .nguoiDung(walkInCustomer)
                .ngayLap(LocalDate.now())
                .build());

        mockMvc.perform(delete("/api/v1/users/{id}", walkInCustomer.getMaNguoiDung())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        assertThat(hoSoBenhAnRepository.findById(hoSo.getMaHoSo())).get()
                .extracting(h -> h.getNguoiDung().getHoTen())
                .isEqualTo("Võ Khách Vãng Lai");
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

    private static String accountJson(String tenDangNhap, String email) {
        return """
                {"tenDangNhap": "%s", "email": "%s"}
                """.formatted(tenDangNhap, email);
    }

    private static String customerJson(String hoTen, String soDienThoai) {
        return """
                {
                  "hoTen": "%s",
                  "ngaySinh": "1995-06-20",
                  "gioiTinh": "NU",
                  "diaChi": "Thủ Đức, TP.HCM",
                  "soDienThoai": %s,
                  "nguoiGiamHo": "Đỗ Văn Cha"
                }
                """.formatted(hoTen, soDienThoai == null ? "null" : "\"" + soDienThoai + "\"");
    }
}
