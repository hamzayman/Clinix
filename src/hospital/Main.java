package hospital;

import hospital.exception.HospitalException;
import hospital.gui.LoginFrame;
import hospital.gui.Theme;
import hospital.repository.PatientRepository;
import hospital.repository.UserRepository;
import hospital.repository.DoctorRepository;
import hospital.repository.DepartmentRepository;
import hospital.service.AuthService;
import hospital.service.PatientService;
import hospital.service.DoctorService;
import hospital.service.DepartmentService;
import hospital.util.DataSeeder;
import hospital.validation.DepartmentValidator;
import hospital.validation.DoctorValidator;
import hospital.validation.PatientValidator;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {


        SwingUtilities.invokeLater(() -> {
            try {
                // Repositories — order matters: DoctorRepository before DepartmentRepository
                UserRepository userRepo = new UserRepository();
                PatientRepository patientRepo = new PatientRepository();
                DoctorRepository doctorRepo = new DoctorRepository();
                DepartmentRepository departmentRepo = new DepartmentRepository(doctorRepo);

                // Seed initial data
                DataSeeder.seedIfEmpty(userRepo);
                DataSeeder.seedPatientsIfEmpty(patientRepo);

                // Services
                AuthService authService = new AuthService(userRepo);

                PatientService patientService =
                        new PatientService(patientRepo, new PatientValidator());

                DoctorService doctorService =
                        new DoctorService(doctorRepo, new DoctorValidator());

                DepartmentService departmentService =
                        new DepartmentService(departmentRepo, doctorRepo, new DepartmentValidator());

                // Application context
                AppContext ctx = new AppContext(
                        authService,
                        patientService,
                        doctorService,
                        departmentService
                );

                new LoginFrame(ctx).setVisible(true);

            } catch (HospitalException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "The application cannot start:\n" + e.getMessage(),
                        "Startup error",
                        JOptionPane.ERROR_MESSAGE
                );

                System.exit(1);
            }
        });
    }
}