package hospital;

import hospital.exception.HospitalException;
import hospital.gui.LoginFrame;
import hospital.observer.EventPublisher;
import hospital.repository.*;
import hospital.service.*;
import hospital.service.BillingService.BillingService;
import hospital.util.DataSeeder;
import hospital.validation.DepartmentValidator;
import hospital.validation.DoctorValidator;
import hospital.validation.PatientValidator;
import hospital.validation.PaymentValidator;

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
                AppointmentRepository appointmentRepo = new AppointmentRepository();
                ConsultationRepository consultationRepo = new ConsultationRepository();
                PrescriptionRepository prescriptionRepo = new PrescriptionRepository();
                InvoiceRepository invoiceRepo = new InvoiceRepository();

                // Observer
                EventPublisher eventPublisher = new EventPublisher();

                // Seed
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

                AppointmentService appointmentService =
                        new AppointmentService(appointmentRepo, patientRepo, doctorRepo);

                ConsultationService consultationService =
                        new ConsultationService(consultationRepo, prescriptionRepo, appointmentRepo);

                BillingService billingService =
                        new BillingService(invoiceRepo, new PaymentValidator());

                // AppContext — exact 8 arguments in order:
                // authService, patientService, doctorService, departmentService,
                // appointmentService, consultationService, billingService, eventPublisher
                AppContext ctx = new AppContext(
                        authService,
                        patientService,
                        doctorService,
                        departmentService,
                        appointmentService,
                        consultationService,
                        billingService,
                        eventPublisher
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