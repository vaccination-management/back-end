package vaccinationmanagement.mail;

public record PasswordResetRequestedEvent(
        String email,
        String hoTen,
        String tenDangNhap,
        String resetLink,
        long expiresInMinutes
) {
}
