package Zorgapp.model;

public class ApothekerUser extends User {
    public ApothekerUser(int id, String name) {
        super(id, name);
    }

    @Override
    public UserRole getRole() {
        return UserRole.APOTHEKER;
    }
}
