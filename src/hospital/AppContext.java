package hospital;

import hospital.service.AppointmentService;
import hospital.service.AuthService;
import hospital.service.DepartmentService;
import hospital.service.DoctorService;
import hospital.service.PatientService;

public record AppContext(
        AuthService authService,
        PatientService patientService,
        DoctorService doctorService,
        DepartmentService departmentService,
        AppointmentService appointmentService
) {}