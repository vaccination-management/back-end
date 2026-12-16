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
import vaccinationmanagement.dto.request.ChangePasswordRequest;
import vaccinationmanagement.dto.request.ForgotPasswordRequest;
import vaccinationmanagement.dto.request.LoginRequest;
import vaccinationmanagement.dto.request.RefreshTokenRequest;
import vaccinationmanagement.dto.request.RegisterRequest;
import vaccinationmanagement.dto.request.ResetPasswordRequest;
import vaccinationmanagement.dto.response.AuthResponse;
import vaccinationmanagement.dto.response.MessageResponse;
import vaccinationmanagement.dto.response.TaiKhoanChiTietResponse;
import vaccinationmanagement.dto.response.TaiKhoanResponse;
import vaccinationmanagement.security.JwtService;
import vaccinationmanagement.service.AuthService;
import vaccinationmanagement.service.PasswordService;

@Tag(name = "Auth", description = "Đăng ký, đăng nhập, làm mới token, đăng xuất, quản lý mật khẩu")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final PasswordService passwordService;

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

    @Operation(summary = "Thông tin tài khoản và hồ sơ của người đang đăng nhập")
    @GetMapping("/me")
    public TaiKhoanChiTietResponse me(@AuthenticationPrincipal Jwt jwt) {
        return authService.getProfile(JwtService.getAccountId(jwt));
    }

    @Operation(summary = "Đổi mật khẩu, đăng xuất khỏi mọi thiết bị khác")
    @PutMapping("/change-password")
    public MessageResponse changePassword(@AuthenticationPrincipal Jwt jwt,
                                          @Valid @RequestBody ChangePasswordRequest request) {
        passwordService.changePassword(JwtService.getAccountId(jwt), request);
        return new MessageResponse("Đổi mật khẩu thành công. Vui lòng đăng nhập lại trên các thiết bị khác.");
    }

    @Operation(summary = "Gửi email chứa liên kết đặt lại mật khẩu")
    @SecurityRequirements
    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordService.forgotPassword(request);
        return new MessageResponse(
                "Nếu email đã được đăng ký, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu. Vui lòng kiểm tra hộp thư.");
    }

    @Operation(summary = "Đặt lại mật khẩu bằng token trong email")
    @SecurityRequirements
    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordService.resetPassword(request);
        return new MessageResponse("Đặt lại mật khẩu thành công. Vui lòng đăng nhập bằng mật khẩu mới.");
    }
}
