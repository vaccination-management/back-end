package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.VaiTroRequest;
import vaccinationmanagement.dto.response.VaiTroResponse;
import vaccinationmanagement.entity.VaiTro;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.TaiKhoanRepository;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.RoleNames;
import vaccinationmanagement.service.RoleService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final VaiTroRepository vaiTroRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    @Override
    @Transactional(readOnly = true)
    public List<VaiTroResponse> getAllRoles() {
        return vaiTroRepository.findAllActiveRoles().stream()
                .map(VaiTroResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VaiTroResponse getRoleById(Long maVaiTro) {
        return VaiTroResponse.fromEntity(findRoleById(maVaiTro));
    }

    @Override
    @Transactional
    public VaiTroResponse createRole(VaiTroRequest request) {
        ensureRoleNameAvailable(request.tenVaiTro());
        VaiTro vaiTro = vaiTroRepository.save(VaiTro.builder()
                .tenVaiTro(request.tenVaiTro())
                .moTa(request.moTa())
                .build());
        return VaiTroResponse.fromEntity(vaiTro);
    }

    @Override
    @Transactional
    public VaiTroResponse updateRole(Long maVaiTro, VaiTroRequest request) {
        VaiTro vaiTro = findRoleById(maVaiTro);
        if (!vaiTro.getTenVaiTro().equals(request.tenVaiTro())) {
            if (isSystemRole(vaiTro)) {
                throw new BadRequestException("Không thể đổi tên vai trò hệ thống " + vaiTro.getTenVaiTro());
            }
            ensureRoleNameAvailable(request.tenVaiTro());
            vaiTro.setTenVaiTro(request.tenVaiTro());
        }
        vaiTro.setMoTa(request.moTa());
        return VaiTroResponse.fromEntity(vaiTro);
    }

    @Override
    @Transactional
    public void deleteRole(Long maVaiTro) {
        VaiTro vaiTro = findRoleById(maVaiTro);
        if (isSystemRole(vaiTro)) {
            throw new BadRequestException("Không thể xóa vai trò hệ thống " + vaiTro.getTenVaiTro());
        }
        if (taiKhoanRepository.existsActiveAccountWithRole(maVaiTro)) {
            throw new ConflictException("Vai trò đang được gán cho tài khoản, không thể xóa");
        }
        vaiTro.setThoiGianXoa(LocalDateTime.now());
    }

    private VaiTro findRoleById(Long maVaiTro) {
        return vaiTroRepository.findActiveRoleById(maVaiTro)
                .orElseThrow(() -> new ResourceNotFoundException("vai trò", maVaiTro));
    }

    private void ensureRoleNameAvailable(String tenVaiTro) {
        vaiTroRepository.findByTenVaiTro(tenVaiTro).ifPresent(existing -> {
            throw new ConflictException(existing.daXoa()
                    ? "Tên vai trò trùng với một vai trò đã bị xóa"
                    : "Tên vai trò đã tồn tại");
        });
    }

    private static boolean isSystemRole(VaiTro vaiTro) {
        return RoleNames.SYSTEM_ROLES.contains(vaiTro.getTenVaiTro());
    }
}
