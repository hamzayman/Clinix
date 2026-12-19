package hospital.security;

import java.util.EnumSet;
import java.util.Set;

public class PharmacistRole implements Role {
    private static final Set<Permission> PERMISSIONS = EnumSet.of(
            Permission.DISPENSE_MEDICATION, Permission.MANAGE_INVENTORY);

    @Override public String getName() { return "PHARMACIST"; }
    @Override public boolean can(Permission p) { return PERMISSIONS.contains(p); }
}
