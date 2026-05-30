package Zorgapp.menu;

public enum PatientMenuOption {
    BACK(0),
    VIEW(1),
    BMI(2),
    LIST(3),
    MEDICATIONS(4),
    UPDATE_DOSAGE(5),
    VIEW_CONSULTS(6),
    WRITE_CONSULT(7),
    VIEW_ALLERGIES(8);

    private final int choice;

    PatientMenuOption(int choice) {
        this.choice = choice;
    }

    public int getChoice() {
        return choice;
    }

    public static PatientMenuOption fromChoice(int choice) {
        for (PatientMenuOption option : values()) {
            if (option.choice == choice) {
                return option;
            }
        }
        return null;
    }
}
