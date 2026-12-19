package hospital.security;

/** A role decides which permissions its users have. New roles = new class, no existing code changes (OCP). */
public interface Role {
    String getName();
    boolean can(Permission p);
}
