package hospital.model;

import hospital.security.Permission;
import hospital.security.Role;

public class User {
    private final String username;
    private final String passwordHash;
    private final String fullName;
    private boolean active;
    private Role role;

    public User(String username, String passwordHash, String fullName, Role role, boolean active) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
        this.active = active;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean hasPermission(Permission p) { return role.can(p); }
}
