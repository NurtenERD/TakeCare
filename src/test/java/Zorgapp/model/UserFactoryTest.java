package Zorgapp.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserFactoryTest {
    private final UserFactory userFactory = new UserFactory();

    @Test
    void createsHuisartsUser() {
        User user = userFactory.createUser(UserRole.HUISARTS);

        assertEquals(1, user.getUserID());
        assertEquals("Eric Veldman", user.getUserName());
        assertEquals(UserRole.HUISARTS, user.getRole());
    }

    @Test
    void createsTandartsUser() {
        User user = userFactory.createUser(UserRole.TANDARTS);

        assertEquals(4, user.getUserID());
        assertEquals("Eva Kok", user.getUserName());
        assertEquals(UserRole.TANDARTS, user.getRole());
    }
}
