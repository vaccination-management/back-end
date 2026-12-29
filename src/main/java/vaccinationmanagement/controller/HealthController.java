package vaccinationmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vaccinationmanagement.dto.response.HealthResponse;

@Tag(name = "Health", description = "Kiểm tra backend còn chạy")
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @Operation(summary = "Kiểm tra backend còn chạy (không truy vấn database)")
    @SecurityRequirements
    @GetMapping
    public HealthResponse getHealthStatus() {
        return HealthResponse.up();
    }
}
