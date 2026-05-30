package Zorgapp.menu;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MainMenuOptionTest {
    @Test
    void findsOptionByChoice() {
        assertEquals(MainMenuOption.STOP, MainMenuOption.fromChoice(0));
        assertEquals(MainMenuOption.PATIENT_MENU, MainMenuOption.fromChoice(1));
    }

    @Test
    void returnsNullForUnknownChoice() {
        assertNull(MainMenuOption.fromChoice(9));
    }
}
