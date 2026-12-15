package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.LoaiPhanHoi;

public record LoaiPhanHoiResponse(Long maLoaiPhanHoi, String tenPhanHoi) {

    public static LoaiPhanHoiResponse fromEntity(LoaiPhanHoi e) {
        return new LoaiPhanHoiResponse(e.getMaLoaiPhanHoi(), e.getTenPhanHoi());
    }
}
