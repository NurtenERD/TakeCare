package Zorgapp.model;

public class UserFactory {
    public User createUser(UserRole role) {
        return switch (role) {
            case HUISARTS -> new HuisartsUser(1, "Eric Veldman");
            case APOTHEKER -> new ApothekerUser(2, "Jan Broekhuizen");
            case FYSIO -> new FysioUser(3, "Sanne Koelewijn");
            case TANDARTS -> new TandartsUser(4, "Eva Kok");
        };
    }
}
