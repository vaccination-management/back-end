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
import vaccinationmanagement.service.StockReceiptService;
import vaccinationmanagement.service.support.QuerySupport;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockReceiptServiceImpl implements StockReceiptService {

    private static final List<String> SORTABLE_FIELDS = List.of("maPhieuKho", "ngayThucHien", "soLuong");

    private final PhieuNhapXuatKhoRepository phieuNhapXuatKhoRepository;
    private final KhoVacXinRepository khoVacXinRepository;
    private final VacXinRepository vacXinRepository;
    private final NhanVienRepository nhanVienRepository;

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
    public PhieuNhapXuatKhoResponse importStock(ImportStockRequest request, Long currentAccountId) {
        VacXin vacXin = vacXinRepository.findActiveVaccineById(request.maVacXin())
                .orElseThrow(() -> new ResourceNotFoundException("vắc xin", request.maVacXin()));
        LocalDate homNay = LocalDate.now();
        if (!request.hanSuDung().isAfter(homNay)) {
            throw new BadRequestException("Không thể nhập lô vắc xin đã hoặc sắp hết hạn trong hôm nay");
        }
        String soLo = request.soLo().trim();

        KhoVacXin lot = khoVacXinRepository.findActiveLotForUpdate(vacXin.getMaVacXin(), soLo).orElse(null);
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
        return PhieuNhapXuatKhoResponse.fromEntity(saveReceipt(
                lot, LoaiPhieu.NHAP, request.soLuong(), request.donGiaNhap(), currentAccountId));
    }

    @Override
    @Transactional
    public PhieuNhapXuatKhoResponse exportStock(ExportStockRequest request, Long currentAccountId) {
        KhoVacXin lot = khoVacXinRepository.findActiveLotByIdForUpdate(request.maLoKho())
                .orElseThrow(() -> new ResourceNotFoundException("lô vắc xin", request.maLoKho()));
        int tonKho = lot.getSoLuongTon() != null ? lot.getSoLuongTon() : 0;
        if (tonKho < request.soLuong()) {
            throw new ConflictException("Số lượng vắc xin trong lô không đủ (còn " + tonKho + ")");
        }
        lot.setSoLuongTon(tonKho - request.soLuong());
        return PhieuNhapXuatKhoResponse.fromEntity(saveReceipt(
                lot, LoaiPhieu.XUAT, request.soLuong(), null, currentAccountId));
    }

    private PhieuNhapXuatKho saveReceipt(KhoVacXin lot, LoaiPhieu loaiPhieu, int soLuong,
                                         BigDecimal donGiaNhap, Long currentAccountId) {
        return phieuNhapXuatKhoRepository.save(PhieuNhapXuatKho.builder()
                .loKho(lot)
                .nhanVien(nhanVienRepository.findByTaiKhoan_MaTaiKhoan(currentAccountId).orElse(null))
                .loaiPhieu(loaiPhieu)
                .ngayThucHien(LocalDateTime.now())
                .soLuong(soLuong)
                .donGiaNhap(donGiaNhap)
                .build());
    }
}
