package hospital.service;

import hospital.exception.*;
import hospital.model.User;
import hospital.repository.UserRepository;
import hospital.security.Permission;
import hospital.security.Role;
import hospital.security.RoleFactory;
import hospital.util.PasswordHasher;
import java.util.regex.Pattern;

public class AuthService extends BaseService {
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_.]{3,20}");
    private final UserRepository userRepo;

    public AuthService(UserRepository userRepo) { this.userRepo = userRepo; }

    /** The same message is used for "unknown user" and "wrong password" so attackers learn nothing. */
    public User login(String username, String password) throws InvalidInputException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new InvalidInputException("credentials", "Please enter both username and password.");
        }
        User user = userRepo.findByUsername(username);
        if (user == null || !PasswordHasher.matches(password, user.getPasswordHash())) {
            throw new InvalidInputException("credentials", "Invalid username or password.");
        }
        if (!user.isActive()) {
            throw new InvalidInputException("credentials", "This account is deactivated. Contact the administrator.");
        }
        return user;
    }

    public User login(String username, String password, String selectedRole) throws InvalidInputException {
        User user = login(username, password); // password is checked first
        if (!user.getRole().getName().equalsIgnoreCase(selectedRole)) {
            throw new InvalidInputException("role", "This account is not registered as " + selectedRole + ".");
        }
        return user;
    }

    public User createUser(User admin, String username, String password, String fullName, String roleName)
            throws HospitalException {
        requirePermission(admin, Permission.MANAGE_USERS);
        String u = username == null ? "" : username.trim();
        String n = fullName == null ? "" : fullName.trim();
        if (!USERNAME.matcher(u).matches())
            throw new InvalidInputException("username", "Username must be 3-20 letters, digits, '_' or '.'.");
        if (password == null || password.length() < 6)
            throw new InvalidInputException("password", "Password must be at least 6 characters.");
        if (n.length() < 3 || n.contains("|"))
            throw new InvalidInputException("fullName", "Full name must be at least 3 characters and cannot contain '|'.");
        Role role = RoleFactory.fromName(roleName);
        if (userRepo.findByUsername(u) != null)
            throw new InvalidInputException("username", "Username already exists.");
        User user = new User(u, PasswordHasher.hash(password), n, role, true);
        userRepo.save(user);
        return user;
    }

    public void changeRole(User admin, String username, Role newRole) throws HospitalException {
        requirePermission(admin, Permission.MANAGE_USERS);
        User target = requireUser(username);
        Role old = target.getRole();
        target.setRole(newRole);
        try {
            userRepo.save(target);
        } catch (StorageException e) {
            target.setRole(old); // undo, so memory matches disk
            throw e;
        }
    }

    public void setUserActive(User admin, String username, boolean active) throws HospitalException {
        requirePermission(admin, Permission.MANAGE_USERS);
        if (!active && admin.getUsername().equals(username))
            throw new InvalidInputException("username", "You cannot deactivate your own account.");
        User target = requireUser(username);
        boolean old = target.isActive();
        target.setActive(active);
        try {
            userRepo.save(target);
        } catch (StorageException e) {
            target.setActive(old);
            throw e;
        }
    }

    private User requireUser(String username) throws EntityNotFoundException {
        User u = userRepo.findByUsername(username);
        if (u == null) throw new EntityNotFoundException("User", username);
        return u;
    }
}
