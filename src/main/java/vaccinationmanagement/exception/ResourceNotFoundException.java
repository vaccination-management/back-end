package vaccinationmanagement.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Object id) {
        super("Không tìm thấy " + resourceName + " với mã " + id);
    }
}
