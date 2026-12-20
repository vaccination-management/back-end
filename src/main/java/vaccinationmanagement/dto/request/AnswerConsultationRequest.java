package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnswerConsultationRequest(
        @NotBlank(message = "Nội dung trả lời không được để trống")
        @Size(max = 2000, message = "Nội dung trả lời tối đa 2000 ký tự")
        String noiDungTraLoi
) {
}
