package Zorgapp.menu;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PatientMenuOptionTest {
    @Test
    void findsOptionByChoice() {
        assertEquals(PatientMenuOption.BACK, PatientMenuOption.fromChoice(0));
        assertEquals(PatientMenuOption.VIEW_ALLERGIES, PatientMenuOption.fromChoice(8));
    }

    @Test
    void returnsNullForUnknownChoice() {
        assertNull(PatientMenuOption.fromChoice(99));
    }
}
