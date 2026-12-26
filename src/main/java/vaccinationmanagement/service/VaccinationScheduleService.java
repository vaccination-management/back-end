package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.LichTiemChungRequest;
import vaccinationmanagement.dto.request.LichTiemChungSearchRequest;
import vaccinationmanagement.dto.response.DangKyTheoLichResponse;
import vaccinationmanagement.dto.response.LichTiemChungResponse;
import vaccinationmanagement.dto.response.NhanVienPhuTrachResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;

import java.util.List;

public interface VaccinationScheduleService {

    PageResponse<LichTiemChungResponse> searchSchedules(LichTiemChungSearchRequest filter, Pageable pageable);

    LichTiemChungResponse getScheduleById(Long maLichTiem);

    LichTiemChungResponse createSchedule(LichTiemChungRequest request);

    LichTiemChungResponse updateSchedule(Long maLichTiem, LichTiemChungRequest request);

    void deleteSchedule(Long maLichTiem);

    PageResponse<DangKyTheoLichResponse> getScheduleRegistrations(Long maLichTiem, TrangThaiDangKy trangThai,
                                                                  Pageable pageable);

    List<NhanVienPhuTrachResponse> getScheduleMedicalStaff();
}
