package vaccinationmanagement.service.support;

import org.springframework.data.domain.Sort;
import vaccinationmanagement.exception.BadRequestException;

import java.util.List;
import java.util.Locale;

public final class QuerySupport {

    private QuerySupport() {
    }

    public static void validateSortFields(Sort sort, List<String> allowedFields) {
        for (Sort.Order order : sort) {
            if (!allowedFields.contains(order.getProperty())) {
                throw new BadRequestException("Không thể sắp xếp theo trường '" + order.getProperty()
                        + "'. Các trường hợp lệ: " + String.join(", ", allowedFields));
            }
        }
    }

    public static String toLikePattern(String keyword) {
        String value = blankToNull(keyword);
        return value == null ? null : "%" + value.toLowerCase(Locale.ROOT) + "%";
    }

    public static String toUpperCaseOrNull(String value) {
        String trimmed = blankToNull(value);
        return trimmed == null ? null : trimmed.toUpperCase(Locale.ROOT);
    }

    public static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
