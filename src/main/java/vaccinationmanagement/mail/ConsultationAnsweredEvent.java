package vaccinationmanagement.mail;

public record ConsultationAnsweredEvent(
        String email,
        String hoTen,
        Long maCauHoi,
        String noiDungCauHoi,
        String noiDungTraLoi,
        boolean capNhat
) {
}
