package vaccinationmanagement.service;

import org.springframework.data.domain.Pageable;
import vaccinationmanagement.dto.request.NhacLichTiemRequest;
import vaccinationmanagement.dto.request.NhacLichTiemSearchRequest;
import vaccinationmanagement.dto.response.NhacLichTiemResponse;
import vaccinationmanagement.dto.response.PageResponse;

import java.util.List;

public interface ReminderService {

    PageResponse<NhacLichTiemResponse> searchReminders(NhacLichTiemSearchRequest filter, Pageable pageable);

    NhacLichTiemResponse getReminderById(Long maNhacLich);

    PageResponse<NhacLichTiemResponse> getMyReminders(Long currentAccountId, Pageable pageable);

    NhacLichTiemResponse createReminder(NhacLichTiemRequest request, Long currentAccountId);

    NhacLichTiemResponse updateReminder(Long maNhacLich, NhacLichTiemRequest request);

    void deleteReminder(Long maNhacLich);

    NhacLichTiemResponse sendReminder(Long maNhacLich);

    List<Long> findDueReminderIds();

    boolean sendDueReminder(Long maNhacLich);

    List<Long> findMedicalRecordIdsNeedingAutomaticReminder();

    boolean createAutomaticReminder(Long maHoSo);
}
