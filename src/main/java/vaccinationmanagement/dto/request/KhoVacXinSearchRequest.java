package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import vaccinationmanagement.entity.enumeration.TinhTrangLoKho;

public record KhoVacXinSearchRequest(
        @Parameter(description = "Tìm trong tên vắc xin, loại, nước sản xuất, độ tuổi, số lô")
        String keyword,

        @Parameter(description = "Chỉ các lô của vắc xin này")
        Long maVacXin,

        @Parameter(description = "CON_HANG, HET_HANG hoặc HET_HAN")
        TinhTrangLoKho tinhTrang
) {
}
