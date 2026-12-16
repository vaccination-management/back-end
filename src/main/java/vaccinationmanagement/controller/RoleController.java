package vaccinationmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vaccinationmanagement.dto.request.VaiTroRequest;
import vaccinationmanagement.dto.response.VaiTroResponse;
import vaccinationmanagement.service.RoleService;

import java.util.List;

@Tag(name = "Roles", description = "Quản lý vai trò (Admin)")
@RestController
@RequestMapping("/api/v1/roles")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "Danh sách vai trò")
    @GetMapping
    public List<VaiTroResponse> getAllRoles() {
        return roleService.getAllRoles();
    }

    @Operation(summary = "Chi tiết vai trò")
    @GetMapping("/{id}")
    public VaiTroResponse getRoleById(@PathVariable Long id) {
        return roleService.getRoleById(id);
    }

    @Operation(summary = "Thêm vai trò")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VaiTroResponse createRole(@Valid @RequestBody VaiTroRequest request) {
        return roleService.createRole(request);
    }

    @Operation(summary = "Cập nhật vai trò, không đổi tên được vai trò hệ thống")
    @PutMapping("/{id}")
    public VaiTroResponse updateRole(@PathVariable Long id, @Valid @RequestBody VaiTroRequest request) {
        return roleService.updateRole(id, request);
    }

    @Operation(summary = "Xóa vai trò chưa được gán cho tài khoản nào, không xóa được vai trò hệ thống")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
    }
}
