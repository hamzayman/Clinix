package hospital.service;

import hospital.exception.*;
import hospital.model.Appointment.Appointment;
import hospital.model.Appointment.AppointmentStatus;
import hospital.model.Queue.QueueEntry;
import hospital.model.Queue.QueuePriority;
import hospital.model.Queue.QueueStatus;
import hospital.model.User;
import hospital.repository.AppointmentRepository;
import hospital.repository.QueueRepository;
import hospital.security.Permission;
import java.util.List;

// business rules for patient check-in and live waiting queue
public class QueueService extends BaseService {
    private final QueueRepository queueRepo;
    private final AppointmentRepository appointmentRepo;

    public QueueService(QueueRepository queueRepo, AppointmentRepository appointmentRepo) {
        this.queueRepo = queueRepo;
        this.appointmentRepo = appointmentRepo;
    }

    public synchronized QueueEntry checkIn(User user, String appointmentId, QueuePriority priority)
            throws HospitalException {
        requirePermission(user, Permission.MANAGE_QUEUE);
        Appointment apt = appointmentRepo.findById(appointmentId);
        if (apt == null) throw new EntityNotFoundException("Appointment", appointmentId);

        // prevent checking in the same appointment twice
        boolean alreadyInQueue = queueRepo.findAll().stream()
                .anyMatch(q -> q.getAppointment() != null
                        && q.getAppointment().getAppointmentID().equals(appointmentId)
                        && q.getStatus() != QueueStatus.COMPLETED);
        if (alreadyInQueue) {
            throw new InvalidInputException("appointmentId", "Appointment is already in the queue.");
        }

        apt.checkIn();
        appointmentRepo.save(apt);

        QueuePriority p = priority == null ? QueuePriority.NORMAL : priority;
        QueueEntry entry = new QueueEntry(queueRepo.nextId(), apt, p);
        queueRepo.save(entry);
        return entry;
    }

    public List<QueueEntry> getWaitingQueue(String doctorId) {
        return queueRepo.findByDoctor(doctorId).stream()
                .filter(q -> q.getStatus() == QueueStatus.WAITING || q.getStatus() == QueueStatus.CALLED)
                .toList();
    }

    public synchronized QueueEntry callNext(User user, String doctorId) throws HospitalException {
        requireAnyPermission(user, Permission.MANAGE_QUEUE, Permission.RECORD_CONSULTATION);
        QueueEntry next = queueRepo.findByDoctor(doctorId).stream()
                .filter(q -> q.getStatus() == QueueStatus.WAITING)
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Waiting patient for doctor", doctorId));
        next.call();
        queueRepo.save(next);
        return next;
    }

    public synchronized void markNoResponse(User user, String token) throws HospitalException {
        requireAnyPermission(user, Permission.MANAGE_QUEUE, Permission.RECORD_CONSULTATION);
        QueueEntry entry = queueRepo.findById(token);
        if (entry == null) throw new EntityNotFoundException("QueueEntry", token);
        entry.markNoResponse();
        queueRepo.save(entry);
    }

    public int getAverageWaitMinutes() {
        List<QueueEntry> all = queueRepo.findAll();
        if (all.isEmpty()) return 0;
        int total = 0;
        for (QueueEntry q : all) total += q.getWaitMinutes();
        return total / all.size();
    }
}
