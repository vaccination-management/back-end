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
import vaccinationmanagement.entity.HoSoBenhAn;
import vaccinationmanagement.entity.KhoVacXin;
import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.LoaiPhanHoi;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.HoSoBenhAnRepository;
import vaccinationmanagement.repository.KhoVacXinRepository;
import vaccinationmanagement.repository.LichSuTiemKeDonRepository;
import vaccinationmanagement.repository.LoaiPhanHoiRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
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
class FeedbackControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VacXinRepository vacXinRepository;

    @Autowired
    private KhoVacXinRepository khoVacXinRepository;

    @Autowired
    private HoSoBenhAnRepository hoSoBenhAnRepository;

    @Autowired
    private LichSuTiemKeDonRepository lichSuTiemKeDonRepository;

    @Autowired
    private LoaiPhanHoiRepository loaiPhanHoiRepository;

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

    private VacXin vaccine;
    private KhoVacXin lot;
    private NhanVien doctor;
    private NguoiDung customer;
    private NguoiDung otherCustomer;
    private HoSoBenhAn otherRecord;
    private LichSuTiemKeDon shot;
    private LichSuTiemKeDon prescription;
    private LoaiPhanHoi feedbackType;
    private String customerToken;
    private String otherCustomerToken;
    private String doctorToken;
    private String supportToken;
    private String financeToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        vaccine = vacXinRepository.save(VacXin.builder()
                .tenVacXin("JUnitPH Vaccine").hamLuong("0,5 ml").giaBan(new BigDecimal("300000")).build());
        lot = khoVacXinRepository.save(KhoVacXin.builder()
                .vacXin(vaccine).soLo("JPH-LOT-1").ngayNhan(LocalDate.now().minusMonths(1))
                .hanSuDung(LocalDate.now().plusYears(1)).soLuongTon(10).build());
        doctor = staff("junit_ph_bs", RoleNames.NV_Y_TE, "079099998001");
        doctorToken = bearer(doctor.getTaiKhoan());
        supportToken = bearer(staff("junit_ph_hotro", RoleNames.NV_HO_TRO, "079099998002").getTaiKhoan());
        financeToken = bearer(staff("junit_ph_taichinh", RoleNames.NV_TAI_CHINH, "079099998003").getTaiKhoan());
        adminToken = bearer(account("junit_ph_admin", RoleNames.ADMIN, null));

        TaiKhoan customerAccount = account("junit_ph_khach", RoleNames.NGUOI_DUNG, "junit_ph_khach@example.com");
        customer = nguoiDungRepository.save(NguoiDung.builder()
                .taiKhoan(customerAccount).hoTen("Khách Phản Hồi").soDienThoai("0999000981").build());
        TaiKhoan otherAccount = account("junit_ph_khach2", RoleNames.NGUOI_DUNG, null);
        otherCustomer = nguoiDungRepository.save(NguoiDung.builder()
                .taiKhoan(otherAccount).hoTen("Khách Khác").soDienThoai("0999000982").build());
        customerToken = bearer(customerAccount);
        otherCustomerToken = bearer(otherAccount);

        HoSoBenhAn record = hoSoBenhAnRepository.save(HoSoBenhAn.builder()
                .nguoiDung(customer).ngayLap(LocalDate.now()).build());
        otherRecord = hoSoBenhAnRepository.save(HoSoBenhAn.builder()
                .nguoiDung(otherCustomer).ngayLap(LocalDate.now()).build());
        shot = lichSuTiemKeDonRepository.save(LichSuTiemKeDon.builder()
                .hoSo(record).vacXin(vaccine).loKho(lot).nhanVien(doctor).loaiBanGhi(LoaiBanGhi.TIEM)
                .thoiGianTiem(LocalDateTime.now().minusDays(1).withNano(0)).diaDiem("Trạm JUnitPH").build());
        prescription = lichSuTiemKeDonRepository.save(LichSuTiemKeDon.builder()
                .hoSo(record).vacXin(vaccine).loaiBanGhi(LoaiBanGhi.KE_DON)
                .thoiGianTiem(LocalDateTime.now().minusDays(1)).thoiGianTiemTiepTheo(LocalDateTime.now().plusDays(30))
                .build());
        feedbackType = loaiPhanHoiRepository.save(LoaiPhanHoi.builder().tenPhanHoi("JUnitPH Loại Góp Ý").build());
    }

    @Test
    void feedbackTypesArePublicAndManagedByAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/feedback-types").param("keyword", "junitph"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].tenPhanHoi").value("JUnitPH Loại Góp Ý"));

        String body = mockMvc.perform(post("/api/v1/feedback-types")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenPhanHoi\": \"  JUnitPH Khen Ngợi  \"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tenPhanHoi").value("JUnitPH Khen Ngợi"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Long id = ((Number) JsonPath.read(body, "$.maLoaiPhanHoi")).longValue();

        mockMvc.perform(post("/api/v1/feedback-types")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenPhanHoi\": \"junitph khen ngợi\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(put("/api/v1/feedback-types/{id}", id)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenPhanHoi\": \"JUnitPH Loại Góp Ý\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(put("/api/v1/feedback-types/{id}", id)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenPhanHoi\": \"JUnitPH Lời Khen\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenPhanHoi").value("JUnitPH Lời Khen"));
        mockMvc.perform(post("/api/v1/feedback-types")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenPhanHoi\": \" \"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/feedback-types")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenPhanHoi\": \"JUnitPH Khác\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/feedback-types/{id}", id).header("Authorization", adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/feedback-types/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void customerReportsReactionForOwnShotAndStaffTracesItByLot() throws Exception {
        String body = mockMvc.perform(post("/api/v1/post-vaccination-feedbacks")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maChiTiet": %d, "maVacXin": 999999, "diaDiemTiem": "bị bỏ qua",
                                 "ketQuaTrieuChung": "  Sốt 38,5 độ sau 6 giờ  "}
                                """.formatted(shot.getMaChiTiet())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maChiTiet").value(shot.getMaChiTiet()))
                .andExpect(jsonPath("$.maVacXin").value(vaccine.getMaVacXin()))
                .andExpect(jsonPath("$.soLo").value("JPH-LOT-1"))
                .andExpect(jsonPath("$.diaDiemTiem").value("Trạm JUnitPH"))
                .andExpect(jsonPath("$.nhanVienPhuTrach").value("Nhân Viên junit_ph_bs"))
                .andExpect(jsonPath("$.thoiGianTiem").value(shot.getThoiGianTiem().toString()))
                .andExpect(jsonPath("$.ketQuaTrieuChung").value("Sốt 38,5 độ sau 6 giờ"))
                .andExpect(jsonPath("$.ngayGui").isNotEmpty())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Long id = ((Number) JsonPath.read(body, "$.maPhanHoi")).longValue();

        mockMvc.perform(get("/api/v1/post-vaccination-feedbacks")
                        .header("Authorization", doctorToken)
                        .param("maLoKho", lot.getMaLoKho().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].maPhanHoi").value(id));
        mockMvc.perform(get("/api/v1/post-vaccination-feedbacks")
                        .header("Authorization", supportToken)
                        .param("keyword", "sốt 38"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.maPhanHoi == %d)]".formatted(id), hasSize(1)));
        mockMvc.perform(get("/api/v1/post-vaccination-feedbacks/{id}", id).header("Authorization", doctorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soDienThoai").value("0999000981"));
        mockMvc.perform(get("/api/v1/post-vaccination-feedbacks").header("Authorization", financeToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/post-vaccination-feedbacks").header("Authorization", customerToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/post-vaccination-feedbacks/me").header("Authorization", customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/v1/post-vaccination-feedbacks/me").header("Authorization", otherCustomerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void postVaccinationFeedbackValidatesTheShot() throws Exception {
        mockMvc.perform(post("/api/v1/post-vaccination-feedbacks")
                        .header("Authorization", otherCustomerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reactionJson(shot.getMaChiTiet(), null)))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/post-vaccination-feedbacks")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reactionJson(prescription.getMaChiTiet(), null)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/post-vaccination-feedbacks")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reactionJson(null, null)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/post-vaccination-feedbacks")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maChiTiet\": %d, \"ketQuaTrieuChung\": \" \"}".formatted(shot.getMaChiTiet())))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/post-vaccination-feedbacks")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reactionJson(shot.getMaChiTiet(), null)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/post-vaccination-feedbacks")
                        .header("Authorization", otherCustomerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maVacXin": %d, "thoiGianTiem": "2026-11-01T09:00:00", "diaDiemTiem": "Bệnh viện khác",
                                 "nhanVienPhuTrach": "BS. Ngoài", "ketQuaTrieuChung": "Đau tay"}
                                """.formatted(vaccine.getMaVacXin())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maChiTiet").doesNotExist())
                .andExpect(jsonPath("$.diaDiemTiem").value("Bệnh viện khác"))
                .andExpect(jsonPath("$.nhanVienPhuTrach").value("BS. Ngoài"));
    }

    @Test
    void customerSendsFeedbackToDirectorAndAdminReadsIt() throws Exception {
        String body = mockMvc.perform(post("/api/v1/feedbacks")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(feedbackJson(feedbackType.getMaLoaiPhanHoi(), "  Nên mở thêm giờ tiêm buổi tối  ")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tenLoaiPhanHoi").value("JUnitPH Loại Góp Ý"))
                .andExpect(jsonPath("$.noiDung").value("Nên mở thêm giờ tiêm buổi tối"))
                .andExpect(jsonPath("$.email").value("junit_ph_khach@example.com"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Long id = ((Number) JsonPath.read(body, "$.maPhanHoiCapCao")).longValue();

        mockMvc.perform(post("/api/v1/feedbacks")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(feedbackJson(-1L, "Nội dung")))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/feedbacks")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(feedbackJson(feedbackType.getMaLoaiPhanHoi(), "")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/feedbacks/me").header("Authorization", customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/v1/feedbacks/me").header("Authorization", otherCustomerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));

        mockMvc.perform(get("/api/v1/feedbacks")
                        .header("Authorization", adminToken)
                        .param("maLoaiPhanHoi", feedbackType.getMaLoaiPhanHoi().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].maPhanHoiCapCao").value(id));
        mockMvc.perform(get("/api/v1/feedbacks/{id}", id).header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soDienThoai").value("0999000981"));
        mockMvc.perform(get("/api/v1/feedbacks").header("Authorization", supportToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/feedback-types/{id}", feedbackType.getMaLoaiPhanHoi())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/feedbacks/{id}", id).header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenLoaiPhanHoi").value("JUnitPH Loại Góp Ý"));
        mockMvc.perform(post("/api/v1/feedbacks")
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(feedbackJson(feedbackType.getMaLoaiPhanHoi(), "Góp ý mới")))
                .andExpect(status().isNotFound());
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

    private static String reactionJson(Long maChiTiet, Long maVacXin) {
        return """
                {"maChiTiet": %s, "maVacXin": %s, "ketQuaTrieuChung": "Đau chỗ tiêm"}
                """.formatted(maChiTiet, maVacXin);
    }

    private static String feedbackJson(Long maLoaiPhanHoi, String noiDung) {
        return """
                {"maLoaiPhanHoi": %d, "noiDung": "%s"}
                """.formatted(maLoaiPhanHoi, noiDung);
    }
}
