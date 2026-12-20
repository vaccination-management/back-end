package vaccinationmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vaccinationmanagement.dto.request.LoaiPhanHoiRequest;
import vaccinationmanagement.dto.response.LoaiPhanHoiResponse;
import vaccinationmanagement.dto.response.PageResponse;
import vaccinationmanagement.entity.LoaiPhanHoi;
import vaccinationmanagement.exception.ConflictException;
import vaccinationmanagement.exception.ResourceNotFoundException;
import vaccinationmanagement.repository.LoaiPhanHoiRepository;
import vaccinationmanagement.service.FeedbackTypeService;
import vaccinationmanagement.service.support.QuerySupport;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackTypeServiceImpl implements FeedbackTypeService {

    private static final List<String> SORTABLE_FIELDS = List.of("maLoaiPhanHoi", "tenPhanHoi");
    private static final String DUPLICATE_NAME = "Tên loại phản hồi đã tồn tại";

    private final LoaiPhanHoiRepository loaiPhanHoiRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoaiPhanHoiResponse> searchFeedbackTypes(String keyword, Pageable pageable) {
        QuerySupport.validateSortFields(pageable.getSort(), SORTABLE_FIELDS);
        return PageResponse.from(loaiPhanHoiRepository.searchFeedbackTypes(QuerySupport.toLikePattern(keyword), pageable)
                .map(LoaiPhanHoiResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public LoaiPhanHoiResponse getFeedbackTypeById(Long maLoaiPhanHoi) {
        return LoaiPhanHoiResponse.fromEntity(findFeedbackTypeById(maLoaiPhanHoi));
    }

    @Override
    @Transactional
    public LoaiPhanHoiResponse createFeedbackType(LoaiPhanHoiRequest request) {
        String ten = request.tenPhanHoi().trim();
        if (loaiPhanHoiRepository.existsActiveFeedbackTypeWithName(ten)) {
            throw new ConflictException(DUPLICATE_NAME);
        }
        return LoaiPhanHoiResponse.fromEntity(loaiPhanHoiRepository.save(LoaiPhanHoi.builder().tenPhanHoi(ten).build()));
    }

    @Override
    @Transactional
    public LoaiPhanHoiResponse updateFeedbackType(Long maLoaiPhanHoi, LoaiPhanHoiRequest request) {
        LoaiPhanHoi loaiPhanHoi = findFeedbackTypeById(maLoaiPhanHoi);
        String ten = request.tenPhanHoi().trim();
        if (loaiPhanHoiRepository.existsOtherActiveFeedbackTypeWithName(ten, maLoaiPhanHoi)) {
            throw new ConflictException(DUPLICATE_NAME);
        }
        loaiPhanHoi.setTenPhanHoi(ten);
        return LoaiPhanHoiResponse.fromEntity(loaiPhanHoi);
    }

    @Override
    @Transactional
    public void deleteFeedbackType(Long maLoaiPhanHoi) {
        findFeedbackTypeById(maLoaiPhanHoi).setThoiGianXoa(LocalDateTime.now());
    }

    private LoaiPhanHoi findFeedbackTypeById(Long maLoaiPhanHoi) {
        return loaiPhanHoiRepository.findActiveFeedbackTypeById(maLoaiPhanHoi)
                .orElseThrow(() -> new ResourceNotFoundException("loại phản hồi", maLoaiPhanHoi));
    }
}
