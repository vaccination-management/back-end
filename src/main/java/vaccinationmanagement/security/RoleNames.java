package vaccinationmanagement.security;

import java.util.Set;

public final class RoleNames {

    public static final String ADMIN = "ADMIN";
    public static final String NHAN_VIEN = "NHAN_VIEN";
    public static final String NGUOI_DUNG = "NGUOI_DUNG";

    public static final Set<String> SYSTEM_ROLES = Set.of(ADMIN, NHAN_VIEN, NGUOI_DUNG);

    private RoleNames() {
    }
}
