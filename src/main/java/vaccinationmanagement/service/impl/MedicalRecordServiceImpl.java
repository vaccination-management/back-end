package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.CreateMedicalRecordRequest;
import vaccinationmanagement.dto.request.HoSoBenhAnRequest;
import vaccinationmanagement.dto.request.HoSoBenhAnSearchRequest;
import vaccinationmanagement.dto.response.HoSoBenhAnResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.HoSoBenhAn;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.HoSoBenhAnRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.service.MedicalRecordService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalRecordServiceImpl implements MedicalRecordService {

    private static final List<String> SORTABLE_FIELDS = List.of("maHoSo", "ngayLap");

    private final HoSoBenhAnRepository hoSoBenhAnRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final NhanVienRepository nhanVienRepository;

    @Override
    @Transactional(readOnly = true)
    public HoSoBenhAnResponse getMyMedicalRecord(Long currentAccountId) {
        NguoiDung nguoiDung = nguoiDungRepository.findActiveCustomerByAccountId(currentAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("hồ sơ khách hàng của tài khoản", currentAccountId));
        return hoSoBenhAnRepository.findFirstByNguoiDung_MaNguoiDungOrderByMaHoSoDesc(nguoiDung.getMaNguoiDung())
                .map(HoSoBenhAnResponse::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("hồ sơ bệnh án của khách hàng",
                        nguoiDung.getMaNguoiDung()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<HoSoBenhAnResponse> searchMedicalRecords(HoSoBenhAnSearchRequest filter, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        return PageResponse.from(hoSoBenhAnRepository.searchMedicalRecords(
                        QuerySupport.toLikePattern(filter.keyword()), filter.maNguoiDung(), pageable)
                .map(HoSoBenhAnResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public HoSoBenhAnResponse getMedicalRecordById(Long maHoSo) {
        return HoSoBenhAnResponse.fromEntity(findMedicalRecordById(maHoSo));
    }

    @Override
    @Transactional
    public HoSoBenhAnResponse createMedicalRecord(CreateMedicalRecordRequest request, Long currentAccountId) {
        NguoiDung nguoiDung = nguoiDungRepository.findActiveCustomerById(request.maNguoiDung())
                .orElseThrow(() -> new ResourceNotFoundException("khách hàng", request.maNguoiDung()));
        nguoiDungRepository.findCustomerByIdForUpdate(nguoiDung.getMaNguoiDung());
        if (hoSoBenhAnRepository.existsByNguoiDung_MaNguoiDung(nguoiDung.getMaNguoiDung())) {
            throw new ConflictException("Khách hàng đã có hồ sơ bệnh án");
        }
        HoSoBenhAn hoSo = hoSoBenhAnRepository.save(HoSoBenhAn.builder()
                .nguoiDung(nguoiDung)
                .nhanVien(nhanVienRepository.findByTaiKhoan_MaTaiKhoan(currentAccountId).orElse(null))
                .ngayLap(request.ngayLap() != null ? request.ngayLap() : LocalDate.now())
                .ghiChu(QuerySupport.blankToNull(request.ghiChu()))
                .build());
        return HoSoBenhAnResponse.fromEntity(hoSo);
    }

    @Override
    @Transactional
    public HoSoBenhAnResponse updateMedicalRecord(Long maHoSo, HoSoBenhAnRequest request) {
        HoSoBenhAn hoSo = findMedicalRecordById(maHoSo);
        hoSo.setNgayLap(request.ngayLap());
        hoSo.setGhiChu(QuerySupport.blankToNull(request.ghiChu()));
        return HoSoBenhAnResponse.fromEntity(hoSo);
    }

    private HoSoBenhAn findMedicalRecordById(Long maHoSo) {
        return hoSoBenhAnRepository.findMedicalRecordById(maHoSo)
                .orElseThrow(() -> new ResourceNotFoundException("hồ sơ bệnh án", maHoSo));
    }
}
