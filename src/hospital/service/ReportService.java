package hospital.service;

import hospital.exception.UnauthorizedException;
import hospital.model.Appointment.Appointment;
import hospital.model.Appointment.AppointmentStatus;
import hospital.model.DashboardSummary;
import hospital.model.Queue.QueueStatus;
import hospital.model.User;
import hospital.payment.Invoice;
import hospital.payment.Payment;
import hospital.repository.*;
import hospital.security.Permission;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// aggregates dashboard metrics and operational reports
public class ReportService extends BaseService {
    private final PatientRepository patientRepo;
    private final AppointmentRepository appointmentRepo;
    private final InvoiceRepository invoiceRepo;
    private final MedicationRepository medicationRepo;
    private final QueueRepository queueRepo;

    public ReportService(PatientRepository patientRepo, AppointmentRepository appointmentRepo,
                         InvoiceRepository invoiceRepo, MedicationRepository medicationRepo,
                         QueueRepository queueRepo) {
        this.patientRepo = patientRepo;
        this.appointmentRepo = appointmentRepo;
        this.invoiceRepo = invoiceRepo;
        this.medicationRepo = medicationRepo;
        this.queueRepo = queueRepo;
    }

    public DashboardSummary getDashboardSummary(User user) throws UnauthorizedException {
        requireAnyPermission(user, Permission.VIEW_REPORTS, Permission.VIEW_BILLING_REPORTS,
                Permission.REGISTER_PATIENT, Permission.VIEW_SCHEDULE);
        LocalDate today = LocalDate.now();
        List<Appointment> todayApts = findByDate(today);

        int waiting = (int) queueRepo.findAll().stream()
                .filter(q -> q.getStatus() == QueueStatus.WAITING).count();
        int completed = (int) todayApts.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count();
        int cancelled = (int) todayApts.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.CANCELLED).count();

        return new DashboardSummary(
                patientRepo.findAll().size(),
                todayApts.size(),
                waiting,
                completed,
                cancelled,
                getRevenue(user, today, today),
                medicationRepo.findLowStock().size());
    }

    public double getRevenue(User user, LocalDate from, LocalDate to) throws UnauthorizedException {
        requireAnyPermission(user, Permission.VIEW_REPORTS, Permission.VIEW_BILLING_REPORTS,
                Permission.REGISTER_PATIENT, Permission.VIEW_SCHEDULE);
        double total = 0;
        for (Invoice inv : invoiceRepo.findAll()) {
            for (Payment p : inv.getPayments()) {
                LocalDate d = p.getDate();
                if (!d.isBefore(from) && !d.isAfter(to)) total += p.getAmount();
            }
        }
        return total;
    }

    public Map<DayOfWeek, Integer> getAppointmentsPerDay(User user, LocalDate weekStart)
            throws UnauthorizedException {
        requireAnyPermission(user, Permission.VIEW_REPORTS, Permission.VIEW_SCHEDULE);
        Map<DayOfWeek, Integer> counts = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = weekStart.plusDays(i);
            counts.put(day.getDayOfWeek(), findByDate(day).size());
        }
        return counts;
    }

    public int getCancellationCount(User user, LocalDate from, LocalDate to) throws UnauthorizedException {
        requirePermission(user, Permission.VIEW_REPORTS);
        return (int) appointmentRepo.findAll().stream()
                .filter(a -> !a.getDate().isBefore(from) && !a.getDate().isAfter(to)
                        && a.getStatus() == AppointmentStatus.CANCELLED)
                .count();
    }

    private List<Appointment> findByDate(LocalDate date) {
        return appointmentRepo.findAll().stream()
                .filter(a -> a.getDate().equals(date))
                .toList();
    }
}
