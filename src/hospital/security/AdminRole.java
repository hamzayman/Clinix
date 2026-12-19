package hospital.security;

import java.util.EnumSet;
import java.util.Set;

public class AdminRole implements Role {
    private static final Set<Permission> PERMISSIONS = EnumSet.of(
            Permission.MANAGE_USERS, Permission.MANAGE_DEPARTMENTS, Permission.MANAGE_DOCTORS,
            Permission.VIEW_REPORTS, Permission.VIEW_SCHEDULE);

    @Override public String getName() { return "ADMIN"; }
    @Override public boolean can(Permission p) { return PERMISSIONS.contains(p); }
}
