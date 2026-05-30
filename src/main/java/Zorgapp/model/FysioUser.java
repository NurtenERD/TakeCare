package Zorgapp.model;

public class FysioUser extends User {
    public FysioUser(int id, String name) {
        super(id, name);
    }

    @Override
    public UserRole getRole() {
        return UserRole.FYSIO;
    }
}
