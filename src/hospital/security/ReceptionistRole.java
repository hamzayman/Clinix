package hospital.security;

import java.util.EnumSet;
import java.util.Set;

public class ReceptionistRole implements Role {
    private static final Set<Permission> PERMISSIONS = EnumSet.of(
            Permission.REGISTER_PATIENT, Permission.EDIT_PATIENT, Permission.BOOK_APPOINTMENT,
            Permission.MANAGE_QUEUE, Permission.VIEW_SCHEDULE);

    @Override public String getName() { return "RECEPTIONIST"; }
    @Override public boolean can(Permission p) { return PERMISSIONS.contains(p); }
}
