package Zorgapp.service;

import Zorgapp.model.Consult;
import Zorgapp.model.Medication;
import Zorgapp.model.Patient;
import Zorgapp.model.User;

import java.util.ArrayList;
import java.util.List;

public class PatientDossierService {
    public List<Medication> getVisibleMedications(Patient patient, User user) {
        List<Medication> visibleMedications = new ArrayList<>();
        for (Medication medication : patient.getMedicationManager().getMedications()) {
            if (user.canViewMedication(medication)) {
                visibleMedications.add(medication);
            }
        }
        return visibleMedications;
    }

    public Medication findVisibleMedicationById(Patient patient, User user, int id) {
        for (Medication medication : getVisibleMedications(patient, user)) {
            if (medication.getId() == id) {
                return medication;
            }
        }
        return null;
    }

    public List<Consult> getVisibleConsults(Patient patient, User user) {
        List<Consult> visibleConsults = new ArrayList<>();
        for (Consult consult : patient.getConsultManager().getConsults()) {
            if (user.canViewConsult(consult)) {
                visibleConsults.add(consult);
            }
        }
        return visibleConsults;
    }

    public void updateMedicationDosage(Patient patient, Medication medication, double newDosage) {
        patient.getMedicationManager().updateMedication(
                medication.getId(), medication.getType(), medication.getName(), newDosage);
    }

    public void writeConsult(Patient patient, User user, String note, boolean sensitive) {
        patient.getConsultManager().addConsult(
                user.getUserName(), user.getRole(), note, sensitive);
    }
}
