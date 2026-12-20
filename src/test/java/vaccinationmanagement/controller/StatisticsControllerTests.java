package vaccinationmanagement.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.entity.DangKyTiem;
import vaccinationmanagement.entity.GiaoDichKhachHang;
import vaccinationmanagement.entity.GiaoDichNhaCungCap;
import vaccinationmanagement.entity.HoSoBenhAn;
import vaccinationmanagement.entity.KhoVacXin;
import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.NhaCungCap;
import vaccinationmanagement.entity.PhanHoiSauTiem;
import vaccinationmanagement.entity.PhieuNhapXuatKho;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.ThacMacTuVan;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;
import vaccinationmanagement.entity.enumeration.LoaiPhieu;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.repository.DangKyTiemRepository;
import vaccinationmanagement.repository.GiaoDichKhachHangRepository;
import vaccinationmanagement.repository.GiaoDichNhaCungCapRepository;
import vaccinationmanagement.repository.HoSoBenhAnRepository;
import vaccinationmanagement.repository.KhoVacXinRepository;
import vaccinationmanagement.repository.LichSuTiemKeDonRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhaCungCapRepository;
import vaccinationmanagement.repository.PhanHoiSauTiemRepository;
import vaccinationmanagement.repository.PhieuNhapXuatKhoRepository;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.ThacMacTuVanRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.security.RoleNames;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StatisticsControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VacXinRepository vacXinRepository;

    @Autowired
    private KhoVacXinRepository khoVacXinRepository;

    @Autowired
    private PhieuNhapXuatKhoRepository phieuNhapXuatKhoRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private HoSoBenhAnRepository hoSoBenhAnRepository;

    @Autowired
    private LichSuTiemKeDonRepository lichSuTiemKeDonRepository;

    @Autowired
    private DangKyTiemRepository dangKyTiemRepository;

    @Autowired
    private GiaoDichKhachHangRepository giaoDichKhachHangRepository;

    @Autowired
    private GiaoDichNhaCungCapRepository giaoDichNhaCungCapRepository;

    @Autowired
    private NhaCungCapRepository nhaCungCapRepository;

    @Autowired
    private PhanHoiSauTiemRepository phanHoiSauTiemRepository;

    @Autowired
    private ThacMacTuVanRepository thacMacTuVanRepository;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private JwtService jwtService;

    private VacXin vaccineA;
    private VacXin vaccineB;
    private NguoiDung customer;
    private NguoiDung otherCustomer;
    private String adminToken;
    private String financeToken;
    private String doctorToken;
    private String warehouseToken;
    private String supportToken;

    @BeforeEach
    void setUp() {
        vaccineA = createVaccine("JUnitTK Vaccine A");
        vaccineB = createVaccine("JUnitTK Vaccine B");
        customer = nguoiDungRepository.save(NguoiDung.builder().hoTen("Khách Thống Kê").soDienThoai("0999000991").build());
        otherCustomer = nguoiDungRepository.save(NguoiDung.builder().hoTen("Khách Thống Kê 2").soDienThoai("0999000992").build());
        adminToken = bearer(RoleNames.ADMIN, "junit_tk_admin");
        financeToken = bearer(RoleNames.NV_TAI_CHINH, "junit_tk_taichinh");
        doctorToken = bearer(RoleNames.NV_Y_TE, "junit_tk_bs");
        warehouseToken = bearer(RoleNames.NV_KHO, "junit_tk_kho");
        supportToken = bearer(RoleNames.NV_HO_TRO, "junit_tk_hotro");
    }

    @Test
    void revenueIsGroupedByPeriodWithEmptyPeriodsFilled() throws Exception {
        saveCustomerTransaction(vaccineA, LocalDateTime.of(2001, 3, 5, 10, 0), 1, "300000", false);
        saveCustomerTransaction(vaccineB, LocalDateTime.of(2001, 3, 5, 15, 0), 2, "200000", false);
        saveCustomerTransaction(vaccineA, LocalDateTime.of(2001, 5, 10, 9, 0), 1, "100000", false);
        saveCustomerTransaction(vaccineA, LocalDateTime.of(2001, 3, 6, 9, 0), 1, "999000", true);
        NhaCungCap supplier = nhaCungCapRepository.save(NhaCungCap.builder().tenNhaCungCap("JUnitTK Nhà cung cấp").build());
        giaoDichNhaCungCapRepository.save(GiaoDichNhaCungCap.builder()
                .nhaCungCap(supplier).vacXin(vaccineA).maHoaDon("JUNIT-TK-NCC-1")
                .ngayGiaoDich(LocalDateTime.of(2001, 3, 20, 8, 0)).soLuong(10).gia(new BigDecimal("50000")).build());
        giaoDichKhachHangRepository.flush();

        String body = getJson("/api/v1/statistics/revenue?tuNgay=2001-03-01&denNgay=2001-05-31&nhomTheo=THANG",
                financeToken);
        assertAmount(body, "$.tongDoanhThu", "600000");
        assertAmount(body, "$.tongChiPhi", "50000");
        assertAmount(body, "$.chenhLech", "550000");
        assertThat((Integer) JsonPath.read(body, "$.soGiaoDich")).isEqualTo(3);
        assertThat((List<String>) JsonPath.read(body, "$.theoKy[*].ky")).containsExactly("2001-03", "2001-04", "2001-05");
        assertAmount(body, "$.theoKy[0].doanhThu", "500000");
        assertAmount(body, "$.theoKy[0].chiPhi", "50000");
        assertAmount(body, "$.theoKy[1].doanhThu", "0");
        assertAmount(body, "$.theoKy[2].doanhThu", "100000");
        assertThat((String) JsonPath.read(body, "$.theoKy[1].tuNgay")).isEqualTo("2001-04-01");
        assertThat((String) JsonPath.read(body, "$.theoKy[1].denNgay")).isEqualTo("2001-04-30");
        assertThat((Integer) JsonPath.read(body, "$.theoVacXin[0].maVacXin")).isEqualTo(vaccineA.getMaVacXin().intValue());
        assertAmount(body, "$.theoVacXin[0].doanhThu", "400000");
        assertThat((Integer) JsonPath.read(body, "$.theoVacXin[1].soLuong")).isEqualTo(2);

        String byDay = getJson("/api/v1/statistics/revenue?tuNgay=2001-03-05&denNgay=2001-03-06", adminToken);
        assertThat((String) JsonPath.read(byDay, "$.nhomTheo")).isEqualTo("NGAY");
        assertThat((List<String>) JsonPath.read(byDay, "$.theoKy[*].ky")).containsExactly("2001-03-05", "2001-03-06");
        assertAmount(byDay, "$.theoKy[1].doanhThu", "0");

        String byYear = getJson("/api/v1/statistics/revenue?tuNgay=2001-02-15&denNgay=2001-12-31&nhomTheo=NAM", adminToken);
        assertThat((List<String>) JsonPath.read(byYear, "$.theoKy[*].ky")).containsExactly("2001");
        assertThat((String) JsonPath.read(byYear, "$.theoKy[0].tuNgay")).isEqualTo("2001-02-15");
    }

    @Test
    void revenueValidatesRangeAndRoles() throws Exception {
        mockMvc.perform(get("/api/v1/statistics/revenue?tuNgay=2001-03-10&denNgay=2001-03-01")
                        .header("Authorization", financeToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/statistics/revenue?tuNgay=2000-01-01&denNgay=2001-12-31&nhomTheo=NGAY")
                        .header("Authorization", financeToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/statistics/revenue?tuNgay=2000-01-01&denNgay=2001-12-31&nhomTheo=THANG")
                        .header("Authorization", financeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.theoKy", hasSize(24)));
        mockMvc.perform(get("/api/v1/statistics/revenue?nhomTheo=TUAN").header("Authorization", financeToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/statistics/revenue").header("Authorization", doctorToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/statistics/revenue").header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tuNgay").value(LocalDate.now().withDayOfMonth(1).toString()))
                .andExpect(jsonPath("$.denNgay").value(LocalDate.now().toString()));
    }

    @Test
    void vaccinationStatisticsCountShotsCustomersRegistrationsAndFeedback() throws Exception {
        HoSoBenhAn record = hoSoBenhAnRepository.save(HoSoBenhAn.builder().nguoiDung(customer).build());
        HoSoBenhAn otherRecord = hoSoBenhAnRepository.save(HoSoBenhAn.builder().nguoiDung(otherCustomer).build());
        saveShot(record, vaccineA, LoaiBanGhi.TIEM, LocalDateTime.of(2001, 3, 5, 9, 0), false);
        saveShot(record, vaccineA, LoaiBanGhi.TIEM, LocalDateTime.of(2001, 3, 5, 9, 0), false);
        saveShot(record, vaccineB, LoaiBanGhi.TIEM, LocalDateTime.of(2001, 3, 7, 9, 0), false);
        saveShot(otherRecord, vaccineB, LoaiBanGhi.TIEM, LocalDateTime.of(2001, 3, 7, 10, 0), false);
        saveShot(record, vaccineA, LoaiBanGhi.KE_DON, LocalDateTime.of(2001, 3, 5, 9, 0), false);
        saveShot(record, vaccineB, LoaiBanGhi.TIEM, LocalDateTime.of(2001, 3, 6, 9, 0), true);
        saveRegistration(TrangThaiDangKy.CHO_XAC_NHAN, LocalDateTime.of(2001, 3, 6, 8, 0));
        saveRegistration(TrangThaiDangKy.DA_HUY, LocalDateTime.of(2001, 3, 6, 9, 0));
        saveRegistration(TrangThaiDangKy.DA_HUY, LocalDateTime.of(2001, 4, 1, 9, 0));
        phanHoiSauTiemRepository.save(PhanHoiSauTiem.builder().nguoiDung(customer).vacXin(vaccineA)
                .ketQuaTrieuChung("Sốt nhẹ").ngayGui(LocalDateTime.of(2001, 3, 8, 20, 0)).build());
        lichSuTiemKeDonRepository.flush();

        String body = getJson("/api/v1/statistics/vaccinations?tuNgay=2001-03-05&denNgay=2001-03-08", doctorToken);
        assertThat((Integer) JsonPath.read(body, "$.tongMuiTiem")).isEqualTo(4);
        assertThat((Integer) JsonPath.read(body, "$.soNguoiDuocTiem")).isEqualTo(2);
        assertThat((Integer) JsonPath.read(body, "$.soPhanHoiSauTiem")).isEqualTo(1);
        assertThat((List<Integer>) JsonPath.read(body, "$.theoKy[*].soMuiTiem")).containsExactly(2, 0, 2, 0);
        assertThat((List<Integer>) JsonPath.read(body, "$.theoVacXin[*].soMuiTiem")).containsExactly(2, 2);
        assertThat((List<Map<String, Object>>) JsonPath.read(body, "$.dangKyTheoTrangThai"))
                .hasSize(TrangThaiDangKy.values().length);
        assertThat((List<Integer>) JsonPath.read(body, "$.dangKyTheoTrangThai[?(@.trangThai == 'CHO_XAC_NHAN')].soLuong"))
                .containsExactly(1);
        assertThat((List<Integer>) JsonPath.read(body, "$.dangKyTheoTrangThai[?(@.trangThai == 'DA_HUY')].soLuong"))
                .containsExactly(1);
        assertThat((List<Integer>) JsonPath.read(body, "$.dangKyTheoTrangThai[?(@.trangThai == 'DA_TIEM')].soLuong"))
                .containsExactly(0);

        String byMonth = getJson("/api/v1/statistics/vaccinations?tuNgay=2001-03-01&denNgay=2001-03-31&nhomTheo=THANG",
                financeToken);
        assertThat((List<Integer>) JsonPath.read(byMonth, "$.theoKy[*].soMuiTiem")).containsExactly(4);

        mockMvc.perform(get("/api/v1/statistics/vaccinations").header("Authorization", warehouseToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void inventoryStatisticsSummarizeStockAndMovementsPerVaccine() throws Exception {
        LocalDate homNay = LocalDate.now();
        KhoVacXin longLot = saveLot(vaccineA, "JTK-LONG", 7, homNay.plusYears(1), false);
        saveLot(vaccineA, "JTK-SOON", 3, homNay.plusDays(10), false);
        saveLot(vaccineA, "JTK-EXPIRED", 5, homNay.minusDays(1), false);
        saveLot(vaccineA, "JTK-EMPTY", 0, homNay.plusYears(1), false);
        saveLot(vaccineA, "JTK-DELETED", 100, homNay.plusYears(1), true);
        saveReceipt(longLot, LoaiPhieu.NHAP, 20, "JUNIT-TK-NHAP");
        saveReceipt(longLot, LoaiPhieu.XUAT, 4, "JUNIT-TK-XUAT");
        khoVacXinRepository.flush();

        String body = getJson("/api/v1/statistics/inventory?tuNgay=2001-03-01&denNgay=2001-03-31"
                + "&nguongSapHet=5&soNgaySapHetHan=15", warehouseToken);
        String rowA = "$.vacXin[?(@.maVacXin == " + vaccineA.getMaVacXin() + ")]";
        String rowB = "$.vacXin[?(@.maVacXin == " + vaccineB.getMaVacXin() + ")]";
        assertThat((List<Integer>) JsonPath.read(body, rowA + ".tonKhaDung")).containsExactly(10);
        assertThat((List<Integer>) JsonPath.read(body, rowA + ".tonHetHan")).containsExactly(5);
        assertThat((List<Integer>) JsonPath.read(body, rowA + ".soLoKhaDung")).containsExactly(2);
        assertThat((List<String>) JsonPath.read(body, rowA + ".hanSuDungGanNhat"))
                .containsExactly(homNay.plusDays(10).toString());
        assertThat((List<String>) JsonPath.read(body, rowA + ".tinhTrang")).containsExactly("CON_HANG");
        assertThat((List<Integer>) JsonPath.read(body, rowA + ".soLuongNhap")).containsExactly(20);
        assertThat((List<Integer>) JsonPath.read(body, rowA + ".soLuongXuat")).containsExactly(4);
        assertThat((List<Integer>) JsonPath.read(body, rowB + ".tonKhaDung")).containsExactly(0);
        assertThat((List<String>) JsonPath.read(body, rowB + ".tinhTrang")).containsExactly("HET_HANG");
        assertThat((List<Object>) JsonPath.read(body, rowB + ".hanSuDungGanNhat")).containsExactly((Object) null);
        assertThat((Integer) JsonPath.read(body, "$.tongNhap")).isEqualTo(20);
        assertThat((Integer) JsonPath.read(body, "$.tongXuat")).isEqualTo(4);
        assertThat((Integer) JsonPath.read(body, "$.nguongSapHet")).isEqualTo(5);
        assertThat((Integer) JsonPath.read(body, "$.soNgaySapHetHan")).isEqualTo(15);

        mockMvc.perform(get("/api/v1/statistics/inventory?soNgaySapHetHan=0").header("Authorization", warehouseToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/statistics/inventory").header("Authorization", financeToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/statistics/inventory").header("Authorization", supportToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void overviewReflectsTodayActivity() throws Exception {
        String before = getJson("/api/v1/statistics/overview", adminToken);

        HoSoBenhAn record = hoSoBenhAnRepository.save(HoSoBenhAn.builder().nguoiDung(customer).build());
        saveShot(record, vaccineA, LoaiBanGhi.TIEM, LocalDateTime.now().withNano(0), false);
        saveCustomerTransaction(vaccineA, LocalDateTime.now().withNano(0), 1, "123000", false);
        thacMacTuVanRepository.save(ThacMacTuVan.builder()
                .email("junit_tk@example.com").noiDungCauHoi("JUnitTK câu hỏi").ngayTao(LocalDateTime.now()).build());
        nguoiDungRepository.save(NguoiDung.builder().hoTen("Khách Thống Kê 3").soDienThoai("0999000993").build());
        lichSuTiemKeDonRepository.flush();

        String after = getJson("/api/v1/statistics/overview", adminToken);
        assertThat(number(after, "$.soMuiTiemHomNay") - number(before, "$.soMuiTiemHomNay")).isEqualTo(1);
        assertThat(number(after, "$.soMuiTiemThangNay") - number(before, "$.soMuiTiemThangNay")).isEqualTo(1);
        assertThat(amount(after, "$.doanhThuHomNay").subtract(amount(before, "$.doanhThuHomNay")))
                .isEqualByComparingTo("123000");
        assertThat(number(after, "$.soCauHoiChuaTraLoi") - number(before, "$.soCauHoiChuaTraLoi")).isEqualTo(1);
        assertThat(number(after, "$.soKhachHang") - number(before, "$.soKhachHang")).isEqualTo(1);
        assertThat(number(after, "$.soVacXin")).isGreaterThanOrEqualTo(2);
        assertThat(number(after, "$.soVacXinHetHang")).isGreaterThanOrEqualTo(2);

        mockMvc.perform(get("/api/v1/statistics/overview").header("Authorization", financeToken))
                .andExpect(status().isForbidden());
    }

    private String getJson(String url, String token) throws Exception {
        return mockMvc.perform(get(url).header("Authorization", token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    private static void assertAmount(String body, String path, String expected) {
        assertThat(amount(body, path)).isEqualByComparingTo(expected);
    }

    private static BigDecimal amount(String body, String path) {
        return new BigDecimal(JsonPath.read(body, path).toString());
    }

    private static long number(String body, String path) {
        return ((Number) JsonPath.read(body, path)).longValue();
    }

    private void saveCustomerTransaction(VacXin vacXin, LocalDateTime ngay, int soLuong, String gia, boolean daXoa) {
        giaoDichKhachHangRepository.save(GiaoDichKhachHang.builder()
                .nguoiDung(customer).vacXin(vacXin).ngayGiaoDich(ngay).soLuong(soLuong).gia(new BigDecimal(gia))
                .thoiGianXoa(daXoa ? LocalDateTime.now() : null).build());
    }

    private void saveShot(HoSoBenhAn hoSo, VacXin vacXin, LoaiBanGhi loai, LocalDateTime thoiGian, boolean daXoa) {
        lichSuTiemKeDonRepository.save(LichSuTiemKeDon.builder()
                .hoSo(hoSo).vacXin(vacXin).loaiBanGhi(loai).thoiGianTiem(thoiGian)
                .thoiGianXoa(daXoa ? LocalDateTime.now() : null).build());
    }

    private void saveRegistration(TrangThaiDangKy trangThai, LocalDateTime ngayDangKy) {
        dangKyTiemRepository.save(DangKyTiem.builder()
                .nguoiDung(customer).vacXin(vaccineA).ngayDangKy(ngayDangKy).soLuong(1).trangThai(trangThai).build());
    }

    private KhoVacXin saveLot(VacXin vacXin, String soLo, int soLuong, LocalDate hanSuDung, boolean daXoa) {
        return khoVacXinRepository.save(KhoVacXin.builder()
                .vacXin(vacXin).soLo(soLo).ngayNhan(LocalDate.now().minusMonths(1)).hanSuDung(hanSuDung)
                .soLuongTon(soLuong).thoiGianXoa(daXoa ? LocalDateTime.now() : null).build());
    }

    private void saveReceipt(KhoVacXin lot, LoaiPhieu loai, int soLuong, String maYeuCau) {
        phieuNhapXuatKhoRepository.save(PhieuNhapXuatKho.builder()
                .loKho(lot).loaiPhieu(loai).soLuong(soLuong).maYeuCau(maYeuCau)
                .ngayThucHien(LocalDateTime.of(2001, 3, 15, 10, 0)).build());
    }

    private VacXin createVaccine(String ten) {
        return vacXinRepository.save(VacXin.builder().tenVacXin(ten).giaBan(new BigDecimal("100000")).donViTinh("Liều").build());
    }

    private String bearer(String roleName, String username) {
        TaiKhoan taiKhoan = taiKhoanRepository.save(TaiKhoan.builder()
                .vaiTro(vaiTroRepository.findByTenVaiTro(roleName).orElseThrow())
                .tenDangNhap(username)
                .matKhau("not-used")
                .trangThai(TrangThaiTaiKhoan.HOAT_DONG)
                .build());
        return "Bearer " + jwtService.generateAccessToken(taiKhoan);
    }
}
