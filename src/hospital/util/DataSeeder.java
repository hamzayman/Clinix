package hospital.util;

import hospital.exception.StorageException;
import hospital.model.Patient;
import hospital.model.User;
import hospital.repository.PatientRepository;
import java.time.LocalDate;
import hospital.repository.UserRepository;
import hospital.security.RoleFactory;
import hospital.exception.InvalidInputException;

/** Creates demo accounts on the very first run . */
//law el file mesh empty -->it does nothing
public final class DataSeeder {
    private DataSeeder() {
    }

    public static void seedIfEmpty(UserRepository repo) throws StorageException, InvalidInputException {
        if (!repo.findAll().isEmpty())
            return;
        add(repo, "admin", "admin123", "System Administrator", "ADMIN");
        add(repo, "reception", "reception1", "Mona Reception", "RECEPTIONIST");
        add(repo, "doctor", "doctor123", "Dr. Ahmed", "DOCTOR");
        add(repo, "pharmacist", "pharma123", "Sara Pharmacist", "PHARMACIST");
        add(repo, "accountant", "account1", "Omar Accountant", "ACCOUNTANT");
    }

    private static void add(UserRepository repo, String username, String password, String fullName, String role)
            throws StorageException, InvalidInputException {
        repo.save(new User(username, PasswordHasher.hash(password), fullName, RoleFactory.fromName(role), true));
    }

    public static void seedPatientsIfEmpty(PatientRepository repo) throws StorageException { //nafs el haga bas lel patients
        if (!repo.findAll().isEmpty())
            return;
        repo.save(new Patient("P-1001", "hamza ayman", "01012345678", "12 Nile St, Alexandria",
                LocalDate.of(1992, 3, 14), "01112223334", true));
        repo.save(new Patient("P-1002", "salwa mohamed", "01024567890", "5 Corniche Rd, Alexandria",
                LocalDate.of(2005, 7, 2), "01098765432", true));
        repo.save(new Patient("P-1003", "moaaz mohamed", "01037891234", "88 Salah Salem St, Cairo",
                LocalDate.of(1980, 11, 21), "01201112223", true));
        repo.save(new Patient("P-1004", "nour waleed", "01041112222", "3 Palace Sq, Giza", LocalDate.of(2018, 1, 9),
                "01055566677", true));
        repo.save(new Patient("P-1005", "Karim Mostafa", "01055556666", "40 Port Said St, Alexandria",
                LocalDate.of(1997, 5, 30), "01233344455", false));
    }
}
