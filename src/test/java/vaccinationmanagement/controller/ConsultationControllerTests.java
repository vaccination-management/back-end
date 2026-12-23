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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ConsultationControllerTests {

    @Autowired
    private MockMvc mockMvc;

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

    private NguoiDung customer;
    private String customerToken;
    private String otherCustomerToken;
    private String noEmailCustomerToken;
    private String supportToken;
    private String doctorToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        TaiKhoan customerAccount = account("junit_tv_khach", RoleNames.NGUOI_DUNG, "junit_tv_khach@example.com");
        customer = nguoiDungRepository.save(NguoiDung.builder().taiKhoan(customerAccount).hoTen("Khách Hỏi").build());
        TaiKhoan otherAccount = account("junit_tv_khach2", RoleNames.NGUOI_DUNG, "junit_tv_khach2@example.com");
        nguoiDungRepository.save(NguoiDung.builder().taiKhoan(otherAccount).hoTen("Khách Khác").build());
        TaiKhoan noEmailAccount = account("junit_tv_khach3", RoleNames.NGUOI_DUNG, null);
        nguoiDungRepository.save(NguoiDung.builder().taiKhoan(noEmailAccount).hoTen("Khách Không Email").build());

        customerToken = bearer(customerAccount);
        otherCustomerToken = bearer(otherAccount);
        noEmailCustomerToken = bearer(noEmailAccount);
        supportToken = bearer(staff("junit_tv_hotro", RoleNames.NV_HO_TRO, "079099999001").getTaiKhoan());
        doctorToken = bearer(staff("junit_tv_bs", RoleNames.NV_Y_TE, "079099999002").getTaiKhoan());
        adminToken = bearer(account("junit_tv_admin", RoleNames.ADMIN, null));
    }

    @Test
    void guestAsksWithEmailWithoutLoggingIn() throws Exception {
        mockMvc.perform(post("/api/v1/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(questionJson("khach.vanglai@example.com", "  JUnitTV Trung tâm mở cửa Chủ nhật không?  ")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maNguoiDung").doesNotExist())
                .andExpect(jsonPath("$.email").value("khach.vanglai@example.com"))
                .andExpect(jsonPath("$.noiDungCauHoi").value("JUnitTV Trung tâm mở cửa Chủ nhật không?"))
                .andExpect(jsonPath("$.ngayTao").isNotEmpty())
                .andExpect(jsonPath("$.noiDungTraLoi").doesNotExist());

        mockMvc.perform(post("/api/v1/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(questionJson(null, "JUnitTV Không có email")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(questionJson("khong-hop-le", "JUnitTV Email sai")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(questionJson("a@example.com", " ")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/consultations")
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(questionJson(null, "JUnitTV Nhân viên hỏi không email")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void customerQuestionIsLinkedToAccount() throws Exception {
        mockMvc.perform(post("/api/v1/consultations")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(questionJson(null, "JUnitTV Tiêm HPV khi cho con bú?")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maNguoiDung").value(customer.getMaNguoiDung()))
                .andExpect(jsonPath("$.email").value("junit_tv_khach@example.com"));

        mockMvc.perform(post("/api/v1/consultations")
                        .header("Authorization", noEmailCustomerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(questionJson(null, "JUnitTV Khách không có email")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").doesNotExist());

        mockMvc.perform(get("/api/v1/consultations/me").header("Authorization", customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].noiDungCauHoi").value("JUnitTV Tiêm HPV khi cho con bú?"));
        mockMvc.perform(get("/api/v1/consultations/me").header("Authorization", otherCustomerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
        mockMvc.perform(get("/api/v1/consultations/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void supportAnswersAndFiltersQuestions() throws Exception {
        Long id = askAsGuest("JUnitTV Cần nhịn ăn trước khi tiêm không?");

        mockMvc.perform(get("/api/v1/consultations")
                        .header("Authorization", supportToken)
                        .param("keyword", "junittv cần nhịn")
                        .param("daTraLoi", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        mockMvc.perform(patch("/api/v1/consultations/{id}/answer", id)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerJson("  Không cần nhịn ăn, nên ăn nhẹ trước khi tiêm.  ")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noiDungTraLoi").value("Không cần nhịn ăn, nên ăn nhẹ trước khi tiêm."))
                .andExpect(jsonPath("$.thoiGianTraLoi").isNotEmpty())
                .andExpect(jsonPath("$.tenNhanVien").value("Nhân Viên junit_tv_hotro"));

        mockMvc.perform(get("/api/v1/consultations")
                        .header("Authorization", supportToken)
                        .param("keyword", "junittv cần nhịn")
                        .param("daTraLoi", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
        mockMvc.perform(get("/api/v1/consultations")
                        .header("Authorization", supportToken)
                        .param("keyword", "junittv cần nhịn")
                        .param("daTraLoi", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/v1/consultations/{id}", id).header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("khach.junittv@example.com"));

        mockMvc.perform(patch("/api/v1/consultations/{id}/answer", id)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerJson(" ")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/v1/consultations/{id}/answer", id)
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerJson("Bác sĩ trả lời")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noiDungTraLoi").value("Bác sĩ trả lời"));
        mockMvc.perform(get("/api/v1/consultations").header("Authorization", customerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/v1/consultations/{id}/answer", -1L)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerJson("Không tồn tại")))
                .andExpect(status().isNotFound());
    }

    @Test
    void onlyAnsweredQuestionsBecomePublicFaqWithoutPersonalData() throws Exception {
        Long id = askAsGuest("JUnitTV FAQ Bao lâu thì có kháng thể?");

        mockMvc.perform(patch("/api/v1/consultations/{id}/faq", id)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"laCauHoiThuongGap\": true}"))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/v1/consultations/{id}/answer", id)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerJson("Thường sau khoảng 2 tuần.")))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/consultations/{id}/faq", id)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"laCauHoiThuongGap\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.laCauHoiThuongGap").value(true));
        mockMvc.perform(patch("/api/v1/consultations/{id}/faq", id)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/consultations/faq").param("keyword", "junittv faq"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].noiDungTraLoi").value("Thường sau khoảng 2 tuần."))
                .andExpect(jsonPath("$.content[0].email").doesNotExist())
                .andExpect(jsonPath("$.content[0].tenNguoiDung").doesNotExist());

        mockMvc.perform(patch("/api/v1/consultations/{id}/faq", id)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"laCauHoiThuongGap\": false}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/consultations/faq").param("keyword", "junittv faq"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void adminSoftDeletesQuestion() throws Exception {
        Long id = askAsGuest("JUnitTV Xóa câu hỏi rác");
        mockMvc.perform(patch("/api/v1/consultations/{id}/answer", id)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerJson("Trả lời")))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/consultations/{id}/faq", id)
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"laCauHoiThuongGap\": true}"))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/consultations/{id}", id).header("Authorization", supportToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/consultations/{id}", id).header("Authorization", adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/consultations/{id}", id).header("Authorization", adminToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/consultations/faq").param("keyword", "junittv xóa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    private Long askAsGuest(String cauHoi) throws Exception {
        String body = mockMvc.perform(post("/api/v1/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(questionJson("khach.junittv@example.com", cauHoi)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.maCauHoi")).longValue();
    }

    private TaiKhoan account(String username, String roleName, String email) {
        return taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(roleName).orElseThrow())
                .tenDangNhap(username)
                .email(email)
                .matKhau("not-used")
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
    }

    private NhanVien staff(String username, String roleName, String cmnd) {
        return nhanVienRepository.save(NhanVien.builder()
                .taiKhoan(account(username, roleName, null)).hoTen("Nhân Viên " + username).cmnd(cmnd).build());
    }

    private String bearer(TaiKhoan taiKhoan) {
        return "Bearer " + jwtService.generateAccessToken(taiKhoan);
    }

    private static String questionJson(String email, String cauHoi) {
        return """
                {"email": %s, "noiDungCauHoi": "%s"}
                """.formatted(email == null ? "null" : "\"" + email + "\"", cauHoi);
    }

    private static String answerJson(String traLoi) {
        return """
                {"noiDungTraLoi": "%s"}
                """.formatted(traLoi);
    }
}
