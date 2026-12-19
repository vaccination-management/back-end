package vaccinationmanagement.dto.request;

import io.swagger.v3.oas.annotations.Parameter;

public record HoSoBenhAnSearchRequest(
        @Parameter(description = "Tìm theo họ tên, số điện thoại, email của khách hàng")
        String keyword,

        Long maNguoiDung
) {
}
