package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;

public record VacXinSearchRequest(
        @Parameter(description = "Tìm trong tên, loại vắc xin, phòng trị bệnh")
        String keyword,

        @Parameter(description = "Loại vắc xin, ví dụ: bất hoạt, tái tổ hợp")
        String loaiVacXin,

        @Parameter(description = "Bệnh cần phòng, ví dụ: cúm, viêm gan B")
        String phongTriBenh,

        @Parameter(description = "Nước sản xuất")
        String nuocSanXuat,

        @Parameter(description = "Độ tuổi tiêm chủng, ví dụ: tháng tuổi, mọi lứa tuổi")
        String doTuoi,

        @Parameter(description = "true: chỉ vắc xin còn hàng, false: chỉ vắc xin hết hàng")
        Boolean conHang
) {
}
