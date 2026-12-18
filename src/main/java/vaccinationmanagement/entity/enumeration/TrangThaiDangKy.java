package vaccinationmanagement.entity.enumeration;

import java.util.EnumSet;
import java.util.Set;

public enum TrangThaiDangKy {
    CHO_XAC_NHAN,
    DA_XAC_NHAN,
    DA_TIEM,
    DA_HUY,
    VANG_MAT;

    public static Set<TrangThaiDangKy> activeStatuses() {
        return EnumSet.of(CHO_XAC_NHAN, DA_XAC_NHAN);
    }

    public boolean isActive() {
        return this == CHO_XAC_NHAN || this == DA_XAC_NHAN;
    }
}
