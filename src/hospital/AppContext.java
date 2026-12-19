package hospital;

import hospital.service.AuthService;
import hospital.service.PatientService;

/**
 * Holds the services the GUI needs. Add one field per new service instead of
 * changing every constructor.
 */
public record AppContext(AuthService authService, PatientService patientService) {
}
