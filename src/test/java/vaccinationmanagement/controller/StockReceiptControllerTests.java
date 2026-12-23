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
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StockReceiptControllerTests {

    private static final LocalDate EXPIRY = LocalDate.now().plusYears(1);
    private static final String IDEMPOTENCY_KEY = "Idempotency-Key";
    private static final String REPLAYED = "Idempotent-Replayed";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VacXinRepository vacXinRepository;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private NhanVienRepository nhanVienRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private JwtService jwtService;

    private VacXin vaccine;
    private String warehouseToken;
    private String financeToken;

    @BeforeEach
    void setUp() {
        vaccine = vacXinRepository.save(VacXin.builder()
                .tenVacXin("JUnitKho Vaccine")
                .giaBan(new BigDecimal("300000"))
                .donViTinh("Liều")
                .build());
        warehouseToken = staffToken("junit_sr_kho", RoleNames.NV_KHO, "Kho Kiểm Thử", "079099991001");
        financeToken = staffToken("junit_sr_tc", RoleNames.NV_TAI_CHINH, "Tài Chính Kiểm Thử", "079099991002");
    }

    @Test
    void importCreatesLotReceiptAndVaccineStock() throws Exception {
        mockMvc.perform(post("/api/v1/stock-receipts/import").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(importJson("JK-001", EXPIRY, 100, "250000")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loaiPhieu").value("NHAP"))
                .andExpect(jsonPath("$.soLuong").value(100))
                .andExpect(jsonPath("$.thanhTien").value(25000000.0))
                .andExpect(jsonPath("$.soLo").value("JK-001"))
                .andExpect(jsonPath("$.soLuongTonHienTai").value(100))
                .andExpect(jsonPath("$.tenNhanVien").value("Kho Kiểm Thử"));

        mockMvc.perform(get("/api/v1/vaccines/{id}", vaccine.getMaVacXin()))
                .andExpect(jsonPath("$.soLuongTon").value(100))
                .andExpect(jsonPath("$.tinhTrang").value("CON_HANG"));
    }

    @Test
    void importingSameLotAddsToExistingStock() throws Exception {
        Long maLoKho = importLot("JK-002", 40);
        mockMvc.perform(post("/api/v1/stock-receipts/import").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(importJson("JK-002", EXPIRY, 60, "250000")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maLoKho").value(maLoKho))
                .andExpect(jsonPath("$.soLuongTonHienTai").value(100));

        mockMvc.perform(get("/api/v1/stock-receipts")
                        .param("maLoKho", maLoKho.toString())
                        .header("Authorization", warehouseToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void importingSameLotWithDifferentExpiryReturnsConflict() throws Exception {
        importLot("JK-003", 10);

        mockMvc.perform(post("/api/v1/stock-receipts/import").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(importJson("JK-003", EXPIRY.plusMonths(1), 10, "250000")))
                .andExpect(status().isConflict());
    }

    @Test
    void importingExpiredOrUnknownVaccineIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/stock-receipts/import").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(importJson("JK-004", LocalDate.now(), 10, "250000")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/stock-receipts/import").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maVacXin": %d, "soLo": "JK-005", "hanSuDung": "%s", "soLuong": 5, "donGiaNhap": 1}
                                """.formatted(Long.MAX_VALUE, EXPIRY)))
                .andExpect(status().isNotFound());
    }

    @Test
    void importWithInvalidDataReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/stock-receipts/import").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"soLo\": \"\", \"soLuong\": 0, \"donGiaNhap\": -5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.maVacXin").exists())
                .andExpect(jsonPath("$.errors.soLo").exists())
                .andExpect(jsonPath("$.errors.hanSuDung").exists())
                .andExpect(jsonPath("$.errors.soLuong").exists())
                .andExpect(jsonPath("$.errors.donGiaNhap").exists());
    }

    @Test
    void exportReducesStockAndRejectsMoreThanAvailable() throws Exception {
        Long maLoKho = importLot("JK-006", 50);

        mockMvc.perform(post("/api/v1/stock-receipts/export").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportJson(maLoKho, 20)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loaiPhieu").value("XUAT"))
                .andExpect(jsonPath("$.donGiaNhap").doesNotExist())
                .andExpect(jsonPath("$.soLuongTonHienTai").value(30));

        mockMvc.perform(post("/api/v1/stock-receipts/export").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportJson(maLoKho, 31)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Số lượng vắc xin trong lô không đủ (còn 30)"));

        mockMvc.perform(get("/api/v1/inventory-lots/{id}", maLoKho).header("Authorization", warehouseToken))
                .andExpect(jsonPath("$.soLuongTon").value(30));
    }

    @Test
    void searchStockReceiptsFiltersByTypeAndDate() throws Exception {
        Long maLoKho = importLot("JK-007", 15);
        mockMvc.perform(post("/api/v1/stock-receipts/export").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportJson(maLoKho, 5)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/stock-receipts")
                        .param("maVacXin", vaccine.getMaVacXin().toString())
                        .param("loaiPhieu", "XUAT")
                        .param("tuNgay", LocalDate.now().toString())
                        .param("denNgay", LocalDate.now().toString())
                        .header("Authorization", financeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].soLuong").value(5));

        mockMvc.perform(get("/api/v1/stock-receipts")
                        .param("maVacXin", vaccine.getMaVacXin().toString())
                        .param("denNgay", LocalDate.now().minusDays(1).toString())
                        .header("Authorization", financeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void repeatingImportWithSameKeyReturnsSameReceiptAndAddsStockOnce() throws Exception {
        String key = newKey();
        String body = importJson("JK-IDEM-1", EXPIRY, 70, "250000");

        String first = mockMvc.perform(post("/api/v1/stock-receipts/import").header(IDEMPOTENCY_KEY, key)
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string(REPLAYED, "false"))
                .andExpect(jsonPath("$.soLuongTonHienTai").value(70))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Number maPhieuKho = JsonPath.read(first, "$.maPhieuKho");

        mockMvc.perform(post("/api/v1/stock-receipts/import").header(IDEMPOTENCY_KEY, key)
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string(REPLAYED, "true"))
                .andExpect(jsonPath("$.maPhieuKho").value(maPhieuKho.longValue()))
                .andExpect(jsonPath("$.soLuongTonHienTai").value(70));

        Number maLoKho = JsonPath.read(first, "$.maLoKho");
        mockMvc.perform(get("/api/v1/stock-receipts")
                        .param("maLoKho", String.valueOf(maLoKho.longValue()))
                        .header("Authorization", warehouseToken))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void repeatingExportWithSameKeyDeductsStockOnce() throws Exception {
        Long maLoKho = importLot("JK-IDEM-2", 50);
        String key = newKey();

        for (String expectedReplay : new String[]{"false", "true", "true"}) {
            mockMvc.perform(post("/api/v1/stock-receipts/export").header(IDEMPOTENCY_KEY, key)
                            .header("Authorization", warehouseToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(exportJson(maLoKho, 20)))
                    .andExpect(status().isCreated())
                    .andExpect(header().string(REPLAYED, expectedReplay))
                    .andExpect(jsonPath("$.soLuongTonHienTai").value(30));
        }

        mockMvc.perform(get("/api/v1/inventory-lots/{id}", maLoKho).header("Authorization", warehouseToken))
                .andExpect(jsonPath("$.soLuongTon").value(30));
    }

    @Test
    void reusingKeyForDifferentRequestReturnsConflict() throws Exception {
        Long maLoKho = importLot("JK-IDEM-3", 50);
        String key = newKey();
        mockMvc.perform(post("/api/v1/stock-receipts/export").header(IDEMPOTENCY_KEY, key)
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportJson(maLoKho, 10)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/stock-receipts/export").header(IDEMPOTENCY_KEY, key)
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportJson(maLoKho, 11)))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/stock-receipts/import").header(IDEMPOTENCY_KEY, key)
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(importJson("JK-IDEM-3", EXPIRY, 10, "250000")))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/inventory-lots/{id}", maLoKho).header("Authorization", warehouseToken))
                .andExpect(jsonPath("$.soLuongTon").value(40));
    }

    @Test
    void missingOrInvalidIdempotencyKeyReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/stock-receipts/import")
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(importJson("JK-IDEM-4", EXPIRY, 10, "250000")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Thiếu header 'Idempotency-Key'"));

        mockMvc.perform(post("/api/v1/stock-receipts/export").header(IDEMPOTENCY_KEY, "ngắn")
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportJson(1L, 1)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void otherStaffCannotImportOrViewReceipts() throws Exception {
        String medicalToken = staffToken("junit_sr_yte", RoleNames.NV_Y_TE, "Y Tế Kiểm Thử", "079099991003");

        mockMvc.perform(post("/api/v1/stock-receipts/import").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", medicalToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(importJson("JK-008", EXPIRY, 10, "1")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/stock-receipts").header("Authorization", medicalToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void financeViewsReceiptsButCannotImportOrExport() throws Exception {
        Long maLoKho = importLot("JK-009", 10);

        mockMvc.perform(post("/api/v1/stock-receipts/import").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(importJson("JK-009", EXPIRY, 5, "1")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/stock-receipts/export").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportJson(maLoKho, 1)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/stock-receipts")
                        .param("maLoKho", maLoKho.toString())
                        .header("Authorization", financeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    private static String newKey() {
        return UUID.randomUUID().toString();
    }

    private Long importLot(String soLo, int soLuong) throws Exception {
        String body = mockMvc.perform(post("/api/v1/stock-receipts/import").header(IDEMPOTENCY_KEY, newKey())
                        .header("Authorization", warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(importJson(soLo, EXPIRY, soLuong, "250000")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.maLoKho")).longValue();
    }

    private String staffToken(String username, String roleName, String hoTen, String cmnd) {
        TaiKhoan taiKhoan = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(roleName).orElseThrow())
                .tenDangNhap(username)
                .matKhau("not-used")
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
        nhanVienRepository.save(NhanVien.builder().taiKhoan(taiKhoan).hoTen(hoTen).cmnd(cmnd).build());
        return "Bearer " + jwtService.generateAccessToken(taiKhoan);
    }

    private String importJson(String soLo, LocalDate hanSuDung, int soLuong, String donGia) {
        return """
                {"maVacXin": %d, "soLo": "%s", "hanSuDung": "%s", "soLuong": %d, "donGiaNhap": %s}
                """.formatted(vaccine.getMaVacXin(), soLo, hanSuDung, soLuong, donGia);
    }

    private static String exportJson(Long maLoKho, int soLuong) {
        return """
                {"maLoKho": %d, "soLuong": %d}
                """.formatted(maLoKho, soLuong);
    }
}
