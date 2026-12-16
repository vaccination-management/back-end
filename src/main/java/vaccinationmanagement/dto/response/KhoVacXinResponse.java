package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.KhoVacXin;

import java.time.LocalDate;

public record KhoVacXinResponse(
        Long maLoKho,
        Long maVacXin,
        String tenVacXin,
        String soLo,
        LocalDate ngayNhan,
        LocalDate hanSuDung,
        Integer soLuongTon,
        String tinhTrang
) {

    public static KhoVacXinResponse fromEntity(KhoVacXin e) {
        return new KhoVacXinResponse(
                e.getMaLoKho(),
                e.getVacXin().getMaVacXin(),
                e.getVacXin().getTenVacXin(),
                e.getSoLo(),
                e.getNgayNhan(),
                e.getHanSuDung(),
                e.getSoLuongTon(),
                e.getTinhTrang());
    }
}
