package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.CompleteRegistrationRequest;
import vaccinationmanagement.dto.request.DangKyTiemRequest;
import vaccinationmanagement.dto.request.DangKyTiemSearchRequest;
import vaccinationmanagement.dto.request.RescheduleRegistrationRequest;
import vaccinationmanagement.dto.response.DangKyTiemResponse;
import vaccinationmanagement.dto.response.KhoVacXinResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;

import java.util.List;

public interface RegistrationService {

    DangKyTiemResponse createRegistration(DangKyTiemRequest request, Long currentAccountId, boolean laKhachHang);

    PageResponse<DangKyTiemResponse> getMyRegistrations(Long currentAccountId, TrangThaiDangKy trangThai,
                                                        Pageable pageable);

    PageResponse<DangKyTiemResponse> searchRegistrations(DangKyTiemSearchRequest filter, Pageable pageable);

    DangKyTiemResponse getRegistrationById(Long maDangKy, Long currentAccountId, boolean laKhachHang);

    DangKyTiemResponse cancelRegistration(Long maDangKy, Long currentAccountId, boolean laKhachHang);

    DangKyTiemResponse rescheduleRegistration(Long maDangKy, RescheduleRegistrationRequest request,
                                              Long currentAccountId, boolean laKhachHang);

    DangKyTiemResponse confirmRegistration(Long maDangKy);

    DangKyTiemResponse completeRegistration(Long maDangKy, CompleteRegistrationRequest request, Long currentAccountId);

    List<KhoVacXinResponse> getUsableLotsForRegistration(Long maDangKy);

    DangKyTiemResponse markRegistrationNoShow(Long maDangKy);

    int markOverdueRegistrationsNoShow();
}
