package vaccinationmanagement.dto.request;

import jakarta.validation.constraints.NotNull;

public record RescheduleRegistrationRequest(
        @NotNull(message = "Mã lịch tiêm mới không được để trống")
        Long maLichTiem
) {
}
