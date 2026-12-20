package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.PhanHoiCapCaoRequest;
import vaccinationmanagement.dto.request.PhanHoiCapCaoSearchRequest;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.dto.response.PhanHoiCapCaoResponse;
import vaccinationmanagement.entity.NguoiDung;
import vaccinationmanagement.entity.PhanHoiCapCao;
import vaccinationmanagement.exception.BadRequestException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.LoaiPhanHoiRepository;
import vaccinationmanagement.repository.NguoiDungRepository;
import vaccinationmanagement.repository.PhanHoiCapCaoRepository;
import vaccinationmanagement.service.FeedbackService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private static final List<String> SORTABLE_FIELDS = List.of("maPhanHoiCapCao", "ngayGui");

    private final PhanHoiCapCaoRepository phanHoiCapCaoRepository;
    private final LoaiPhanHoiRepository loaiPhanHoiRepository;
    private final NguoiDungRepository nguoiDungRepository;

    @Override
    @Transactional
    public PhanHoiCapCaoResponse createFeedback(PhanHoiCapCaoRequest request, Long currentAccountId) {
        NguoiDung nguoiDung = findOwnCustomer(currentAccountId);
        PhanHoiCapCao phanHoi = phanHoiCapCaoRepository.save(PhanHoiCapCao.builder()
                .nguoiDung(nguoiDung)
                .loaiPhanHoi(loaiPhanHoiRepository.findActiveFeedbackTypeById(request.maLoaiPhanHoi())
                        .orElseThrow(() -> new ResourceNotFoundException("loại phản hồi", request.maLoaiPhanHoi())))
                .noiDung(request.noiDung().trim())
                .ngayGui(LocalDateTime.now())
                .build());
        return PhanHoiCapCaoResponse.fromEntity(phanHoi);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PhanHoiCapCaoResponse> getMyFeedbacks(Long currentAccountId, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        NguoiDung nguoiDung = findOwnCustomer(currentAccountId);
        return PageResponse.from(phanHoiCapCaoRepository.searchFeedbacks(
                        null, nguoiDung.getMaNguoiDung(), null, null, null, pageable)
                .map(PhanHoiCapCaoResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PhanHoiCapCaoResponse> searchFeedbacks(PhanHoiCapCaoSearchRequest filter, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        if (filter.tuNgay() != null && filter.denNgay() != null && filter.tuNgay().isAfter(filter.denNgay())) {
            throw new BadRequestException("Từ ngày phải trước hoặc bằng đến ngày");
        }
        return PageResponse.from(phanHoiCapCaoRepository.searchFeedbacks(
                        QuerySupport.toLikePattern(filter.keyword()),
                        filter.maNguoiDung(),
                        filter.maLoaiPhanHoi(),
                        filter.tuNgay() != null ? filter.tuNgay().atStartOfDay() : null,
                        filter.denNgay() != null ? filter.denNgay().plusDays(1).atStartOfDay() : null,
                        pageable)
                .map(PhanHoiCapCaoResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public PhanHoiCapCaoResponse getFeedbackById(Long maPhanHoiCapCao) {
        return PhanHoiCapCaoResponse.fromEntity(phanHoiCapCaoRepository.findFeedbackById(maPhanHoiCapCao)
                .orElseThrow(() -> new ResourceNotFoundException("góp ý", maPhanHoiCapCao)));
    }

    private NguoiDung findOwnCustomer(Long currentAccountId) {
        return nguoiDungRepository.findActiveCustomerByAccountId(currentAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("hồ sơ khách hàng của tài khoản", currentAccountId));
    }
}
