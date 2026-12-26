package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.GiaoDichKhachHangRequest;
import vaccinationmanagement.dto.request.GiaoDichKhachHangSearchRequest;
import vaccinationmanagement.dto.response.GiaoDichKhachHangResponse;
import vaccinationmanagement.dto.response.KhachHangThuTienResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.GiaoDichKhachHang;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.GiaoDichKhachHangRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.service.CustomerTransactionService;
import vaccinationmanagement.service.support.QuerySupport;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerTransactionServiceImpl implements CustomerTransactionService {

    private static final List<String> SORTABLE_FIELDS = List.of("maGiaoDich", "ngayGiaoDich", "gia", "soLuong");
    private static final String DUPLICATE_INVOICE = "Mã hóa đơn đã tồn tại";
    private static final int SO_LUONG_MAC_DINH = 1;

    private final GiaoDichKhachHangRepository giaoDichKhachHangRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final VacXinRepository vacXinRepository;
    private final NhanVienRepository nhanVienRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GiaoDichKhachHangResponse> searchCustomerTransactions(GiaoDichKhachHangSearchRequest filter,
                                                                              Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        if (filter.tuNgay() != null && filter.denNgay() != null && filter.tuNgay().isAfter(filter.denNgay())) {
            throw new BadRequestException("Từ ngày phải trước hoặc bằng đến ngày");
        }
        return PageResponse.from(giaoDichKhachHangRepository.searchCustomerTransactions(
                        QuerySupport.toLikePattern(filter.keyword()),
                        filter.maNguoiDung(),
                        filter.maVacXin(),
                        filter.tuNgay() != null ? filter.tuNgay().atStartOfDay() : null,
                        filter.denNgay() != null ? filter.denNgay().plusDays(1).atStartOfDay() : null,
                        pageable)
                .map(GiaoDichKhachHangResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public GiaoDichKhachHangResponse getCustomerTransactionById(Long maGiaoDich) {
        return GiaoDichKhachHangResponse.fromEntity(findCustomerTransactionById(maGiaoDich));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GiaoDichKhachHangResponse> getMyCustomerTransactions(Long currentAccountId, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        NguoiDung nguoiDung = nguoiDungRepository.findActiveCustomerByAccountId(currentAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("hồ sơ khách hàng của tài khoản", currentAccountId));
        return PageResponse.from(giaoDichKhachHangRepository.searchCustomerTransactions(
                        null, nguoiDung.getMaNguoiDung(), null, null, null, pageable)
                .map(GiaoDichKhachHangResponse::fromEntity));
    }

    @Override
    @Transactional
    public GiaoDichKhachHangResponse createCustomerTransaction(GiaoDichKhachHangRequest request,
                                                               Long currentAccountId) {
        String maHoaDon = QuerySupport.blankToNull(request.maHoaDon());
        if (maHoaDon != null && giaoDichKhachHangRepository.existsActiveTransactionWithInvoice(maHoaDon)) {
            throw new ConflictException(DUPLICATE_INVOICE);
        }
        VacXin vacXin = findActiveVaccine(request.maVacXin());
        int soLuong = request.soLuong() != null ? request.soLuong() : SO_LUONG_MAC_DINH;
        GiaoDichKhachHang giaoDich = giaoDichKhachHangRepository.save(GiaoDichKhachHang.builder()
                .nguoiDung(findActiveCustomer(request.maNguoiDung()))
                .vacXin(vacXin)
                .nhanVien(nhanVienRepository.findByTaiKhoan_MaTaiKhoan(currentAccountId).orElse(null))
                .maHoaDon(maHoaDon)
                .ngayGiaoDich(request.ngayGiaoDich() != null ? request.ngayGiaoDich() : LocalDateTime.now())
                .soLuong(soLuong)
                .gia(request.gia() != null ? request.gia() : computeTransactionTotal(vacXin, soLuong))
                .build());
        if (maHoaDon == null) {
            giaoDich.setMaHoaDon("HDKH-%d-%06d".formatted(giaoDich.getNgayGiaoDich().getYear(), giaoDich.getMaGiaoDich()));
        }
        return GiaoDichKhachHangResponse.fromEntity(giaoDich);
    }

    @Override
    @Transactional
    public GiaoDichKhachHangResponse updateCustomerTransaction(Long maGiaoDich, GiaoDichKhachHangRequest request) {
        GiaoDichKhachHang giaoDich = findCustomerTransactionById(maGiaoDich);
        String maHoaDon = QuerySupport.blankToNull(request.maHoaDon());
        if (maHoaDon != null
                && giaoDichKhachHangRepository.existsOtherActiveTransactionWithInvoice(maHoaDon, maGiaoDich)) {
            throw new ConflictException(DUPLICATE_INVOICE);
        }
        NguoiDung nguoiDung = request.maNguoiDung().equals(giaoDich.getNguoiDung().getMaNguoiDung())
                ? giaoDich.getNguoiDung()
                : findActiveCustomer(request.maNguoiDung());
        VacXin vacXin = request.maVacXin().equals(giaoDich.getVacXin().getMaVacXin())
                ? giaoDich.getVacXin()
                : findActiveVaccine(request.maVacXin());
        int soLuong = request.soLuong() != null ? request.soLuong() : SO_LUONG_MAC_DINH;
        BigDecimal gia = request.gia();
        if (gia == null) {
            boolean giuNguyenGia = vacXin == giaoDich.getVacXin()
                    && Integer.valueOf(soLuong).equals(giaoDich.getSoLuong());
            gia = giuNguyenGia ? giaoDich.getGia() : computeTransactionTotal(vacXin, soLuong);
        }
        giaoDich.setNguoiDung(nguoiDung);
        giaoDich.setVacXin(vacXin);
        if (maHoaDon != null) {
            giaoDich.setMaHoaDon(maHoaDon);
        }
        giaoDich.setNgayGiaoDich(request.ngayGiaoDich() != null ? request.ngayGiaoDich() : giaoDich.getNgayGiaoDich());
        giaoDich.setSoLuong(soLuong);
        giaoDich.setGia(gia);
        return GiaoDichKhachHangResponse.fromEntity(giaoDich);
    }

    @Override
    @Transactional
    public void deleteCustomerTransaction(Long maGiaoDich) {
        findCustomerTransactionById(maGiaoDich).setThoiGianXoa(LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<KhachHangThuTienResponse> getPayingCustomers() {
        return nguoiDungRepository.findActiveCustomers().stream()
                .map(KhachHangThuTienResponse::fromEntity)
                .toList();
    }

    private static BigDecimal computeTransactionTotal(VacXin vacXin, int soLuong) {
        if (vacXin.getGiaBan() == null) {
            throw new BadRequestException("Vắc xin " + vacXin.getTenVacXin() + " chưa có giá bán, vui lòng nhập tổng tiền");
        }
        return vacXin.getGiaBan().multiply(BigDecimal.valueOf(soLuong));
    }

    private GiaoDichKhachHang findCustomerTransactionById(Long maGiaoDich) {
        return giaoDichKhachHangRepository.findActiveCustomerTransactionById(maGiaoDich)
                .orElseThrow(() -> new ResourceNotFoundException("giao dịch khách hàng", maGiaoDich));
    }

    private NguoiDung findActiveCustomer(Long maNguoiDung) {
        return nguoiDungRepository.findActiveCustomerById(maNguoiDung)
                .orElseThrow(() -> new ResourceNotFoundException("khách hàng", maNguoiDung));
    }

    private VacXin findActiveVaccine(Long maVacXin) {
        return vacXinRepository.findActiveVaccineById(maVacXin)
                .orElseThrow(() -> new ResourceNotFoundException("vắc xin", maVacXin));
    }
}
