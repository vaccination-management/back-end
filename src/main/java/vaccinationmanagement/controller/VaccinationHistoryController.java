package vaccinationmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vaccinationmanagement.dto.request.LichSuTiemKeDonRequest;
import vaccinationmanagement.dto.response.LichSuTiemKeDonResponse;
import vaccinationmanagement.dto.response.MuiTiemDuKienResponse;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.service.VaccinationHistoryService;

import java.util.List;

@Tag(name = "Vaccination histories", description = "Sửa, xóa lịch sử tiêm và xem các mũi tiêm sắp tới")
@RestController
@RequestMapping("/api/v1/vaccination-histories")
@RequiredArgsConstructor
public class VaccinationHistoryController {

    private final VaccinationHistoryService vaccinationHistoryService;

    @Operation(summary = "Các mũi tiêm sắp tới của tôi: mỗi vắc xin lấy kế hoạch mới nhất chưa có mũi tiêm nào sau đó")
    @PreAuthorize("hasRole('NGUOI_DUNG')")
    @GetMapping("/me/next-doses")
    public List<MuiTiemDuKienResponse> getMyNextDoses(@AuthenticationPrincipal Jwt jwt) {
        return vaccinationHistoryService.getMyNextDoses(JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Sửa bản ghi tiêm hoặc kê đơn; mũi tiêm đã xuất kho không đổi được vắc xin")
    @PreAuthorize("hasAnyRole('ADMIN', 'NV_Y_TE')")
    @PutMapping("/{id}")
    public LichSuTiemKeDonResponse updateVaccinationHistory(@PathVariable Long id,
                                                            @Valid @RequestBody LichSuTiemKeDonRequest request) {
        return vaccinationHistoryService.updateVaccinationHistory(id, request);
    }

    @Operation(summary = "Xóa mềm bản ghi; không xóa được mũi tiêm đã xuất kho")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVaccinationHistory(@PathVariable Long id) {
        vaccinationHistoryService.deleteVaccinationHistory(id);
    }
}
