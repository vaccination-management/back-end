package vaccinationmanagement.security;

import java.util.Set;

public final class RoleNames {

    public static final String ADMIN = "ADMIN";
    public static final String NV_Y_TE = "NV_Y_TE";
    public static final String NV_KHO = "NV_KHO";
    public static final String NV_TAI_CHINH = "NV_TAI_CHINH";
    public static final String NV_HO_TRO = "NV_HO_TRO";
    public static final String NGUOI_DUNG = "NGUOI_DUNG";

    public static final Set<String> SYSTEM_ROLES =
            Set.of(ADMIN, NV_Y_TE, NV_KHO, NV_TAI_CHINH, NV_HO_TRO, NGUOI_DUNG);

    private RoleNames() {
    }
}
