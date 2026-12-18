package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.GiaoDichNhaCungCapRequest;
import vaccinationmanagement.dto.request.GiaoDichNhaCungCapSearchRequest;
import vaccinationmanagement.dto.response.GiaoDichNhaCungCapResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.GiaoDichNhaCungCap;
import vaccinationmanagement.entity.NhaCungCap;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.GiaoDichNhaCungCapRepository;
import vaccinationmanagement.repository.NhaCungCapRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.service.SupplierTransactionService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierTransactionServiceImpl implements SupplierTransactionService {

    private static final List<String> SORTABLE_FIELDS = List.of("maGiaoDich", "ngayGiaoDich", "gia", "soLuong");
    private static final String DUPLICATE_INVOICE = "Mã hóa đơn đã tồn tại";

    private final GiaoDichNhaCungCapRepository giaoDichNhaCungCapRepository;
    private final NhaCungCapRepository nhaCungCapRepository;
    private final VacXinRepository vacXinRepository;
    private final NhanVienRepository nhanVienRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GiaoDichNhaCungCapResponse> searchSupplierTransactions(GiaoDichNhaCungCapSearchRequest filter,
                                                                                Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        if (filter.tuNgay() != null && filter.denNgay() != null && filter.tuNgay().isAfter(filter.denNgay())) {
            throw new BadRequestException("Từ ngày phải trước hoặc bằng đến ngày");
        }
        return PageResponse.from(giaoDichNhaCungCapRepository.searchSupplierTransactions(
                        QuerySupport.toLikePattern(filter.keyword()),
                        filter.maNhaCungCap(),
                        filter.maVacXin(),
                        filter.tuNgay() != null ? filter.tuNgay().atStartOfDay() : null,
                        filter.denNgay() != null ? filter.denNgay().plusDays(1).atStartOfDay() : null,
                        pageable)
                .map(GiaoDichNhaCungCapResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public GiaoDichNhaCungCapResponse getSupplierTransactionById(Long maGiaoDich) {
        return GiaoDichNhaCungCapResponse.fromEntity(findSupplierTransactionById(maGiaoDich));
    }

    @Override
    @Transactional
    public GiaoDichNhaCungCapResponse createSupplierTransaction(GiaoDichNhaCungCapRequest request,
                                                                Long currentAccountId) {
        String maHoaDon = request.maHoaDon().trim();
        if (giaoDichNhaCungCapRepository.existsActiveTransactionWithInvoice(maHoaDon)) {
            throw new ConflictException(DUPLICATE_INVOICE);
        }
        GiaoDichNhaCungCap giaoDich = GiaoDichNhaCungCap.builder()
                .nhanVien(nhanVienRepository.findByTaiKhoan_MaTaiKhoan(currentAccountId).orElse(null))
                .build();
        applyTransactionFields(giaoDich, request, maHoaDon,
                findActiveSupplier(request.maNhaCungCap()), findActiveVaccine(request.maVacXin()));
        return GiaoDichNhaCungCapResponse.fromEntity(giaoDichNhaCungCapRepository.save(giaoDich));
    }

    @Override
    @Transactional
    public GiaoDichNhaCungCapResponse updateSupplierTransaction(Long maGiaoDich, GiaoDichNhaCungCapRequest request) {
        GiaoDichNhaCungCap giaoDich = findSupplierTransactionById(maGiaoDich);
        String maHoaDon = request.maHoaDon().trim();
        if (giaoDichNhaCungCapRepository.existsOtherActiveTransactionWithInvoice(maHoaDon, maGiaoDich)) {
            throw new ConflictException(DUPLICATE_INVOICE);
        }
        NhaCungCap nhaCungCap = request.maNhaCungCap().equals(giaoDich.getNhaCungCap().getMaNhaCungCap())
                ? giaoDich.getNhaCungCap()
                : findActiveSupplier(request.maNhaCungCap());
        VacXin vacXin = request.maVacXin().equals(giaoDich.getVacXin().getMaVacXin())
                ? giaoDich.getVacXin()
                : findActiveVaccine(request.maVacXin());
        applyTransactionFields(giaoDich, request, maHoaDon, nhaCungCap, vacXin);
        return GiaoDichNhaCungCapResponse.fromEntity(giaoDich);
    }

    @Override
    @Transactional
    public void deleteSupplierTransaction(Long maGiaoDich) {
        findSupplierTransactionById(maGiaoDich).setThoiGianXoa(LocalDateTime.now());
    }

    private GiaoDichNhaCungCap findSupplierTransactionById(Long maGiaoDich) {
        return giaoDichNhaCungCapRepository.findActiveSupplierTransactionById(maGiaoDich)
                .orElseThrow(() -> new ResourceNotFoundException("giao dịch nhà cung cấp", maGiaoDich));
    }

    private NhaCungCap findActiveSupplier(Long maNhaCungCap) {
        return nhaCungCapRepository.findActiveSupplierById(maNhaCungCap)
                .orElseThrow(() -> new ResourceNotFoundException("nhà cung cấp", maNhaCungCap));
    }

    private VacXin findActiveVaccine(Long maVacXin) {
        return vacXinRepository.findActiveVaccineById(maVacXin)
                .orElseThrow(() -> new ResourceNotFoundException("vắc xin", maVacXin));
    }

    private static void applyTransactionFields(GiaoDichNhaCungCap giaoDich, GiaoDichNhaCungCapRequest request,
                                               String maHoaDon, NhaCungCap nhaCungCap, VacXin vacXin) {
        giaoDich.setNhaCungCap(nhaCungCap);
        giaoDich.setVacXin(vacXin);
        giaoDich.setMaHoaDon(maHoaDon);
        giaoDich.setNgayGiaoDich(request.ngayGiaoDich() != null ? request.ngayGiaoDich() : LocalDateTime.now());
        giaoDich.setSoLuong(request.soLuong());
        giaoDich.setGia(request.gia());
    }
}
