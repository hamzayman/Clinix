package hospital.service;

import hospital.exception.HospitalException;
import hospital.model.Appointment.Appointment;
import hospital.model.DashboardSummary;
import hospital.model.Patient;
import hospital.model.Queue.QueueEntry;
import hospital.model.Queue.QueuePriority;
import hospital.model.User;
import hospital.payment.Invoice;
import hospital.payment.Payment;
import hospital.service.BillingService.BillingService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

// Facade: single entry point for the GUI so screens don't depend on every service

public class HospitalFacade {
    private final AuthService authService;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final DepartmentService departmentService;
    private final AppointmentService appointmentService;
    private final QueueService queueService;
    private final ConsultationService consultationService;
    private final PharmacyService pharmacyService;
    private final BillingService billingService;
    private final ReportService reportService;
    private User currentUser;

    public HospitalFacade(AuthService authService, PatientService patientService,
                          DoctorService doctorService, DepartmentService departmentService,
                          AppointmentService appointmentService, QueueService queueService,
                          ConsultationService consultationService, PharmacyService pharmacyService,
                          BillingService billingService, ReportService reportService) {
        this.authService = authService;
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.departmentService = departmentService;
        this.appointmentService = appointmentService;
        this.queueService = queueService;
        this.consultationService = consultationService;
        this.pharmacyService = pharmacyService;
        this.billingService = billingService;
        this.reportService = reportService;
    }

    public User login(String username, String password) throws HospitalException {
        currentUser = authService.login(username, password);
        return currentUser;
    }

    public void logout() { currentUser = null; }
    public User getCurrentUser() { return currentUser; }

    public Patient registerPatient(String name, String phone, String address,
                                   LocalDate dob, String emergencyContact) throws HospitalException {
        return patientService.registerPatient(currentUser, name, phone, address, dob, emergencyContact);
    }

    public Appointment bookAppointment(String patientId, String doctorId,
                                       LocalDate date, LocalTime start) throws HospitalException {
        return appointmentService.bookAppointment(currentUser, patientId, doctorId, date, start);
    }

    public QueueEntry checkInPatient(String appointmentId, QueuePriority priority) throws HospitalException {
        return queueService.checkIn(currentUser, appointmentId, priority);
    }

    public QueueEntry callNextPatient(String doctorId) throws HospitalException {
        return queueService.callNext(currentUser, doctorId);
    }

    public Invoice completeVisit(String consultationId, String patientId, double consultationFee)
            throws HospitalException {
        consultationService.completeConsultation(currentUser, consultationId);
        return billingService.generateInvoice(currentUser, patientId, consultationFee);
    }

    public void dispensePrescription(String prescriptionId, Map<String, Integer> quantities)
            throws HospitalException {
        pharmacyService.dispense(currentUser, prescriptionId, quantities);
    }

    public Payment recordPayment(String invoiceId, double amount, String method) throws HospitalException {
        return billingService.recordPayment(currentUser, invoiceId, amount, method);
    }

    public DashboardSummary getDashboardSummary() throws HospitalException {
        return reportService.getDashboardSummary(currentUser);
    }

    // service getters for screens that need module-specific actions
    public AuthService getAuthService()                 { return authService; }
    public PatientService getPatientService()           { return patientService; }
    public DoctorService getDoctorService()             { return doctorService; }
    public DepartmentService getDepartmentService()     { return departmentService; }
    public AppointmentService getAppointmentService()   { return appointmentService; }
    public QueueService getQueueService()               { return queueService; }
    public ConsultationService getConsultationService() { return consultationService; }
    public PharmacyService getPharmacyService()         { return pharmacyService; }
    public BillingService getBillingService()           { return billingService; }
    public ReportService getReportService()             { return reportService; }
}
