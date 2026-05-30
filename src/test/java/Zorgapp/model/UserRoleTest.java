package Zorgapp.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRoleTest {
    @Test
    void huisartsCanViewAllergies() {
        assertTrue(UserRole.HUISARTS.canViewAllergies());
    }

    @Test
    void tandartsCannotViewMedication() {
        Medication medication = new Medication(1, "Pijnstiller", "Paracetamol", 500);

        assertFalse(UserRole.TANDARTS.canViewMedication(medication));
    }

    @Test
    void fysioCanOnlyViewNonSensitiveConsults() {
        Consult regularConsult = new Consult(1, "Fysio Sam", UserRole.FYSIO, "Oefeningen meegegeven.", false);
        Consult sensitiveConsult = new Consult(2, "Dr. Veldman", UserRole.HUISARTS, "Prive situatie besproken.", true);

        assertTrue(UserRole.FYSIO.canViewConsult(regularConsult));
        assertFalse(UserRole.FYSIO.canViewConsult(sensitiveConsult));
    }
}
