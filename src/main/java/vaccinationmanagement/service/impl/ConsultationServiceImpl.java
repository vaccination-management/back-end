package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.AnswerConsultationRequest;
import vaccinationmanagement.dto.request.ThacMacTuVanRequest;
import vaccinationmanagement.dto.request.ThacMacTuVanSearchRequest;
import vaccinationmanagement.dto.request.UpdateConsultationFaqRequest;
import vaccinationmanagement.dto.response.CauHoiThuongGapResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.ThacMacTuVanResponse;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.ThacMacTuVan;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.mail.ConsultationAnsweredEvent;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.NhanVienRepository;
import vaccinationmanagement.repository.ThacMacTuVanRepository;
import vaccinationmanagement.service.ConsultationService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsultationServiceImpl implements ConsultationService {

    private static final List<String> SORTABLE_FIELDS = List.of("maCauHoi", "ngayTao", "thoiGianTraLoi");

    private final ThacMacTuVanRepository thacMacTuVanRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final NhanVienRepository nhanVienRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public ThacMacTuVanResponse createConsultation(ThacMacTuVanRequest request, Long currentCustomerAccountId) {
        NguoiDung nguoiDung = currentCustomerAccountId != null
                ? nguoiDungRepository.findActiveCustomerByAccountId(currentCustomerAccountId).orElse(null)
                : null;
        String email = QuerySupport.blankToNull(request.email());
        if (email == null && nguoiDung != null) {
            email = nguoiDung.getTaiKhoan().getEmail();
        }
        if (email == null && nguoiDung == null) {
            throw new BadRequestException("Vui lòng nhập email để nhận câu trả lời");
        }
        ThacMacTuVan cauHoi = thacMacTuVanRepository.save(ThacMacTuVan.builder()
                .nguoiDung(nguoiDung)
                .email(email)
                .noiDungCauHoi(request.noiDungCauHoi().trim())
                .ngayTao(LocalDateTime.now())
                .build());
        return ThacMacTuVanResponse.fromEntity(cauHoi);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ThacMacTuVanResponse> getMyConsultations(Long currentAccountId, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        NguoiDung nguoiDung = nguoiDungRepository.findActiveCustomerByAccountId(currentAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("hồ sơ khách hàng của tài khoản", currentAccountId));
        return PageResponse.from(thacMacTuVanRepository.searchConsultations(
                        null, nguoiDung.getMaNguoiDung(), null, null, null, null, pageable)
                .map(ThacMacTuVanResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ThacMacTuVanResponse> searchConsultations(ThacMacTuVanSearchRequest filter, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        if (filter.tuNgay() != null && filter.denNgay() != null && filter.tuNgay().isAfter(filter.denNgay())) {
            throw new BadRequestException("Từ ngày phải trước hoặc bằng đến ngày");
        }
        return PageResponse.from(thacMacTuVanRepository.searchConsultations(
                        QuerySupport.toLikePattern(filter.keyword()),
                        filter.maNguoiDung(),
                        filter.daTraLoi(),
                        filter.laCauHoiThuongGap(),
                        filter.tuNgay() != null ? filter.tuNgay().atStartOfDay() : null,
                        filter.denNgay() != null ? filter.denNgay().plusDays(1).atStartOfDay() : null,
                        pageable)
                .map(ThacMacTuVanResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public ThacMacTuVanResponse getConsultationById(Long maCauHoi) {
        return ThacMacTuVanResponse.fromEntity(findConsultationById(maCauHoi));
    }

    @Override
    @Transactional
    public ThacMacTuVanResponse answerConsultation(Long maCauHoi, AnswerConsultationRequest request,
                                                   Long currentAccountId) {
        ThacMacTuVan cauHoi = findConsultationById(maCauHoi);
        boolean capNhat = cauHoi.getNoiDungTraLoi() != null;
        cauHoi.setNoiDungTraLoi(request.noiDungTraLoi().trim());
        cauHoi.setThoiGianTraLoi(LocalDateTime.now());
        cauHoi.setNhanVien(nhanVienRepository.findByTaiKhoan_MaTaiKhoan(currentAccountId).orElse(null));
        String email = resolveRecipientEmail(cauHoi);
        if (email != null) {
            NguoiDung nguoiDung = cauHoi.getNguoiDung();
            eventPublisher.publishEvent(new ConsultationAnsweredEvent(
                    email,
                    nguoiDung != null ? nguoiDung.getHoTen() : null,
                    cauHoi.getMaCauHoi(),
                    cauHoi.getNoiDungCauHoi(),
                    cauHoi.getNoiDungTraLoi(),
                    capNhat));
        }
        return ThacMacTuVanResponse.fromEntity(cauHoi);
    }

    @Override
    @Transactional
    public ThacMacTuVanResponse updateConsultationFaq(Long maCauHoi, UpdateConsultationFaqRequest request) {
        ThacMacTuVan cauHoi = findConsultationById(maCauHoi);
        if (request.laCauHoiThuongGap() && cauHoi.getNoiDungTraLoi() == null) {
            throw new ConflictException("Câu hỏi chưa được trả lời, không thể đưa vào câu hỏi thường gặp");
        }
        cauHoi.setLaCauHoiThuongGap(request.laCauHoiThuongGap());
        return ThacMacTuVanResponse.fromEntity(cauHoi);
    }

    @Override
    @Transactional
    public void deleteConsultation(Long maCauHoi) {
        findConsultationById(maCauHoi).setThoiGianXoa(LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CauHoiThuongGapResponse> searchFrequentlyAskedQuestions(String keyword, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        return PageResponse.from(thacMacTuVanRepository.searchFrequentlyAskedQuestions(
                        QuerySupport.toLikePattern(keyword), pageable)
                .map(CauHoiThuongGapResponse::fromEntity));
    }

    private static String resolveRecipientEmail(ThacMacTuVan cauHoi) {
        if (cauHoi.getEmail() != null) {
            return cauHoi.getEmail();
        }
        NguoiDung nguoiDung = cauHoi.getNguoiDung();
        return nguoiDung != null && nguoiDung.getTaiKhoan() != null ? nguoiDung.getTaiKhoan().getEmail() : null;
    }

    private ThacMacTuVan findConsultationById(Long maCauHoi) {
        return thacMacTuVanRepository.findActiveConsultationById(maCauHoi)
                .orElseThrow(() -> new ResourceNotFoundException("câu hỏi tư vấn", maCauHoi));
    }
}
