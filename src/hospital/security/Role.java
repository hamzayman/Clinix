package hospital.security;

public interface Role {
    String getName();
    boolean can(Permission p);
}
