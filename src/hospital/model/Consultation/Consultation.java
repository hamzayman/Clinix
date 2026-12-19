package hospital.model.Consultation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
// data model for one medical consultation
public class Consultation {
    private final String consultationId;
    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private final LocalDate date;
    private String symptoms;
    private String bloodPressure;
    private int heartRate;
    private double temperature;
    private int oxygen;
    private String diagnosis;
    private String notes;
    private final List<String> requestedTests = new ArrayList<>();
    private boolean completed;
    public Consultation(String consultationId, String appointmentId, String patientId, String doctorId, LocalDate date) {
        this.consultationId = consultationId;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.symptoms = "";
        this.bloodPressure = "";
        this.diagnosis = "";
        this.notes = "";
    }

    public void recordVitals(String bp, int hr, double temp, int o2) {
        this.bloodPressure = bp == null ? "" : bp;
        this.heartRate = hr;
        this.temperature = temp;
        this.oxygen = o2;
    }
    public void requestTest(String testName) {
        if (testName != null && !testName.isBlank() && !requestedTests.contains(testName.trim())) {
            requestedTests.add(testName.trim());
        }
    }
    public void complete() { this.completed = true; }
    public String getConsultationId() { return consultationId; }
    public String getAppointmentId()  { return appointmentId; }
    public String getPatientId()      { return patientId; }
    public String getDoctorId()       { return doctorId; }
    public LocalDate getDate()        { return date; }
    public String getSymptoms()       { return symptoms; }
    public String getBloodPressure()  { return bloodPressure; }
    public int getHeartRate()         { return heartRate; }
    public double getTemperature()   { return temperature; }
    public int getOxygen()           { return oxygen; }
    public String getDiagnosis()     { return diagnosis; }
    public String getNotes()         { return notes; }
    public List<String> getRequestedTests() { return List.copyOf(requestedTests); }
    public boolean isCompleted()     { return completed; }

    public void setSymptoms(String symptoms)   { this.symptoms = symptoms; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
    public void setNotes(String notes)         { this.notes = notes; }}