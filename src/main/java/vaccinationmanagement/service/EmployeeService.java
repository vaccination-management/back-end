package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.CreateEmployeeRequest;
import vaccinationmanagement.dto.request.NhanVienRequest;
import vaccinationmanagement.dto.response.NhanVienResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;

public interface EmployeeService {

    PageResponse<NhanVienResponse> searchEmployees(String keyword, String vaiTro, TrangThaiTaiKhoan trangThai,
                                                   Pageable pageable);

    NhanVienResponse getEmployeeById(Long maNhanVien);

    NhanVienResponse createEmployee(CreateEmployeeRequest request);

    NhanVienResponse updateEmployee(Long maNhanVien, NhanVienRequest request);

    void deleteEmployee(Long maNhanVien, Long currentAccountId);
}
