package Zorgapp.model;

public class HuisartsUser extends User {
    public HuisartsUser(int id, String name) {
        super(id, name);
    }

    @Override
    public UserRole getRole() {
        return UserRole.HUISARTS;
    }
}
