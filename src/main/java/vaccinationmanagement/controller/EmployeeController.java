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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vaccinationmanagement.dto.request.CreateEmployeeRequest;
import vaccinationmanagement.dto.request.NhanVienRequest;
import vaccinationmanagement.dto.response.NhanVienResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.service.EmployeeService;

@Tag(name = "Employees", description = "Quản lý nhân viên (Admin)")
@RestController
@RequestMapping("/api/v1/employees")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @Operation(summary = "Danh sách nhân viên, lọc theo từ khóa, vai trò, trạng thái tài khoản")
    @GetMapping
    public PageResponse<NhanVienResponse> searchEmployees(
            @Parameter(description = "Họ tên, CMND/CCCD, tên đăng nhập hoặc email")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "Tên vai trò, ví dụ NV_Y_TE, NV_KHO, NV_TAI_CHINH, NV_HO_TRO, ADMIN")
            @RequestParam(required = false) String vaiTro,
            @RequestParam(required = false) TrangThaiTaiKhoan trangThai,
            @ParameterObject
            @PageableDefault(size = 20, sort = "maNhanVien", direction = Sort.Direction.DESC) Pageable pageable) {
        return employeeService.searchEmployees(keyword, vaiTro, trangThai, pageable);
    }

    @Operation(summary = "Chi tiết nhân viên kèm tài khoản")
    @GetMapping("/{id}")
    public NhanVienResponse getEmployeeById(@PathVariable Long id) {
        return employeeService.getEmployeeById(id);
    }

    @Operation(summary = "Tạo nhân viên kèm tài khoản và phân quyền")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NhanVienResponse createEmployee(@Valid @RequestBody CreateEmployeeRequest request) {
        return employeeService.createEmployee(request);
    }

    @Operation(summary = "Cập nhật hồ sơ nhân viên; vai trò và trạng thái đổi qua /accounts")
    @PutMapping("/{id}")
    public NhanVienResponse updateEmployee(@PathVariable Long id, @Valid @RequestBody NhanVienRequest request) {
        return employeeService.updateEmployee(id, request);
    }

    @Operation(summary = "Xóa mềm nhân viên và tài khoản, đăng xuất khỏi mọi thiết bị")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        employeeService.deleteEmployee(id, JwtService.getAccountId(jwt));
    }
}
