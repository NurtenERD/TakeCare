package Zorgapp.model;

public class TandartsUser extends User {
    public TandartsUser(int id, String name) {
        super(id, name);
    }

    @Override
    public UserRole getRole() {
        return UserRole.TANDARTS;
    }
}
