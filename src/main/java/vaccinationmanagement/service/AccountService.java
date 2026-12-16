package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.UpdateAccountRoleRequest;
import vaccinationmanagement.dto.request.UpdateAccountStatusRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.TaiKhoanChiTietResponse;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;

public interface AccountService {

    PageResponse<TaiKhoanChiTietResponse> searchAccounts(String keyword, String vaiTro, TrangThaiTaiKhoan trangThai,
                                                         Pageable pageable);

    TaiKhoanChiTietResponse getAccountById(Long maTaiKhoan);

    TaiKhoanChiTietResponse updateAccountStatus(Long maTaiKhoan, UpdateAccountStatusRequest request,
                                                Long currentAccountId);

    TaiKhoanChiTietResponse updateAccountRole(Long maTaiKhoan, UpdateAccountRoleRequest request,
                                              Long currentAccountId);
}
