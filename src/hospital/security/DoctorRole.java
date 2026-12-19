package hospital.security;

import java.util.EnumSet;
import java.util.Set;

public class DoctorRole implements Role {
    private static final Set<Permission> PERMISSIONS = EnumSet.of(
            Permission.VIEW_SCHEDULE, Permission.VIEW_MEDICAL_HISTORY, Permission.MANAGE_QUEUE,
            Permission.RECORD_CONSULTATION, Permission.PRESCRIBE_MEDICATION);

    @Override public String getName() { return "DOCTOR"; }
    @Override public boolean can(Permission p) { return PERMISSIONS.contains(p); }
}
