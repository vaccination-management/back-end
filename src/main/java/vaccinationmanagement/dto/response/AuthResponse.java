package vaccinationmanagement.dto.response;

public record AuthResponse(
        String tokenType,
        String accessToken,
        long accessTokenExpiresIn,
        String refreshToken,
        long refreshTokenExpiresIn,
        TaiKhoanResponse taiKhoan
) {
}
