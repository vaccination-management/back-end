package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.VaiTro;

public record VaiTroResponse(Long maVaiTro, String tenVaiTro, String moTa) {

    public static VaiTroResponse fromEntity(VaiTro e) {
        return new VaiTroResponse(e.getMaVaiTro(), e.getTenVaiTro(), e.getMoTa());
    }
}
