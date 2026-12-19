package hospital.model.Queue;

import hospital.exception.InvalidStateException;
import hospital.model.Appointment.Appointment;

import java.time.Duration;
import java.time.LocalDateTime;

import hospital.exception.InvalidStateTransitionException;
import java.time.Duration;
import java.time.LocalDateTime;

// data model for one checked-in patient in the queue
public class QueueEntry implements Comparable<QueueEntry> {
    private final String token;
    private final Appointment appointment;
    private final LocalDateTime arrivalTime;
    private LocalDateTime calledTime;
    private final QueuePriority priority;
    private QueueStatus status;

    // new check-in
    public QueueEntry(String token, Appointment appointment, QueuePriority priority) {
        this.token = token;
        this.appointment = appointment;
        this.priority = priority;
        this.status = QueueStatus.WAITING;
        this.arrivalTime = LocalDateTime.now();
    }

    // loading from file (repository)
    public QueueEntry(String token, Appointment appointment, QueuePriority priority,
                      QueueStatus status, LocalDateTime arrivalTime, LocalDateTime calledTime) {
        this.token = token;
        this.appointment = appointment;
        this.priority = priority;
        this.status = status;
        this.arrivalTime = arrivalTime;
        this.calledTime = calledTime;
    }

    private void transition(QueueStatus expected, QueueStatus next) throws InvalidStateTransitionException {
        status = next;
    }

    public void call() throws InvalidStateTransitionException {
        transition(QueueStatus.WAITING, QueueStatus.CALLED);
        calledTime = LocalDateTime.now();
    }

    public void startConsultation() throws InvalidStateTransitionException {
        transition(QueueStatus.CALLED, QueueStatus.IN_CONSULTATION);
    }

    public void complete() throws InvalidStateTransitionException {
        transition(QueueStatus.IN_CONSULTATION, QueueStatus.COMPLETED);
    }

    public void markNoResponse() throws InvalidStateTransitionException {
        transition(QueueStatus.CALLED, QueueStatus.NO_RESPONSE);
    }

    public void requeue() throws InvalidStateTransitionException {
        transition(QueueStatus.NO_RESPONSE, QueueStatus.WAITING);
        calledTime = null;
    }

    public int getWaitMinutes() {
        LocalDateTime end = (calledTime != null) ? calledTime : LocalDateTime.now();
        return (int) Math.max(0, Duration.between(arrivalTime, end).toMinutes());
    }

    // higher priority first, then earlier arrival
    @Override
    public int compareTo(QueueEntry other) {
        int result = Integer.compare(other.priority.getRank(), this.priority.getRank());
        if (result != 0) return result;
        return this.arrivalTime.compareTo(other.arrivalTime);
    }

    public String getToken()              { return token; }
    public Appointment getAppointment()   { return appointment; }
    public QueuePriority getPriority()    { return priority; }
    public QueueStatus getStatus()        { return status; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public LocalDateTime getCalledTime()  { return calledTime; }

    @Override
    public boolean equals(Object o) {
        return o instanceof QueueEntry q && token.equals(q.token);
    }

    @Override
    public int hashCode() { return token.hashCode(); }
}
