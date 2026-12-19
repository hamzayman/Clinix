package hospital;

import hospital.exception.HospitalException;
import hospital.gui.LoginFrame;
import hospital.observer.EventPublisher;
import hospital.repository.*;
import hospital.service.*;
import hospital.service.BillingService.BillingService;
import hospital.util.DataSeeder;
import hospital.validation.*;
import java.nio.file.Paths;
import javax.swing.*;

// composition root: wires repositories, services, and the facade together
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UserRepository userRepo = new UserRepository();
                PatientRepository patientRepo = new PatientRepository();
                DoctorRepository doctorRepo = new DoctorRepository();
                DepartmentRepository departmentRepo = new DepartmentRepository(doctorRepo);
                AppointmentRepository appointmentRepo = new AppointmentRepository();
                ConsultationRepository consultationRepo = new ConsultationRepository();
                PrescriptionRepository prescriptionRepo = new PrescriptionRepository();
                MedicationRepository medicationRepo = new MedicationRepository(Paths.get("data", "medications.txt"));
                InvoiceRepository invoiceRepo = new InvoiceRepository();
                QueueRepository queueRepo = new QueueRepository(appointmentRepo);

                EventPublisher eventPublisher = new EventPublisher();   // ← create publisher

                DataSeeder.seedIfEmpty(userRepo);
                DataSeeder.seedPatientsIfEmpty(patientRepo);

                HospitalFacade facade = new HospitalFacade(
                        new AuthService(userRepo),
                        new PatientService(patientRepo, new PatientValidator()),
                        new DoctorService(doctorRepo, new DoctorValidator()),
                        new DepartmentService(departmentRepo, doctorRepo, new DepartmentValidator()),
                        new AppointmentService(appointmentRepo, patientRepo, doctorRepo),
                        new QueueService(queueRepo, appointmentRepo),
                        new ConsultationService(consultationRepo, prescriptionRepo, appointmentRepo),
                        new PharmacyService(prescriptionRepo, medicationRepo),
                        new BillingService(invoiceRepo, new PaymentValidator()),
                        new ReportService(patientRepo, appointmentRepo, invoiceRepo, medicationRepo, queueRepo));

                AppContext ctx = new AppContext(
                        facade,
                        userRepo,
                        appointmentRepo,
                        consultationRepo,
                        prescriptionRepo,
                        medicationRepo,
                        invoiceRepo,
                        queueRepo,
                        eventPublisher                                    // ← 9th argument
                );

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