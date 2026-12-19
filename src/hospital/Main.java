package hospital;

import hospital.exception.HospitalException;
import hospital.gui.LoginFrame;
import hospital.repository.PatientRepository;
import hospital.repository.UserRepository;
import hospital.service.AuthService;
import hospital.service.PatientService;
import hospital.util.DataSeeder;
import hospital.validation.PatientValidator;
import java.io.IOException;
import javax.swing.*;

/**
 * Composition root: the only place where concrete classes are wired together.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UserRepository userRepo = new UserRepository();
                PatientRepository patientRepo = new PatientRepository();
                DataSeeder.seedIfEmpty(userRepo);
                DataSeeder.seedPatientsIfEmpty(patientRepo);

                AppContext ctx = new AppContext(
                        new AuthService(userRepo),
                        new PatientService(patientRepo, new PatientValidator()));
                new LoginFrame(ctx).setVisible(true);
            } catch (HospitalException e) {
                JOptionPane.showMessageDialog(null,
                        "The application cannot start:\n" + e.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
