package hospital.exception;

import hospital.security.Permission;

public class UnauthorizedException extends HospitalException {
    private final Permission requiredPermission;

    public UnauthorizedException(Permission requiredPermission) {
        super("You are not allowed to do this (requires " + requiredPermission + ").");
        this.requiredPermission = requiredPermission;
    }
    public Permission getRequiredPermission() { return requiredPermission; }
}
