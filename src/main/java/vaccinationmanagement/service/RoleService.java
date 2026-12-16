package vaccinationmanagement.service;

import vaccinationmanagement.dto.request.VaiTroRequest;
import vaccinationmanagement.dto.response.VaiTroResponse;

import java.util.List;

public interface RoleService {

    List<VaiTroResponse> getAllRoles();

    VaiTroResponse getRoleById(Long maVaiTro);

    VaiTroResponse createRole(VaiTroRequest request);

    VaiTroResponse updateRole(Long maVaiTro, VaiTroRequest request);

    void deleteRole(Long maVaiTro);
}
