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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vaccinationmanagement.dto.request.KhoVacXinRequest;
import vaccinationmanagement.dto.request.KhoVacXinSearchRequest;
import vaccinationmanagement.dto.response.KhoVacXinResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.service.InventoryLotService;

@Tag(name = "Inventory lots", description = "Lô vắc xin trong kho")
@RestController
@RequestMapping("/api/v1/inventory-lots")
@RequiredArgsConstructor
public class InventoryLotController {

    private final InventoryLotService inventoryLotService;

    @Operation(summary = "Xem tình hình kho: các lô vắc xin, lọc theo từ khóa, vắc xin, tình trạng")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_KHO', 'NV_TAI_CHINH')")
    @GetMapping
    public PageResponse<KhoVacXinResponse> searchInventoryLots(
            @ParameterObject KhoVacXinSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "hanSuDung", direction = Sort.Direction.ASC) Pageable pageable) {
        return inventoryLotService.searchInventoryLots(filter, pageable);
    }

    @Operation(summary = "Các lô còn hạn sắp hết hàng (tồn từ 1 đến ngưỡng)")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_KHO')")
    @GetMapping("/low-stock")
    public PageResponse<KhoVacXinResponse> getLowStockLots(
            @Parameter(description = "Ngưỡng tồn kho") @RequestParam(defaultValue = "10") int threshold,
            @ParameterObject
            @PageableDefault(size = 20, sort = "soLuongTon", direction = Sort.Direction.ASC) Pageable pageable) {
        return inventoryLotService.getLowStockLots(threshold, pageable);
    }

    @Operation(summary = "Các lô còn hàng sẽ hết hạn trong số ngày tới")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_KHO')")
    @GetMapping("/expiring")
    public PageResponse<KhoVacXinResponse> getExpiringLots(
            @Parameter(description = "Số ngày tính từ hôm nay") @RequestParam(defaultValue = "30") int days,
            @ParameterObject
            @PageableDefault(size = 20, sort = "hanSuDung", direction = Sort.Direction.ASC) Pageable pageable) {
        return inventoryLotService.getExpiringLots(days, pageable);
    }

    @Operation(summary = "Chi tiết lô vắc xin")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_KHO', 'NV_TAI_CHINH')")
    @GetMapping("/{id}")
    public KhoVacXinResponse getInventoryLotById(@PathVariable Long id) {
        return inventoryLotService.getInventoryLotById(id);
    }

    @Operation(summary = "Sửa số lô, ngày nhận, hạn sử dụng; tồn kho chỉ thay đổi qua phiếu nhập/xuất")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_KHO')")
    @PutMapping("/{id}")
    public KhoVacXinResponse updateInventoryLot(@PathVariable Long id, @Valid @RequestBody KhoVacXinRequest request) {
        return inventoryLotService.updateInventoryLot(id, request);
    }

    @Operation(summary = "Xóa mềm lô đã hết hàng")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteInventoryLot(@PathVariable Long id) {
        inventoryLotService.deleteInventoryLot(id);
    }
}
