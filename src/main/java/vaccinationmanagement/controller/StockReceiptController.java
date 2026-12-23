package vaccinationmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import vaccinationmanagement.service.StockReceiptService.StockReceiptResult;

@Tag(name = "Stock receipts", description = "Phiếu nhập/xuất kho vắc xin")
@RestController
@RequestMapping("/api/v1/stock-receipts")
@PreAuthorize("hasAnyRole('ADMIN', 'NV_KHO', 'NV_TAI_CHINH')")
@RequiredArgsConstructor
public class StockReceiptController {

    public static final String IDEMPOTENCY_KEY_HEADER = "Idempotency-Key";
    public static final String IDEMPOTENT_REPLAYED_HEADER = "Idempotent-Replayed";
    private static final String IDEMPOTENCY_KEY_DESCRIPTION =
            "Mã duy nhất cho mỗi lần thao tác (ví dụ UUID), 8-64 ký tự; dùng lại đúng mã khi gửi lại yêu cầu";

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

    @Operation(summary = "Nhập vắc xin: cộng vào lô cùng số lô, hoặc tạo lô mới; gửi lại cùng Idempotency-Key "
            + "sẽ nhận lại phiếu cũ thay vì nhập thêm")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_KHO')")
    @PostMapping("/import")
    public ResponseEntity<PhieuNhapXuatKhoResponse> importStock(
            @Parameter(description = IDEMPOTENCY_KEY_DESCRIPTION) @RequestHeader(IDEMPOTENCY_KEY_HEADER) String idempotencyKey,
            @Valid @RequestBody ImportStockRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return toCreatedResponse(stockReceiptService.importStock(request, idempotencyKey, JwtService.getAccountId(jwt)));
    }

    @Operation(summary = "Xuất vắc xin khỏi một lô, báo lỗi nếu không đủ; gửi lại cùng Idempotency-Key "
            + "sẽ nhận lại phiếu cũ thay vì xuất thêm")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_KHO')")
    @PostMapping("/export")
    public ResponseEntity<PhieuNhapXuatKhoResponse> exportStock(
            @Parameter(description = IDEMPOTENCY_KEY_DESCRIPTION) @RequestHeader(IDEMPOTENCY_KEY_HEADER) String idempotencyKey,
            @Valid @RequestBody ExportStockRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return toCreatedResponse(stockReceiptService.exportStock(request, idempotencyKey, JwtService.getAccountId(jwt)));
    }

    private static ResponseEntity<PhieuNhapXuatKhoResponse> toCreatedResponse(StockReceiptResult result) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(IDEMPOTENT_REPLAYED_HEADER, String.valueOf(result.replayed()))
                .body(result.phieu());
    }
}
