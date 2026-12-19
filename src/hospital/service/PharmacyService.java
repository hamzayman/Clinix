package hospital.service;

import hospital.exception.*;
import hospital.model.Consultation.Prescription;
import hospital.model.Consultation.PrescriptionItem;
import hospital.model.Consultation.PrescriptionStatus;
import hospital.model.Consultation.Medication;
import hospital.security.Permission;
import hospital.model.User;
import hospital.repository.MedicationRepository;
import hospital.repository.PrescriptionRepository;

import java.util.List;
import java.util.Map;

public class PharmacyService extends BaseService {
    private final PrescriptionRepository prescriptionRepo;
    private final MedicationRepository medicationRepo;

    public PharmacyService(PrescriptionRepository prescriptionRepo,
                           MedicationRepository medicationRepo) {
        this.prescriptionRepo = prescriptionRepo;
        this.medicationRepo = medicationRepo;
    }

    public List<Prescription> getPendingPrescriptions(User user) throws HospitalException {
        requirePermission(user, Permission.DISPENSE_MEDICATION);
        return prescriptionRepo.findPending();
    }

    // true if the pharmacy has enough stock for everything still left to dispense
    public boolean checkAvailability(String prescriptionId) throws HospitalException {
        Prescription rx = getPrescription(prescriptionId);
        for (PrescriptionItem item : rx.getItems()) {
            Medication med = medicationRepo.findById(item.getMedicationId());
            if (med == null || med.getStock() < item.getRemainingQuantity()) {
                return false;
            }
        }
        return true;
    }

    // quantities: medicationId -> amount to dispense now
    public void dispense(User user, String prescriptionId, Map<String, Integer> quantities)
            throws HospitalException {
        requirePermission(user, Permission.DISPENSE_MEDICATION);

        Prescription rx = getPrescription(prescriptionId);
        if (rx.getStatus() != PrescriptionStatus.PENDING
                && rx.getStatus() != PrescriptionStatus.PARTIALLY_DISPENSED) {
            throw new InvalidStateException("Cannot dispense a prescription that is " + rx.getStatus());
        }
        if (quantities == null || quantities.isEmpty()) {
            throw new InvalidInputException("quantities", "Nothing to dispense.");
        }

        // Step 1: check everything first, change nothing yet
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            int amount = entry.getValue();
            PrescriptionItem item = findItem(rx, entry.getKey());
            Medication med = getMedication(entry.getKey());

            if (amount <= 0) {
                throw new InvalidInputException("quantities", "Amount must be positive.");
            }
            if (amount > item.getRemainingQuantity()) {
                throw new InvalidInputException("quantities",
                        "Only " + item.getRemainingQuantity() + " of " + item.getMedicationName() + " left to dispense.");
            }
            if (amount > med.getStock()) {
                throw new InsufficientStockException(med.getName(), med.getStock(), amount);
            }
        }

        // Step 2: everything is valid, now apply it
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            int amount = entry.getValue();
            Medication med = getMedication(entry.getKey());
            med.reduceStock(amount);
            findItem(rx, entry.getKey()).addDispensed(amount);
            medicationRepo.save(med);
        }

        rx.setStatus(rx.isFullyDispensed()
                ? PrescriptionStatus.DISPENSED
                : PrescriptionStatus.PARTIALLY_DISPENSED);
        prescriptionRepo.save(rx);
    }

    public void rejectPrescription(User user, String prescriptionId, String reason)
            throws HospitalException {
        requirePermission(user, Permission.DISPENSE_MEDICATION);

        if (reason == null || reason.isBlank()) {
            throw new InvalidInputException("reason", "A reason is required.");
        }
        Prescription rx = getPrescription(prescriptionId);
        if (rx.getStatus() != PrescriptionStatus.PENDING) {
            throw new InvalidStateException("Only PENDING prescriptions can be rejected (current: " + rx.getStatus() + ").");
        }
        rx.setStatus(PrescriptionStatus.REJECTED);
        prescriptionRepo.save(rx);
    }

    public void addStock(User user, String medicationId, int quantity) throws HospitalException {
        requirePermission(user, Permission.MANAGE_INVENTORY);

        if (quantity <= 0) {
            throw new InvalidInputException("quantity", "Quantity must be positive.");
        }
        Medication med = getMedication(medicationId);
        med.addStock(quantity);
        medicationRepo.save(med);
    }

    public List<Medication> getLowStockMedications() {
        return medicationRepo.findLowStock();
    }

    // ---- small helpers ----
    private Prescription getPrescription(String id) throws EntityNotFoundException {
        Prescription rx = prescriptionRepo.findById(id);
        if (rx == null) throw new EntityNotFoundException("Prescription", id);
        return rx;
    }

    private Medication getMedication(String id) throws EntityNotFoundException {
        Medication med = medicationRepo.findById(id);
        if (med == null) throw new EntityNotFoundException("Medication", id);
        return med;
    }

    private PrescriptionItem findItem(Prescription rx, String medicationId)
            throws InvalidInputException {
        for (PrescriptionItem item : rx.getItems()) {
            if (item.getMedicationId().equals(medicationId)) return item;
        }
        throw new InvalidInputException("quantities", "Medication " + medicationId + " is not in this prescription.");
    }
}