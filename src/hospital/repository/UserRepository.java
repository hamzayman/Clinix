package hospital.repository;

import hospital.exception.InvalidInputException;
import hospital.exception.StorageException;
import hospital.model.User;
import hospital.security.RoleFactory;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Line format: username|passwordHash|fullName|active|ROLE */
public class UserRepository extends FileRepository<User> {
    public UserRepository() throws StorageException { this(Paths.get("data", "users.txt")); }
    public UserRepository(Path file) throws StorageException { super(file); }

    @Override protected String idOf(User u) { return u.getUsername(); }

    @Override protected String toLine(User u) {
        return String.join("|", u.getUsername(), u.getPasswordHash(), u.getFullName(),
                String.valueOf(u.isActive()), u.getRole().getName());
    }

    @Override protected User fromLine(String line) throws StorageException {
        String[] f = line.split("\\|", -1);
        if (f.length != 5) throw new StorageException("Corrupted user record: " + line, null);
        try {
            return new User(f[0], f[1], f[2], RoleFactory.fromName(f[4]), Boolean.parseBoolean(f[3]));
        } catch (InvalidInputException e) {
            throw new StorageException("Corrupted user record (bad role): " + line, e);
        }
    }

    public User findByUsername(String username) {
        return username == null ? null : findById(username.trim());
    }
}
