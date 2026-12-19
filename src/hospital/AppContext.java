package hospital;

import hospital.service.AppointmentService;
import hospital.service.AuthService;
import hospital.service.DepartmentService;
import hospital.service.DoctorService;
import hospital.service.PatientService;

// holds the HospitalFacade and repositories so the GUI stays clean
public record AppContext(
        HospitalFacade facade,
        UserRepository userRepo,
        AppointmentRepository appointmentRepo,
        ConsultationRepository consultationRepo,
        PrescriptionRepository prescriptionRepo,
        MedicationRepository medicationRepo,
        InvoiceRepository invoiceRepo,
        QueueRepository queueRepo) {

    public AuthService authService()                 { return facade.getAuthService(); }
    public PatientService patientService()           { return facade.getPatientService(); }
    public DoctorService doctorService()             { return facade.getDoctorService(); }
    public DepartmentService departmentService()     { return facade.getDepartmentService(); }
    public AppointmentService appointmentService()   { return facade.getAppointmentService(); }
    public QueueService queueService()               { return facade.getQueueService(); }
    public ConsultationService consultationService() { return facade.getConsultationService(); }
    public PharmacyService pharmacyService()         { return facade.getPharmacyService(); }
    public BillingService billingService()           { return facade.getBillingService(); }
    public ReportService reportService()             { return facade.getReportService(); }
}
