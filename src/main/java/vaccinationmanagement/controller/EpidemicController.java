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
import vaccinationmanagement.dto.request.ThongTinDichBenhRequest;
import vaccinationmanagement.dto.request.ThongTinDichBenhSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.ThongTinDichBenhResponse;
import vaccinationmanagement.service.EpidemicService;

@Tag(name = "Epidemics", description = "Thông tin tình hình dịch bệnh theo khu vực")
@RestController
@RequestMapping("/api/v1/epidemics")
@RequiredArgsConstructor
public class EpidemicController {

    private final EpidemicService epidemicService;

    @Operation(summary = "Danh sách dịch bệnh, lọc theo khu vực, loại bệnh, vắc xin phòng, khoảng ngày khảo sát")
    @SecurityRequirements
    @GetMapping
    public PageResponse<ThongTinDichBenhResponse> searchEpidemics(
            @ParameterObject ThongTinDichBenhSearchRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "thoiDiemKhaoSat", direction = Sort.Direction.DESC) Pageable pageable) {
        return epidemicService.searchEpidemics(filter, pageable);
    }

    @Operation(summary = "Chi tiết dịch bệnh")
    @SecurityRequirements
    @GetMapping("/{id}")
    public ThongTinDichBenhResponse getEpidemicById(@PathVariable Long id) {
        return epidemicService.getEpidemicById(id);
    }

    @Operation(summary = "Thêm thông tin dịch bệnh")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ThongTinDichBenhResponse createEpidemic(@Valid @RequestBody ThongTinDichBenhRequest request) {
        return epidemicService.createEpidemic(request);
    }

    @Operation(summary = "Sửa thông tin dịch bệnh")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @PutMapping("/{id}")
    public ThongTinDichBenhResponse updateEpidemic(@PathVariable Long id,
                                                   @Valid @RequestBody ThongTinDichBenhRequest request) {
        return epidemicService.updateEpidemic(id, request);
    }

    @Operation(summary = "Xóa mềm thông tin dịch bệnh")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEpidemic(@PathVariable Long id) {
        epidemicService.deleteEpidemic(id);
    }
}
