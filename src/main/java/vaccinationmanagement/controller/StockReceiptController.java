package vaccinationmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vaccinationmanagement.dto.request.ExportStockRequest;
import vaccinationmanagement.dto.request.ImportStockRequest;
import vaccinationmanagement.dto.request.PhieuNhapXuatKhoSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.PhieuNhapXuatKhoResponse;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.service.StockReceiptService;

@Tag(name = "Stock receipts", description = "Phiếu nhập/xuất kho vắc xin")
@RestController
@RequestMapping("/api/v1/stock-receipts")
@PreAuthorize("hasAnyRole('ADMIN', 'NV_KHO', 'NV_TAI_CHINH')")
@RequiredArgsConstructor
public class StockReceiptController {

    private final StockReceiptService stockReceiptService;

    @Operation(summary = "Danh sách phiếu nhập/xuất, lọc theo loại, vắc xin, lô, khoảng ngày")
    @GetMapping
    public PageResponse<PhieuNhapXuatKhoResponse> searchStockReceipts(
            @ParameterObject PhieuNhapXuatKhoSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "ngayThucHien", direction = Sort.Direction.DESC) Pageable pageable) {
        return stockReceiptService.searchStockReceipts(filter, pageable);
    }

    @Operation(summary = "Chi tiết phiếu nhập/xuất")
    @GetMapping("/{id}")
    public PhieuNhapXuatKhoResponse getStockReceiptById(@PathVariable Long id) {
        return stockReceiptService.getStockReceiptById(id);
    }

    @Operation(summary = "Nhập vắc xin: cộng vào lô cùng số lô, hoặc tạo lô mới")
    @PostMapping("/import")
    @ResponseStatus(HttpStatus.CREATED)
    public PhieuNhapXuatKhoResponse importStock(@Valid @RequestBody ImportStockRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {
        return stockReceiptService.importStock(request, JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Xuất vắc xin khỏi một lô, báo lỗi nếu không đủ")
    @PostMapping("/export")
    @ResponseStatus(HttpStatus.CREATED)
    public PhieuNhapXuatKhoResponse exportStock(@Valid @RequestBody ExportStockRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {
        return stockReceiptService.exportStock(request, JwtService.getAccountId(jwt));
    }
}
