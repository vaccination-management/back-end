package vaccinationmanagement.service;

import vaccinationmanagement.dto.request.LoginRequest;
import vaccinationmanagement.dto.request.RefreshTokenRequest;
import vaccinationmanagement.dto.request.RegisterRequest;
import vaccinationmanagement.dto.response.AuthResponse;
import vaccinationmanagement.dto.response.TaiKhoanChiTietResponse;
import vaccinationmanagement.dto.response.TaiKhoanResponse;

public interface AuthService {

    TaiKhoanResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);

    TaiKhoanChiTietResponse getProfile(Long maTaiKhoan);
}
