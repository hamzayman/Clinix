package hospital.model;

// summary numbers shown on the main dashboard
public record DashboardSummary(
        int totalPatients,
        int todayAppointments,
        int waitingQueue,
        int completedConsultations,
        int cancellations,
        double todayRevenue,
        int lowStockMedications) {
}
