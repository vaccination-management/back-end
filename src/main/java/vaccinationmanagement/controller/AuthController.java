package vaccinationmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vaccinationmanagement.dto.request.LoginRequest;
import vaccinationmanagement.dto.request.RefreshTokenRequest;
import vaccinationmanagement.dto.request.RegisterRequest;
import vaccinationmanagement.dto.response.AuthResponse;
import vaccinationmanagement.dto.response.TaiKhoanResponse;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.service.AuthService;

@Tag(name = "Auth", description = "Đăng ký, đăng nhập, làm mới token, đăng xuất")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Đăng ký tài khoản khách hàng")
    @SecurityRequirements
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public TaiKhoanResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @Operation(summary = "Đăng nhập, nhận access token và refresh token")
    @SecurityRequirements
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Cấp lại access token bằng refresh token")
    @SecurityRequirements
    @PostMapping("/refresh-token")
    public AuthResponse refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refreshToken(request);
    }

    @Operation(summary = "Đăng xuất, thu hồi refresh token")
    @SecurityRequirements
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request);
    }

    @Operation(summary = "Thông tin tài khoản đang đăng nhập")
    @GetMapping("/me")
    public TaiKhoanResponse me(@AuthenticationPrincipal Jwt jwt) {
        return authService.getCurrentAccount(JwtService.getAccountId(jwt));
    }
}
