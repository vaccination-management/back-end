package vaccinationmanagement.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.RoleNames;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTests {

    private static final String USERNAME = "junit_user";
    private static final String PASSWORD = "secret123";
    private static final String PHONE = "0999000111";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registerReturnsAccountInfoWithoutTokens() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson(USERNAME)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maTaiKhoan").isNumber())
                .andExpect(jsonPath("$.tenDangNhap").value(USERNAME))
                .andExpect(jsonPath("$.tenVaiTro").value(RoleNames.NGUOI_DUNG))
                .andExpect(jsonPath("$.trangThai").value("HOAT_DONG"))
                .andExpect(jsonPath("$.accessToken").doesNotExist())
                .andExpect(jsonPath("$.refreshToken").doesNotExist());
    }

    @Test
    void accessTokenFromLoginCanAccessProtectedEndpoint() throws Exception {
        register(USERNAME);
        String accessToken = read(login(USERNAME), "$.accessToken");

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenDangNhap").value(USERNAME));
    }

    @Test
    void registerWithExistingUsernameReturnsConflict() throws Exception {
        register(USERNAME);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson(USERNAME)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Tên đăng nhập đã tồn tại"));
    }

    @Test
    void registerWithExistingPhoneNumberReturnsConflict() throws Exception {
        register(USERNAME);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("junit_other")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Số điện thoại đã được sử dụng"));
    }

    @Test
    void registerWithInvalidDataReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tenDangNhap": "a b", "matKhau": "123", "hoTen": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tenDangNhap").exists())
                .andExpect(jsonPath("$.errors.matKhau").exists())
                .andExpect(jsonPath("$.errors.hoTen").exists());
    }

    @Test
    void loginWithCorrectCredentialsReturnsTokens() throws Exception {
        register(USERNAME);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(USERNAME, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    @Test
    void loginWithWrongPasswordReturnsUnauthorized() throws Exception {
        register(USERNAME);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(USERNAME, "wrong-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginWithLockedAccountReturnsForbidden() throws Exception {
        taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(RoleNames.NGUOI_DUNG).orElseThrow())
                .tenDangNhap("junit_locked")
                .matKhau(passwordEncoder.encode(PASSWORD))
                .trangThai(TrangThaiTaiKhoan.BI_KHOA)
                .build());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("junit_locked", PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void protectedEndpointWithoutTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void protectedEndpointWithInvalidTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer not.a.valid.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshTokenIsRotatedAndReuseRevokesAllSessions() throws Exception {
        register(USERNAME);
        String firstRefreshToken = read(login(USERNAME), "$.refreshToken");

        MvcResult refreshed = mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshJson(firstRefreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        String secondRefreshToken = read(refreshed, "$.refreshToken");
        assertThat(secondRefreshToken).isNotEqualTo(firstRefreshToken);

        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshJson(firstRefreshToken)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshJson(secondRefreshToken)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutRevokesRefreshToken() throws Exception {
        register(USERNAME);
        String refreshToken = read(login(USERNAME), "$.refreshToken");

        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshJson(refreshToken)))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshJson(refreshToken)))
                .andExpect(status().isUnauthorized());
    }

    private void register(String username) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson(username)))
                .andExpect(status().isCreated());
    }

    private MvcResult login(String username) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(username, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();
    }

    private static String read(MvcResult result, String path) throws Exception {
        return JsonPath.read(result.getResponse().getContentAsString(StandardCharsets.UTF_8), path);
    }

    private static String registerJson(String username) {
        return """
                {
                  "tenDangNhap": "%s",
                  "email": "%s@example.com",
                  "matKhau": "%s",
                  "hoTen": "Người Dùng Test",
                  "ngaySinh": "2000-01-15",
                  "gioiTinh": "NAM",
                  "diaChi": "TP.HCM",
                  "soDienThoai": "%s"
                }
                """.formatted(username, username, PASSWORD, PHONE);
    }

    private static String loginJson(String username, String password) {
        return """
                {"tenDangNhap": "%s", "matKhau": "%s"}
                """.formatted(username, password);
    }

    private static String refreshJson(String refreshToken) {
        return """
                {"refreshToken": "%s"}
                """.formatted(refreshToken);
    }
}
