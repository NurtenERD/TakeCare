package Zorgapp.menu;

public enum MainMenuOption {
    STOP(0),
    PATIENT_MENU(1);

    private final int choice;

    MainMenuOption(int choice) {
        this.choice = choice;
    }

    public int getChoice() {
        return choice;
    }

    public static MainMenuOption fromChoice(int choice) {
        for (MainMenuOption option : values()) {
            if (option.choice == choice) {
                return option;
            }
        }
        return null;
    }
}
