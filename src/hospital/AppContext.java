package hospital;

import hospital.observer.EventPublisher;
import hospital.service.*;
import hospital.service.BillingService.BillingService;

public record AppContext(
        AuthService authService,
        PatientService patientService,
        DoctorService doctorService,
        DepartmentService departmentService,
        AppointmentService appointmentService,
        ConsultationService consultationService,
        BillingService billingService,
        EventPublisher eventPublisher
) {}