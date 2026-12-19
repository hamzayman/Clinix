package hospital.model;

import java.time.LocalDate;
//de el data model for one registered patient
public class Patient extends Person {
    private final String patientId;
    private final String emergencyContact;
    private boolean active;

    public Patient(String patientId, String name, String phone, String address,
                   LocalDate dateOfBirth, String emergencyContact, boolean active) {
        super(name, phone, address, dateOfBirth);
        this.patientId = patientId;
        this.emergencyContact = emergencyContact;
        this.active = active;
    }

    public String getPatientId() { return patientId; }
    public String getEmergencyContact() { return emergencyContact; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override public String toString() { return patientId + " - " + getName(); }
}
