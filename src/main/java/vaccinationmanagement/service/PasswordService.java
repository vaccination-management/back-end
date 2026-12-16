package vaccinationmanagement.service;

import vaccinationmanagement.dto.request.ChangePasswordRequest;
import vaccinationmanagement.dto.request.ForgotPasswordRequest;
import vaccinationmanagement.dto.request.ResetPasswordRequest;

public interface PasswordService {

    void changePassword(Long maTaiKhoan, ChangePasswordRequest request);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);
}
