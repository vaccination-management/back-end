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
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerTransactionControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VacXinRepository vacXinRepository;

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
    private VacXin unpricedVaccine;
    private NguoiDung customer;
    private NguoiDung otherCustomer;
    private String customerToken;
    private String financeToken;
    private String supportToken;

    @BeforeEach
    void setUp() {
        vaccine = createVaccine("JUnitGDKH Vaccine", new BigDecimal("356000"));
        otherVaccine = createVaccine("JUnitGDKH Vaccine Khác", new BigDecimal("220000"));
        unpricedVaccine = createVaccine("JUnitGDKH Vaccine Chưa Giá", null);

        TaiKhoan customerAccount = account("junit_gdkh_khach", RoleNames.NGUOI_DUNG);
        customer = nguoiDungRepository.save(NguoiDung.builder()
                .taiKhoan(customerAccount).hoTen("Khách Thanh Toán").soDienThoai("0999000971").build());
        otherCustomer = nguoiDungRepository.save(NguoiDung.builder()
                .hoTen("Khách Vãng Lai Thanh Toán").soDienThoai("0999000972").build());

        customerToken = bearer(customerAccount);
        financeToken = bearer(staff("junit_gdkh_taichinh", RoleNames.NV_TAI_CHINH, "079099997001").getTaiKhoan());
        supportToken = bearer(staff("junit_gdkh_hotro", RoleNames.NV_HO_TRO, "079099997002").getTaiKhoan());
    }

    @Test
    void cashierCreatesTransactionWithComputedTotalAndGeneratedInvoice() throws Exception {
        mockMvc.perform(post("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(customer.getMaNguoiDung(), vaccine.getMaVacXin(), null, null, 2, null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maHoaDon").value(matchesPattern("HDKH-\\d{4}-\\d{6}")))
                .andExpect(jsonPath("$.gia").value(712000))
                .andExpect(jsonPath("$.donGia").value(356000))
                .andExpect(jsonPath("$.soLuong").value(2))
                .andExpect(jsonPath("$.soDienThoai").value("0999000971"))
                .andExpect(jsonPath("$.ngayGiaoDich").isNotEmpty())
                .andExpect(jsonPath("$.tenNhanVien").value("Nhân Viên junit_gdkh_taichinh"));

        mockMvc.perform(post("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(otherCustomer.getMaNguoiDung(), vaccine.getMaVacXin(),
                                "JUNIT-HD-01", null, null, new BigDecimal("300000"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maHoaDon").value("JUNIT-HD-01"))
                .andExpect(jsonPath("$.soLuong").value(1))
                .andExpect(jsonPath("$.gia").value(300000));
    }

    @Test
    void cashierLooksUpCustomersWithoutReadingFullProfiles() throws Exception {
        mockMvc.perform(get("/api/v1/customer-transactions/lookups/customers").header("Authorization", financeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.maNguoiDung == " + customer.getMaNguoiDung() + ")].hoTen")
                        .value("Khách Thanh Toán"))
                .andExpect(jsonPath("$[?(@.maNguoiDung == " + otherCustomer.getMaNguoiDung() + ")].soDienThoai")
                        .value("0999000972"))
                .andExpect(jsonPath("$[0].ngaySinh").doesNotExist())
                .andExpect(jsonPath("$[0].diaChi").doesNotExist());

        mockMvc.perform(get("/api/v1/users").header("Authorization", financeToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/customer-transactions/lookups/customers").header("Authorization", supportToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/customer-transactions/lookups/customers").header("Authorization", customerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/customer-transactions/lookups/customers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void transactionCarriesAddressAndGuardianForTheReceipt() throws Exception {
        NguoiDung child = nguoiDungRepository.save(NguoiDung.builder()
                .hoTen("Bé Biên Lai").soDienThoai("0999000973")
                .diaChi("12 Đường Kiểm Thử, TP.HCM").nguoiGiamHo("Mẹ Kiểm Thử").build());
        String body = mockMvc.perform(post("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(child.getMaNguoiDung(), vaccine.getMaVacXin(), null, null, 1, null)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long id = Long.valueOf(body.replaceAll("(?s).*\"maGiaoDich\":(\\d+).*", "$1"));

        mockMvc.perform(get("/api/v1/customer-transactions/{id}", id).header("Authorization", financeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenNguoiDung").value("Bé Biên Lai"))
                .andExpect(jsonPath("$.diaChi").value("12 Đường Kiểm Thử, TP.HCM"))
                .andExpect(jsonPath("$.nguoiGiamHo").value("Mẹ Kiểm Thử"));
    }

    @Test
    void createValidatesInput() throws Exception {
        createTransaction("JUNIT-HD-DUP", customer, vaccine);

        mockMvc.perform(post("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(customer.getMaNguoiDung(), vaccine.getMaVacXin(),
                                "junit-hd-dup", null, 1, null)))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(customer.getMaNguoiDung(), unpricedVaccine.getMaVacXin(),
                                null, null, 1, null)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(customer.getMaNguoiDung(), unpricedVaccine.getMaVacXin(),
                                null, null, 1, new BigDecimal("150000"))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(customer.getMaNguoiDung(), vaccine.getMaVacXin(), null,
                                LocalDateTime.now().plusDays(1).withNano(0), 1, null)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(customer.getMaNguoiDung(), vaccine.getMaVacXin(), null, null, 0, null)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(-1L, vaccine.getMaVacXin(), null, null, 1, null)))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/customer-transactions")
                        .header("Authorization", supportToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(customer.getMaNguoiDung(), vaccine.getMaVacXin(), null, null, 1, null)))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateKeepsOrRecomputesTotal() throws Exception {
        Long id = createTransaction("JUNIT-HD-UPD", customer, vaccine);

        mockMvc.perform(put("/api/v1/customer-transactions/{id}", id)
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(customer.getMaNguoiDung(), vaccine.getMaVacXin(), null, null, 1,
                                new BigDecimal("320000"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gia").value(320000))
                .andExpect(jsonPath("$.maHoaDon").value("JUNIT-HD-UPD"));

        mockMvc.perform(put("/api/v1/customer-transactions/{id}", id)
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(customer.getMaNguoiDung(), vaccine.getMaVacXin(), null, null, 1, null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gia").value(320000));

        mockMvc.perform(put("/api/v1/customer-transactions/{id}", id)
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(otherCustomer.getMaNguoiDung(), otherVaccine.getMaVacXin(),
                                "JUNIT-HD-UPD-2", null, 3, null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gia").value(660000))
                .andExpect(jsonPath("$.tenVacXin").value("JUnitGDKH Vaccine Khác"))
                .andExpect(jsonPath("$.maNguoiDung").value(otherCustomer.getMaNguoiDung()))
                .andExpect(jsonPath("$.maHoaDon").value("JUNIT-HD-UPD-2"));

        createTransaction("JUNIT-HD-OTHER", customer, vaccine);
        mockMvc.perform(put("/api/v1/customer-transactions/{id}", id)
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(customer.getMaNguoiDung(), vaccine.getMaVacXin(),
                                "JUNIT-HD-OTHER", null, 1, null)))
                .andExpect(status().isConflict());
    }

    @Test
    void financeSearchesAndCustomerSeesOnlyOwnTransactions() throws Exception {
        Long id = createTransaction("JUNIT-HD-SEARCH", customer, vaccine);
        createTransaction("JUNIT-HD-SEARCH-2", otherCustomer, otherVaccine);

        mockMvc.perform(get("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .param("keyword", "0999000971"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].maGiaoDich").value(id));

        mockMvc.perform(get("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .param("keyword", "junit-hd-search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));

        mockMvc.perform(get("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .param("keyword", "JUNIT-HD-SEARCH")
                        .param("maVacXin", otherVaccine.getMaVacXin().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        mockMvc.perform(get("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .param("sort", "maHoaDon"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/customer-transactions/{id}", id).header("Authorization", financeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenNguoiDung").value("Khách Thanh Toán"));

        mockMvc.perform(get("/api/v1/customer-transactions/me").header("Authorization", customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].maHoaDon").value("JUNIT-HD-SEARCH"));

        mockMvc.perform(get("/api/v1/customer-transactions/{id}", id).header("Authorization", customerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteIsSoftAndFreesInvoiceNumber() throws Exception {
        Long id = createTransaction("JUNIT-HD-DEL", customer, vaccine);

        mockMvc.perform(delete("/api/v1/customer-transactions/{id}", id).header("Authorization", supportToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/customer-transactions/{id}", id).header("Authorization", financeToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/customer-transactions/{id}", id).header("Authorization", financeToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/customer-transactions/me").header("Authorization", customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));

        createTransaction("JUNIT-HD-DEL", customer, vaccine);
    }

    private Long createTransaction(String maHoaDon, NguoiDung nguoiDung, VacXin vacXin) throws Exception {
        String body = mockMvc.perform(post("/api/v1/customer-transactions")
                        .header("Authorization", financeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(nguoiDung.getMaNguoiDung(), vacXin.getMaVacXin(), maHoaDon, null, 1, null)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(body, "$.maGiaoDich")).longValue();
    }

    private VacXin createVaccine(String ten, BigDecimal giaBan) {
        return vacXinRepository.save(VacXin.builder().tenVacXin(ten).giaBan(giaBan).donViTinh("Liều").build());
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

    private static String transactionJson(Long maNguoiDung, Long maVacXin, String maHoaDon, LocalDateTime ngayGiaoDich,
                                          Integer soLuong, BigDecimal gia) {
        return """
                {"maNguoiDung": %d, "maVacXin": %d, "maHoaDon": %s, "ngayGiaoDich": %s, "soLuong": %s, "gia": %s}
                """.formatted(maNguoiDung, maVacXin, quoted(maHoaDon), quoted(ngayGiaoDich), soLuong, gia);
    }

    private static String quoted(Object value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}
