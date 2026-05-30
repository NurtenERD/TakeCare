package Zorgapp.menu;

import Zorgapp.model.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RoleMenuOptionTest {
    @Test
    void findsRoleOptionByChoice() {
        assertEquals(UserRole.HUISARTS, RoleMenuOption.fromChoice("1").getRole());
        assertEquals(UserRole.TANDARTS, RoleMenuOption.fromChoice("4").getRole());
    }

    @Test
    void returnsNullForUnknownChoice() {
        assertNull(RoleMenuOption.fromChoice("x"));
    }
}
