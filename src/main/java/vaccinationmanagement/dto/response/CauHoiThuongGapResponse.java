package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.ThacMacTuVan;

import java.time.LocalDateTime;

public record CauHoiThuongGapResponse(
        Long maCauHoi,
        String noiDungCauHoi,
        String noiDungTraLoi,
        LocalDateTime thoiGianTraLoi
) {

    public static CauHoiThuongGapResponse fromEntity(ThacMacTuVan e) {
        return new CauHoiThuongGapResponse(
                e.getMaCauHoi(), e.getNoiDungCauHoi(), e.getNoiDungTraLoi(), e.getThoiGianTraLoi());
    }
}
