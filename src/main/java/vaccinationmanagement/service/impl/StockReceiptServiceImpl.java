package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.ExportStockRequest;
import vaccinationmanagement.dto.request.ImportStockRequest;
import vaccinationmanagement.dto.request.PhieuNhapXuatKhoSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.PhieuNhapXuatKhoResponse;
import vaccinationmanagement.entity.KhoVacXin;
import vaccinationmanagement.entity.PhieuNhapXuatKho;
import vaccinationmanagement.entity.VacXin;
import vaccinationmanagement.entity.enumeration.LoaiPhieu;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.KhoVacXinRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.PhieuNhapXuatKhoRepository;
import vaccinationmanagement.repository.VacXinRepository;
import vaccinationmanagement.security.SecureTokenGenerator;
import vaccinationmanagement.service.StockReceiptService;
import vaccinationmanagement.service.support.QuerySupport;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StockReceiptServiceImpl implements StockReceiptService {

    private static final List<String> SORTABLE_FIELDS = List.of("maPhieuKho", "ngayThucHien", "soLuong");
    private static final Pattern IDEMPOTENCY_KEY_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{8,64}$");

    private final PhieuNhapXuatKhoRepository phieuNhapXuatKhoRepository;
    private final KhoVacXinRepository khoVacXinRepository;
    private final VacXinRepository vacXinRepository;
    private final NhanVienRepository nhanVienRepository;
    private final SecureTokenGenerator tokenGenerator;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PhieuNhapXuatKhoResponse> searchStockReceipts(PhieuNhapXuatKhoSearchRequest filter,
                                                                      Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        if (filter.tuNgay() != null && filter.denNgay() != null && filter.tuNgay().isAfter(filter.denNgay())) {
            throw new BadRequestException("Từ ngày phải trước hoặc bằng đến ngày");
        }
        return PageResponse.from(phieuNhapXuatKhoRepository.searchStockReceipts(
                        filter.loaiPhieu(),
                        filter.maVacXin(),
                        filter.maLoKho(),
                        filter.tuNgay() != null ? filter.tuNgay().atStartOfDay() : null,
                        filter.denNgay() != null ? filter.denNgay().plusDays(1).atStartOfDay() : null,
                        pageable)
                .map(PhieuNhapXuatKhoResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public PhieuNhapXuatKhoResponse getStockReceiptById(Long maPhieuKho) {
        return phieuNhapXuatKhoRepository.findStockReceiptById(maPhieuKho)
                .map(PhieuNhapXuatKhoResponse::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("phiếu kho", maPhieuKho));
    }

    @Override
    @Transactional
    public StockReceiptResult importStock(ImportStockRequest request, String idempotencyKey, Long currentAccountId) {
        String maYeuCau = requireValidIdempotencyKey(idempotencyKey);
        String soLo = request.soLo().trim();
        String maBamYeuCau = fingerprintOf(LoaiPhieu.NHAP, request.maVacXin(), soLo, request.ngayNhan(),
                request.hanSuDung(), request.soLuong(), normalize(request.donGiaNhap()));

        KhoVacXin lot = khoVacXinRepository.findActiveLotForUpdate(request.maVacXin(), soLo).orElse(null);
        Optional<StockReceiptResult> replay = findReplay(maYeuCau, maBamYeuCau);
        if (replay.isPresent()) {
            return replay.get();
        }

        VacXin vacXin = vacXinRepository.findActiveVaccineById(request.maVacXin())
                .orElseThrow(() -> new ResourceNotFoundException("vắc xin", request.maVacXin()));
        LocalDate homNay = LocalDate.now();
        if (!request.hanSuDung().isAfter(homNay)) {
            throw new BadRequestException("Không thể nhập lô vắc xin đã hoặc sắp hết hạn trong hôm nay");
        }
        if (lot == null) {
            lot = khoVacXinRepository.save(KhoVacXin.builder()
                    .vacXin(vacXin)
                    .soLo(soLo)
                    .ngayNhan(request.ngayNhan() != null ? request.ngayNhan() : homNay)
                    .hanSuDung(request.hanSuDung())
                    .soLuongTon(request.soLuong())
                    .build());
        } else {
            if (!request.hanSuDung().equals(lot.getHanSuDung())) {
                throw new ConflictException("Lô " + soLo + " đã có trong kho với hạn sử dụng " + lot.getHanSuDung()
                        + ", không khớp với hạn sử dụng nhập vào");
            }
            lot.setSoLuongTon(lot.getSoLuongTon() + request.soLuong());
        }
        PhieuNhapXuatKho phieu = saveReceipt(lot, LoaiPhieu.NHAP, request.soLuong(), request.donGiaNhap(),
                currentAccountId, maYeuCau, maBamYeuCau);
        return new StockReceiptResult(PhieuNhapXuatKhoResponse.fromEntity(phieu), false);
    }

    @Override
    @Transactional
    public StockReceiptResult exportStock(ExportStockRequest request, String idempotencyKey, Long currentAccountId) {
        String maYeuCau = requireValidIdempotencyKey(idempotencyKey);
        String maBamYeuCau = fingerprintOf(LoaiPhieu.XUAT, request.maLoKho(), request.soLuong());

        KhoVacXin lot = khoVacXinRepository.findActiveLotByIdForUpdate(request.maLoKho()).orElse(null);
        Optional<StockReceiptResult> replay = findReplay(maYeuCau, maBamYeuCau);
        if (replay.isPresent()) {
            return replay.get();
        }
        if (lot == null) {
            throw new ResourceNotFoundException("lô vắc xin", request.maLoKho());
        }

        int tonKho = lot.getSoLuongTon() != null ? lot.getSoLuongTon() : 0;
        if (tonKho < request.soLuong()) {
            throw new ConflictException("Số lượng vắc xin trong lô không đủ (còn " + tonKho + ")");
        }
        lot.setSoLuongTon(tonKho - request.soLuong());
        PhieuNhapXuatKho phieu = saveReceipt(lot, LoaiPhieu.XUAT, request.soLuong(), null,
                currentAccountId, maYeuCau, maBamYeuCau);
        return new StockReceiptResult(PhieuNhapXuatKhoResponse.fromEntity(phieu), false);
    }

    private Optional<StockReceiptResult> findReplay(String maYeuCau, String maBamYeuCau) {
        return phieuNhapXuatKhoRepository.findStockReceiptByRequestKey(maYeuCau).map(phieu -> {
            if (!maBamYeuCau.equals(phieu.getMaBamYeuCau())) {
                throw new ConflictException("Idempotency-Key này đã được dùng cho một yêu cầu nhập/xuất khác");
            }
            return new StockReceiptResult(PhieuNhapXuatKhoResponse.fromEntity(phieu), true);
        });
    }

    private String fingerprintOf(Object... parts) {
        return tokenGenerator.hash(Arrays.stream(parts)
                .map(part -> part == null ? "" : part.toString())
                .collect(Collectors.joining("|")));
    }

    private static String requireValidIdempotencyKey(String idempotencyKey) {
        if (idempotencyKey == null || !IDEMPOTENCY_KEY_PATTERN.matcher(idempotencyKey).matches()) {
            throw new BadRequestException(
                    "Idempotency-Key phải gồm 8 đến 64 ký tự chữ không dấu, số, dấu gạch ngang hoặc gạch dưới");
        }
        return idempotencyKey;
    }

    private static String normalize(BigDecimal value) {
        return value == null ? null : value.stripTrailingZeros().toPlainString();
    }

    private PhieuNhapXuatKho saveReceipt(KhoVacXin lot, LoaiPhieu loaiPhieu, int soLuong, BigDecimal donGiaNhap,
                                         Long currentAccountId, String maYeuCau, String maBamYeuCau) {
        return phieuNhapXuatKhoRepository.save(PhieuNhapXuatKho.builder()
                .loKho(lot)
                .nhanVien(nhanVienRepository.findByTaiKhoan_MaTaiKhoan(currentAccountId).orElse(null))
                .loaiPhieu(loaiPhieu)
                .ngayThucHien(LocalDateTime.now())
                .soLuong(soLuong)
                .donGiaNhap(donGiaNhap)
                .maYeuCau(maYeuCau)
                .maBamYeuCau(maBamYeuCau)
                .build());
    }
}
