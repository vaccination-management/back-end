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
import vaccinationmanagement.entity.NhaCungCap;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.NhaCungCapRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SupplierTransactionControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NhaCungCapRepository nhaCungCapRepository;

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

    private NhaCungCap supplier;
    private NhaCungCap otherSupplier;
    private VacXin vaccine;
    private String financeToken;

    @BeforeEach
    void setUp() {
        supplier = nhaCungCapRepository.save(NhaCungCap.builder().tenNhaCungCap("JUnitGD Nhà Cung Cấp A").build());
        otherSupplier = nhaCungCapRepository.save(NhaCungCap.builder().tenNhaCungCap("JUnitGD Nhà Cung Cấp B").build());
        vaccine = vacXinRepository.save(VacXin.builder()
                .tenVacXin("JUnitGD Vaccine")
                .giaBan(new BigDecimal("400000"))
                .build());
        TaiKhoan finance = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(RoleNames.NV_TAI_CHINH).orElseThrow())
                .tenDangNhap("junit_gd_tc")
                .matKhau("not-used")
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
        nhanVienRepository.save(NhanVien.builder().taiKhoan(finance).hoTen("Thu Ngân Kiểm Thử").cmnd("079099992001").build());
        financeToken = "Bearer " + jwtService.generateAccessToken(finance);
    }

    @Test
    void createTransactionComputesUnitPriceAndRecordsStaff() throws Exception {
        mockMvc.perform(post("/api/v1/supplier-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(supplier.getMaNhaCungCap(), "JUNITGD-0001", 200, "56000000")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maHoaDon").value("JUNITGD-0001"))
                .andExpect(jsonPath("$.gia").value(56000000))
                .andExpect(jsonPath("$.donGia").value(280000.0))
                .andExpect(jsonPath("$.tenNhaCungCap").value("JUnitGD Nhà Cung Cấp A"))
                .andExpect(jsonPath("$.tenVacXin").value("JUnitGD Vaccine"))
                .andExpect(jsonPath("$.tenNhanVien").value("Thu Ngân Kiểm Thử"))
                .andExpect(jsonPath("$.ngayGiaoDich").isNotEmpty());
    }

    @Test
    void duplicateInvoiceNumberReturnsConflict() throws Exception {
        createTransaction(supplier.getMaNhaCungCap(), "JUNITGD-0002");

        mockMvc.perform(post("/api/v1/supplier-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(otherSupplier.getMaNhaCungCap(), "junitgd-0002", 10, "1000000")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Mã hóa đơn đã tồn tại"));
    }

    @Test
    void createTransactionWithInvalidDataReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/supplier-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maHoaDon\": \"\", \"soLuong\": 0, \"gia\": -1, \"ngayGiaoDich\": \"2999-01-01T00:00:00\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.maNhaCungCap").exists())
                .andExpect(jsonPath("$.errors.maVacXin").exists())
                .andExpect(jsonPath("$.errors.maHoaDon").exists())
                .andExpect(jsonPath("$.errors.soLuong").exists())
                .andExpect(jsonPath("$.errors.gia").exists())
                .andExpect(jsonPath("$.errors.ngayGiaoDich").exists());
    }

    @Test
    void createTransactionWithUnknownSupplierReturnsNotFound() throws Exception {
        mockMvc.perform(post("/api/v1/supplier-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(Long.MAX_VALUE, "JUNITGD-0003", 10, "1000000")))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchTransactionsBySupplierAndDate() throws Exception {
        createTransaction(supplier.getMaNhaCungCap(), "JUNITGD-0004");
        createTransaction(otherSupplier.getMaNhaCungCap(), "JUNITGD-0005");

        mockMvc.perform(get("/api/v1/supplier-transactions")
                        .param("maNhaCungCap", otherSupplier.getMaNhaCungCap().toString())
                        .param("tuNgay", LocalDate.now().toString())
                        .param("denNgay", LocalDate.now().toString())
                        .header("Authorization", financeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].maHoaDon").value("JUNITGD-0005"));

        mockMvc.perform(get("/api/v1/supplier-transactions")
                        .param("keyword", "junitgd")
                        .header("Authorization", financeToken))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void updateTransactionChangesSupplierAndAmount() throws Exception {
        Long id = createTransaction(supplier.getMaNhaCungCap(), "JUNITGD-0006");

        mockMvc.perform(put("/api/v1/supplier-transactions/{id}", id)
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(otherSupplier.getMaNhaCungCap(), "JUNITGD-0006", 50, "15000000")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenNhaCungCap").value("JUnitGD Nhà Cung Cấp B"))
                .andExpect(jsonPath("$.donGia").value(300000.0));
    }

    @Test
    void transactionOfDeletedSupplierCanStillBeUpdated() throws Exception {
        Long id = createTransaction(supplier.getMaNhaCungCap(), "JUNITGD-0007");
        supplier.setThoiGianXoa(LocalDateTime.now());

        mockMvc.perform(put("/api/v1/supplier-transactions/{id}", id)
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(supplier.getMaNhaCungCap(), "JUNITGD-0007", 20, "6000000")))
                .andExpect(status().isOk());
    }

    @Test
    void deletedTransactionIsHidden() throws Exception {
        Long id = createTransaction(supplier.getMaNhaCungCap(), "JUNITGD-0008");

        mockMvc.perform(delete("/api/v1/supplier-transactions/{id}", id).header("Authorization", financeToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/supplier-transactions/{id}", id).header("Authorization", financeToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void warehouseStaffCannotAccessTransactions() throws Exception {
        TaiKhoan warehouse = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(RoleNames.NV_KHO).orElseThrow())
                .tenDangNhap("junit_gd_kho")
                .matKhau("not-used")
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());

        mockMvc.perform(get("/api/v1/supplier-transactions")
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(warehouse)))
                .andExpect(status().isForbidden());
    }

    private Long createTransaction(Long maNhaCungCap, String maHoaDon) throws Exception {
        String body = mockMvc.perform(post("/api/v1/supplier-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(maNhaCungCap, maHoaDon, 100, "30000000")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.maGiaoDich")).longValue();
    }

    private String transactionJson(Long maNhaCungCap, String maHoaDon, int soLuong, String gia) {
        return """
                {"maNhaCungCap": %d, "maVacXin": %d, "maHoaDon": "%s", "soLuong": %d, "gia": %s}
                """.formatted(maNhaCungCap, vaccine.getMaVacXin(), maHoaDon, soLuong, gia);
    }
}
