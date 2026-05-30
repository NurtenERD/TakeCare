package Zorgapp.menu;

import Zorgapp.model.UserRole;

public enum RoleMenuOption {
    HUISARTS("1", UserRole.HUISARTS),
    APOTHEKER("2", UserRole.APOTHEKER),
    FYSIO("3", UserRole.FYSIO),
    TANDARTS("4", UserRole.TANDARTS);

    private final String choice;
    private final UserRole role;

    RoleMenuOption(String choice, UserRole role) {
        this.choice = choice;
        this.role = role;
    }

    public UserRole getRole() {
        return role;
    }

    public String getChoice() {
        return choice;
    }

    public String getDisplayName() {
        return role.getDisplayName();
    }

    public static RoleMenuOption fromChoice(String choice) {
        for (RoleMenuOption option : values()) {
            if (option.choice.equals(choice)) {
                return option;
            }
        }
        return null;
    }
}
