package Zorgapp.service;

import Zorgapp.model.Consult;
import Zorgapp.model.HuisartsUser;
import Zorgapp.model.Medication;
import Zorgapp.model.Patient;
import Zorgapp.model.TandartsUser;
import Zorgapp.model.User;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class PatientDossierServiceTest {
    private final PatientDossierService service = new PatientDossierService();

    @Test
    void returnsOnlyMedicationVisibleForUser() {
        Patient patient = createPatient();
        Medication medication = new Medication(1, "Antibioticum", "Amoxicilline", 250);
        patient.getMedicationManager().addMedication(medication);
        User tandarts = new TandartsUser(4, "Eva Kok");

        List<Medication> visibleMedications = service.getVisibleMedications(patient, tandarts);

        assertEquals(0, visibleMedications.size());
    }

    @Test
    void findsVisibleMedicationById() {
        Patient patient = createPatient();
        Medication medication = new Medication(1, "Antibioticum", "Amoxicilline", 250);
        patient.getMedicationManager().addMedication(medication);
        User huisarts = new HuisartsUser(1, "Eric Veldman");

        Medication foundMedication = service.findVisibleMedicationById(patient, huisarts, 1);

        assertSame(medication, foundMedication);
    }

    @Test
    void writesConsultForUser() {
        Patient patient = createPatient();
        User huisarts = new HuisartsUser(1, "Eric Veldman");

        service.writeConsult(patient, huisarts, "Controle uitgevoerd.", false);

        List<Consult> consults = patient.getConsultManager().getConsults();
        assertEquals(1, consults.size());
        assertEquals("Controle uitgevoerd.", consults.get(0).getNote());
    }

    @Test
    void updatesMedicationDosage() {
        Patient patient = createPatient();
        Medication medication = new Medication(1, "Antibioticum", "Amoxicilline", 250);
        patient.getMedicationManager().addMedication(medication);

        service.updateMedicationDosage(patient, medication, 500);

        assertEquals(500, medication.getDosage());
    }

    private Patient createPatient() {
        return new Patient(1, "Jansen", "Piet", LocalDate.of(1980, 1, 1), 1.80, 80);
    }
}
