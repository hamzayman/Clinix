package hospital.security;

import hospital.exception.InvalidInputException;
import java.util.List;
//hna ana b3ml el object bdl ma el caller ystkhdm "new"
/** Factory Method (creational): turns a stored/typed role name into a Role object. */
public final class RoleFactory {
    private RoleFactory() { }

    public static Role fromName(String name) throws InvalidInputException { //bhot string da --> object conversion in one place only
        String key = name == null ? "" : name.trim().toUpperCase();
        return switch (key) {
            case "ADMIN"        -> new AdminRole();
            case "RECEPTIONIST" -> new ReceptionistRole();
            case "DOCTOR"       -> new DoctorRole();
            case "PHARMACIST"   -> new PharmacistRole();
            case "ACCOUNTANT"   -> new AccountantRole();
            default -> throw new InvalidInputException("role", "Unknown role: " + name);
        };
    }

    public static List<String> roleNames() {
        return List.of("ADMIN", "RECEPTIONIST", "DOCTOR", "PHARMACIST", "ACCOUNTANT");
    }
}
