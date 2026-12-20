package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateConsultationFaqRequest(
        @NotNull(message = "Vui lòng chọn có đưa vào câu hỏi thường gặp hay không")
        Boolean laCauHoiThuongGap
) {
}
