package vaccinationmanagement.controller;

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
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.HoSoBenhAnRepository;
import vaccinationmanagement.repository.KhoVacXinRepository;
import vaccinationmanagement.repository.LichSuTiemKeDonRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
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
class MedicalRecordControllerTests {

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
    private VacXin otherVaccine;
    private NguoiDung customer;
    private NguoiDung otherCustomer;
    private NguoiDung customerWithoutRecord;
    private HoSoBenhAn record;
    private HoSoBenhAn otherRecord;
    private String customerToken;
    private String otherCustomerToken;
    private String noRecordCustomerToken;
    private String doctorToken;
    private String supportToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        vaccine = createVaccine("JUnitHS Vaccine");
        otherVaccine = createVaccine("JUnitHS Vaccine Khác");

        TaiKhoan customerAccount = account("junit_hs_khach", RoleNames.NGUOI_DUNG);
        customer = customer(customerAccount, "Khách Hồ Sơ", "0999000951");
        TaiKhoan otherAccount = account("junit_hs_khach2", RoleNames.NGUOI_DUNG);
        otherCustomer = customer(otherAccount, "Khách Hồ Sơ Khác", "0999000952");
        TaiKhoan noRecordAccount = account("junit_hs_khach3", RoleNames.NGUOI_DUNG);
        customerWithoutRecord = customer(noRecordAccount, "Khách Chưa Có Hồ Sơ", "0999000953");

        record = hoSoBenhAnRepository.save(HoSoBenhAn.builder()
                .nguoiDung(customer).ngayLap(LocalDate.now().minusYears(1)).ghiChu("Không dị ứng").build());
        otherRecord = hoSoBenhAnRepository.save(HoSoBenhAn.builder()
                .nguoiDung(otherCustomer).ngayLap(LocalDate.now()).build());

        customerToken = bearer(customerAccount);
        otherCustomerToken = bearer(otherAccount);
        noRecordCustomerToken = bearer(noRecordAccount);
        doctorToken = bearer(staff("junit_hs_bs", RoleNames.NV_Y_TE, "079099995001").getTaiKhoan());
        supportToken = bearer(staff("junit_hs_hotro", RoleNames.NV_HO_TRO, "079099995002").getTaiKhoan());
        adminToken = bearer(account("junit_hs_admin", RoleNames.ADMIN));
    }

    @Test
    void doctorCreatesOneMedicalRecordPerCustomer() throws Exception {
        mockMvc.perform(post("/api/v1/medical-records")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recordJson(customerWithoutRecord.getMaNguoiDung(), null, "  Hen suyễn  ")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maNguoiDung").value(customerWithoutRecord.getMaNguoiDung()))
                .andExpect(jsonPath("$.ngayLap").value(LocalDate.now().toString()))
                .andExpect(jsonPath("$.ghiChu").value("Hen suyễn"))
                .andExpect(jsonPath("$.tenNhanVien").value("Nhân Viên junit_hs_bs"));

        mockMvc.perform(post("/api/v1/medical-records")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recordJson(customerWithoutRecord.getMaNguoiDung(), null, null)))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/medical-records")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recordJson(-1L, null, null)))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/medical-records")
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recordJson(customerWithoutRecord.getMaNguoiDung(),
                                LocalDate.now().plusDays(1), null)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/medical-records")
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recordJson(customerWithoutRecord.getMaNguoiDung(), null, null)))
                .andExpect(status().isForbidden());
    }

    @Test
    void doctorSearchesReadsAndUpdatesMedicalRecords() throws Exception {
        mockMvc.perform(get("/api/v1/medical-records")
                        .header("Authorization", doctorToken)
                        .param("keyword", "0999000951"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].maHoSo").value(record.getMaHoSo()))
                .andExpect(jsonPath("$.content[0].soDienThoai").value("0999000951"));

        mockMvc.perform(get("/api/v1/medical-records")
                        .header("Authorization", doctorToken)
                        .param("maNguoiDung", otherCustomer.getMaNguoiDung().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].maHoSo").value(otherRecord.getMaHoSo()));

        mockMvc.perform(get("/api/v1/medical-records")
                        .header("Authorization", doctorToken)
                        .param("sort", "ghiChu"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/medical-records/{id}", record.getMaHoSo())
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"ngayLap": "%s", "ghiChu": "Dị ứng trứng"}
                                """.formatted(LocalDate.now().minusDays(3))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ghiChu").value("Dị ứng trứng"));

        mockMvc.perform(get("/api/v1/medical-records/{id}", record.getMaHoSo()).header("Authorization", doctorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenNguoiDung").value("Khách Hồ Sơ"))
                .andExpect(jsonPath("$.ngayLap").value(LocalDate.now().minusDays(3).toString()));

        mockMvc.perform(get("/api/v1/medical-records/{id}", record.getMaHoSo()).header("Authorization", customerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void customerSeesOwnMedicalRecordOnly() throws Exception {
        mockMvc.perform(get("/api/v1/medical-records/me").header("Authorization", customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maHoSo").value(record.getMaHoSo()));

        mockMvc.perform(get("/api/v1/medical-records/me").header("Authorization", noRecordCustomerToken))
                .andExpect(status().isNotFound());

        saveHistory(record, vaccine, LoaiBanGhi.TIEM, LocalDateTime.now().minusDays(10), null, null);
        mockMvc.perform(get("/api/v1/medical-records/{id}/histories", record.getMaHoSo())
                        .header("Authorization", customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        mockMvc.perform(get("/api/v1/medical-records/{id}/histories", record.getMaHoSo())
                        .header("Authorization", otherCustomerToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void doctorRecordsDoseWithoutTouchingStock() throws Exception {
        KhoVacXin lot = createLot(vaccine, "JHS-LOT", 20);
        LocalDateTime tiemLuc = LocalDateTime.now().minusDays(2).withNano(0);

        mockMvc.perform(post("/api/v1/medical-records/{id}/histories", record.getMaHoSo())
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(historyJson(vaccine.getMaVacXin(), tiemLuc, "Bệnh viện Nhi Đồng",
                                "Không phản ứng", tiemLuc.plusMonths(1))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loaiBanGhi").value("TIEM"))
                .andExpect(jsonPath("$.lieuLuong").value("0,5 ml/liều"))
                .andExpect(jsonPath("$.diaDiem").value("Bệnh viện Nhi Đồng"))
                .andExpect(jsonPath("$.maLoKho").doesNotExist())
                .andExpect(jsonPath("$.tenNhanVien").value("Nhân Viên junit_hs_bs"));

        khoVacXinRepository.flush();
        assertThat(khoVacXinRepository.findById(lot.getMaLoKho()).orElseThrow().getSoLuongTon()).isEqualTo(20);

        mockMvc.perform(post("/api/v1/medical-records/{id}/histories", record.getMaHoSo())
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(historyJson(vaccine.getMaVacXin(), tiemLuc, null, null, tiemLuc.minusDays(1))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/medical-records/{id}/histories", record.getMaHoSo())
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(historyJson(vaccine.getMaVacXin(), LocalDateTime.now().plusDays(1), null, null, null)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/medical-records/{id}/histories", -1L)
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(historyJson(vaccine.getMaVacXin(), tiemLuc, null, null, null)))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/medical-records/{id}/histories", record.getMaHoSo())
                        .header("Authorization", doctorToken)
                        .param("loaiBanGhi", "TIEM")
                        .param("maVacXin", vaccine.getMaVacXin().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void doctorPrescribesVaccine() throws Exception {
        LocalDateTime henTiem = LocalDateTime.now().plusDays(30).withNano(0);
        mockMvc.perform(post("/api/v1/medical-records/{id}/prescriptions", record.getMaHoSo())
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maVacXin": %d, "thoiGianTiemTiepTheo": "%s"}
                                """.formatted(otherVaccine.getMaVacXin(), henTiem)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loaiBanGhi").value("KE_DON"))
                .andExpect(jsonPath("$.maVacXin").value(otherVaccine.getMaVacXin()))
                .andExpect(jsonPath("$.lieuLuong").value("0,5 ml/liều"))
                .andExpect(jsonPath("$.thoiGianTiem").isNotEmpty());

        mockMvc.perform(post("/api/v1/medical-records/{id}/prescriptions", record.getMaHoSo())
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maVacXin": %d, "thoiGianTiemTiepTheo": "%s"}
                                """.formatted(otherVaccine.getMaVacXin(), LocalDateTime.now().minusDays(1))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/medical-records/{id}/histories", record.getMaHoSo())
                        .header("Authorization", doctorToken)
                        .param("loaiBanGhi", "KE_DON"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void updateKeepsStockedShotOnItsVaccine() throws Exception {
        KhoVacXin lot = createLot(vaccine, "JHS-STOCK", 10);
        LocalDateTime tiemLuc = LocalDateTime.now().minusDays(1).withNano(0);
        LichSuTiemKeDon stocked = lichSuTiemKeDonRepository.save(LichSuTiemKeDon.builder()
                .hoSo(record).vacXin(vaccine).loKho(lot).loaiBanGhi(LoaiBanGhi.TIEM).thoiGianTiem(tiemLuc).build());

        mockMvc.perform(put("/api/v1/vaccination-histories/{id}", stocked.getMaChiTiet())
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(historyJson(otherVaccine.getMaVacXin(), tiemLuc, null, null, null)))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/v1/vaccination-histories/{id}", stocked.getMaChiTiet())
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(historyJson(vaccine.getMaVacXin(), tiemLuc, "Trạm A", "Sốt nhẹ",
                                tiemLuc.plusMonths(6))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phanUngSauTiem").value("Sốt nhẹ"))
                .andExpect(jsonPath("$.soLo").value("JHS-STOCK"));

        LichSuTiemKeDon prescription = saveHistory(record, vaccine, LoaiBanGhi.KE_DON, tiemLuc, null,
                LocalDateTime.now().plusDays(20));
        mockMvc.perform(put("/api/v1/vaccination-histories/{id}", prescription.getMaChiTiet())
                        .header("Authorization", doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(historyJson(vaccine.getMaVacXin(), tiemLuc, null, null, null)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/vaccination-histories/{id}", stocked.getMaChiTiet())
                        .header("Authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(historyJson(vaccine.getMaVacXin(), tiemLuc, null, null, null)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminSoftDeletesOnlyHistoriesWithoutStock() throws Exception {
        LichSuTiemKeDon manual = saveHistory(record, vaccine, LoaiBanGhi.TIEM, LocalDateTime.now().minusDays(5),
                null, null);
        LichSuTiemKeDon stocked = saveHistory(record, vaccine, LoaiBanGhi.TIEM, LocalDateTime.now().minusDays(1),
                createLot(vaccine, "JHS-DEL", 5), null);

        mockMvc.perform(delete("/api/v1/vaccination-histories/{id}", manual.getMaChiTiet())
                        .header("Authorization", doctorToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/vaccination-histories/{id}", manual.getMaChiTiet())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/v1/vaccination-histories/{id}", stocked.getMaChiTiet())
                        .header("Authorization", adminToken))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/v1/vaccination-histories/{id}", manual.getMaChiTiet())
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/medical-records/{id}/histories", record.getMaHoSo())
                        .header("Authorization", doctorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].maChiTiet").value(stocked.getMaChiTiet()));
    }

    @Test
    void nextDosesKeepLatestUnfulfilledPlanPerVaccine() throws Exception {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        VacXin finishedVaccine = createVaccine("JUnitHS Vaccine Đã Đủ");
        VacXin prescribedVaccine = createVaccine("JUnitHS Vaccine Kê Đơn");

        saveHistory(record, vaccine, LoaiBanGhi.TIEM, now.minusDays(60), null, now.minusDays(30));
        saveHistory(record, vaccine, LoaiBanGhi.TIEM, now.minusDays(30), null, now.plusDays(10));
        saveHistory(record, finishedVaccine, LoaiBanGhi.TIEM, now.minusDays(90), null, now.minusDays(60));
        saveHistory(record, finishedVaccine, LoaiBanGhi.TIEM, now.minusDays(60), null, null);
        saveHistory(record, otherVaccine, LoaiBanGhi.KE_DON, now.minusDays(40), null, now.minusDays(5));
        saveHistory(record, prescribedVaccine, LoaiBanGhi.KE_DON, now.minusDays(20), null, now.minusDays(10));
        saveHistory(record, prescribedVaccine, LoaiBanGhi.TIEM, now.minusDays(10), null, null);
        LichSuTiemKeDon deleted = saveHistory(record, finishedVaccine, LoaiBanGhi.KE_DON, now.minusDays(1), null,
                now.plusDays(3));
        deleted.setThoiGianXoa(now);
        saveHistory(otherRecord, vaccine, LoaiBanGhi.KE_DON, now.minusDays(1), null, now.plusDays(1));

        mockMvc.perform(get("/api/v1/vaccination-histories/me/next-doses").header("Authorization", customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].maVacXin").value(otherVaccine.getMaVacXin()))
                .andExpect(jsonPath("$[0].quaHan").value(true))
                .andExpect(jsonPath("$[0].loaiBanGhi").value("KE_DON"))
                .andExpect(jsonPath("$[1].maVacXin").value(vaccine.getMaVacXin()))
                .andExpect(jsonPath("$[1].quaHan").value(false))
                .andExpect(jsonPath("$[1].giaBan").value(300000));

        mockMvc.perform(get("/api/v1/vaccination-histories/me/next-doses").header("Authorization", noRecordCustomerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/v1/vaccination-histories/me/next-doses").header("Authorization", doctorToken))
                .andExpect(status().isForbidden());
    }

    private LichSuTiemKeDon saveHistory(HoSoBenhAn hoSo, VacXin vacXin, LoaiBanGhi loai, LocalDateTime thoiGianTiem,
                                        KhoVacXin loKho, LocalDateTime thoiGianTiemTiepTheo) {
        return lichSuTiemKeDonRepository.save(LichSuTiemKeDon.builder()
                .hoSo(hoSo).vacXin(vacXin).loKho(loKho).loaiBanGhi(loai)
                .thoiGianTiem(thoiGianTiem).thoiGianTiemTiepTheo(thoiGianTiemTiepTheo).build());
    }

    private VacXin createVaccine(String ten) {
        return vacXinRepository.save(VacXin.builder()
                .tenVacXin(ten).hamLuong("0,5 ml/liều").giaBan(new BigDecimal("300000")).build());
    }

    private KhoVacXin createLot(VacXin vacXin, String soLo, int soLuong) {
        return khoVacXinRepository.save(KhoVacXin.builder()
                .vacXin(vacXin).soLo(soLo).ngayNhan(LocalDate.now().minusMonths(1))
                .hanSuDung(LocalDate.now().plusYears(1)).soLuongTon(soLuong).build());
    }

    private NguoiDung customer(TaiKhoan taiKhoan, String hoTen, String soDienThoai) {
        return nguoiDungRepository.save(NguoiDung.builder()
                .taiKhoan(taiKhoan).hoTen(hoTen).soDienThoai(soDienThoai).build());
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

    private static String recordJson(Long maNguoiDung, LocalDate ngayLap, String ghiChu) {
        return """
                {"maNguoiDung": %d, "ngayLap": %s, "ghiChu": %s}
                """.formatted(maNguoiDung, quoted(ngayLap), quoted(ghiChu));
    }

    private static String historyJson(Long maVacXin, LocalDateTime thoiGianTiem, String diaDiem,
                                      String phanUngSauTiem, LocalDateTime thoiGianTiemTiepTheo) {
        return """
                {"maVacXin": %d, "thoiGianTiem": %s, "diaDiem": %s, "phanUngSauTiem": %s, "thoiGianTiemTiepTheo": %s}
                """.formatted(maVacXin, quoted(thoiGianTiem), quoted(diaDiem), quoted(phanUngSauTiem),
                quoted(thoiGianTiemTiepTheo));
    }

    private static String quoted(Object value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}
