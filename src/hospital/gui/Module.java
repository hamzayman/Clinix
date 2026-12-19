package hospital.gui;

import hospital.model.User;
import hospital.security.Permission;

/** Sidebar modules and the permissions that unlock them. A module shows if the user has ANY listed permission. */
public enum Module {
    OVERVIEW("Overview"),
    PATIENTS("Patients", Permission.REGISTER_PATIENT, Permission.EDIT_PATIENT, Permission.VIEW_MEDICAL_HISTORY),
    DOCTORS("Doctors & Departments", Permission.MANAGE_DOCTORS, Permission.MANAGE_DEPARTMENTS),
    APPOINTMENTS("Appointments", Permission.BOOK_APPOINTMENT, Permission.VIEW_SCHEDULE),
    QUEUE("Patient Queue", Permission.MANAGE_QUEUE),
    CONSULTATIONS("Consultations", Permission.RECORD_CONSULTATION),
    PHARMACY("Pharmacy", Permission.DISPENSE_MEDICATION, Permission.MANAGE_INVENTORY),
    BILLING("Billing", Permission.GENERATE_INVOICE, Permission.RECORD_PAYMENT),
    REPORTS("Reports", Permission.VIEW_REPORTS, Permission.VIEW_BILLING_REPORTS),
    USERS("Users", Permission.MANAGE_USERS);

    private final String label;
    private final Permission[] required;

    Module(String label, Permission... required) {
        this.label = label;
        this.required = required;
    }

    public String getLabel() { return label; }

    public boolean isVisibleTo(User user) {
        if (required.length == 0) return true;
        for (Permission p : required) if (user.hasPermission(p)) return true;
        return false;
    }
}
