package vaccinationmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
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
import vaccinationmanagement.dto.request.VacXinRequest;
import vaccinationmanagement.dto.request.VacXinSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.VacXinResponse;
import vaccinationmanagement.service.VaccineService;

@Tag(name = "Vaccines", description = "Danh mục vắc xin")
@RestController
@RequestMapping("/api/v1/vaccines")
@RequiredArgsConstructor
public class VaccineController {

    private final VaccineService vaccineService;

    @Operation(summary = "Tra cứu vắc xin, kèm tồn kho còn hạn và tình trạng còn/hết hàng")
    @SecurityRequirements
    @GetMapping
    public PageResponse<VacXinResponse> searchVaccines(
            @ParameterObject VacXinSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "tenVacXin", direction = Sort.Direction.ASC) Pageable pageable) {
        return vaccineService.searchVaccines(filter, pageable);
    }

    @Operation(summary = "Chi tiết vắc xin")
    @SecurityRequirements
    @GetMapping("/{id}")
    public VacXinResponse getVaccineById(@PathVariable Long id) {
        return vaccineService.getVaccineById(id);
    }

    @Operation(summary = "Thêm vắc xin vào danh mục")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH', 'NV_KHO')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VacXinResponse createVaccine(@Valid @RequestBody VacXinRequest request) {
        return vaccineService.createVaccine(request);
    }

    @Operation(summary = "Cập nhật thông tin và giá vắc xin")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH', 'NV_KHO')")
    @PutMapping("/{id}")
    public VacXinResponse updateVaccine(@PathVariable Long id, @Valid @RequestBody VacXinRequest request) {
        return vaccineService.updateVaccine(id, request);
    }

    @Operation(summary = "Xóa mềm vắc xin không còn tồn kho và không còn lịch tiêm sắp tới")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_TAI_CHINH')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVaccine(@PathVariable Long id) {
        vaccineService.deleteVaccine(id);
    }
}
