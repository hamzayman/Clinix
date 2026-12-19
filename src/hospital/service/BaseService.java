package hospital.service;

import hospital.exception.UnauthorizedException;
import hospital.model.User;
import hospital.security.Permission;

/** Shared permission checks, reused by every service (one place to change the rule). */
public abstract class BaseService {
    protected void requirePermission(User user, Permission p) throws UnauthorizedException {
        if (user == null || !user.isActive() || !user.hasPermission(p)) {
            throw new UnauthorizedException(p);
        }
    }

    /** Passes when the user has at least one of the permissions. */
    protected void requireAnyPermission(User user, Permission... permissions) throws UnauthorizedException {
        if (user != null && user.isActive()) {
            for (Permission p : permissions) if (user.hasPermission(p)) return;
        }
        throw new UnauthorizedException(permissions[0]);
    }
}
