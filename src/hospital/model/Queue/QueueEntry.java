package hospital.model.Queue;

import hospital.exception.InvalidStateException;
import hospital.model.Appointment.Appointment;

import java.time.Duration;
import java.time.LocalDateTime;

public class QueueEntry implements Comparable<QueueEntry> {
    private String token;
    private Appointment appointment;
    private LocalDateTime arrivalTime;
    private LocalDateTime calledTime;
    private QueuePriority priority;
    private QueueStatus status;

    // New check-in
    public QueueEntry(String token, Appointment appointment, QueuePriority priority) {
        this.token = token;
        this.appointment = appointment;
        this.priority = priority;
        this.status = QueueStatus.WAITING;
        this.arrivalTime = LocalDateTime.now();
    }

    // Loading from file (repository)
    public QueueEntry(String token, Appointment appointment, QueuePriority priority,
                      QueueStatus status, LocalDateTime arrivalTime, LocalDateTime calledTime) {
        this.token = token;
        this.appointment = appointment;
        this.priority = priority;
        this.status = status;
        this.arrivalTime = arrivalTime;
        this.calledTime = calledTime;
    }

    private void transition(QueueStatus expected, QueueStatus next) throws InvalidStateException {
        if (status != expected) {
            throw new InvalidStateException("Cannot go to " + next + " from " + status);
        }
        status = next;
    }

    public void call() throws InvalidStateException {
        transition(QueueStatus.WAITING, QueueStatus.CALLED);
        calledTime = LocalDateTime.now();
    }

    public void startConsultation() throws InvalidStateException {
        transition(QueueStatus.CALLED, QueueStatus.IN_CONSULTATION);
    }

    public void complete() throws InvalidStateException {
        transition(QueueStatus.IN_CONSULTATION, QueueStatus.COMPLETED);
    }


    public void markNoResponse() throws InvalidStateException {
        transition(QueueStatus.CALLED, QueueStatus.NO_RESPONSE);
    }

    public void requeue() throws InvalidStateException {
        transition(QueueStatus.NO_RESPONSE, QueueStatus.WAITING);
        calledTime = null;
    }

    public int getWaitMinutes() {
        LocalDateTime end = (calledTime != null) ? calledTime : LocalDateTime.now();
        return (int) Duration.between(arrivalTime, end).toMinutes();
    }

    // Higher priority first, then earlier arrival
    @Override
    public int compareTo(QueueEntry other) {
        int result = Integer.compare(other.priority.getRank(), this.priority.getRank());
        if (result != 0) {
            return result;
        }
        return this.arrivalTime.compareTo(other.arrivalTime);
    }

    public String getToken() { return token; }
    public Appointment getAppointment() { return appointment; }
    public QueuePriority getPriority() { return priority; }
    public QueueStatus getStatus() { return status; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public LocalDateTime getCalledTime() { return calledTime; }
}