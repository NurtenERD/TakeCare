package Zorgapp.model;

public abstract class User {
    private final String userName;
    private final int userID;

    public User(int id, String name) {
        this.userID = id;
        this.userName = name;
    }

    public String getUserName() {
        return userName;
    }

    public int getUserID() {
        return userID;
    }

    public abstract UserRole getRole();

    public boolean canOpenMedicationMenu() {
        return getRole().canOpenMedicationMenu();
    }

    public boolean canAdjustMedicationDosage() {
        return getRole().canAdjustMedicationDosage();
    }

    public boolean canViewMedication(Medication medication) {
        return getRole().canViewMedication(medication);
    }

    public boolean canOpenConsultMenu() {
        return getRole().canOpenConsultMenu();
    }

    public boolean canViewConsult(Consult consult) {
        return getRole().canViewConsult(consult);
    }

    public boolean canWriteConsult() {
        return getRole().canWriteConsult();
    }

    public boolean canWriteSensitiveConsult() {
        return getRole().canWriteSensitiveConsult();
    }

    public boolean canViewAllergies() {
        return getRole().canViewAllergies();
    }
}
