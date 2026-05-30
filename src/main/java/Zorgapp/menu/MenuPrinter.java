package Zorgapp.menu;

import Zorgapp.model.Patient;
import Zorgapp.model.User;

import java.util.List;

public class MenuPrinter {
    public void printRoleMenu() {
        System.out.println("Kies een rol:");
        for (RoleMenuOption option : RoleMenuOption.values()) {
            System.out.println(option.getChoice() + ": " + option.getDisplayName());
        }
        System.out.print("Maak een keuze: ");
    }

    public void printMainMenu() {
        System.out.println("=".repeat(77));
        System.out.println("HOOFDMENU");
        System.out.println(MainMenuOption.STOP.getChoice() + ": STOP");
        System.out.println(MainMenuOption.PATIENT_MENU.getChoice() + ": Patient menu");
        System.out.print("Maak een keuze: ");
    }

    public void printPatientMenu(Patient currentPatient, User user) {
        System.out.println("-".repeat(77));
        System.out.println("PATIENT-MENU");
        System.out.println("Huidige patient: " + currentPatient.fullName());
        System.out.println("Rol: " + user.getRole());
        System.out.println("-".repeat(77));
        System.out.println("ALGEMEEN");
        System.out.println(PatientMenuOption.BACK.getChoice() + ": Terug naar hoofdmenu");
        System.out.println(PatientMenuOption.VIEW.getChoice() + ": Toon patient data");
        System.out.println(PatientMenuOption.BMI.getChoice() + ": Toon patient BMI");
        System.out.println(PatientMenuOption.LIST.getChoice() + ": Toon patientenlijst en kies een patient");

        if (user.canOpenMedicationMenu()) {
            System.out.println();
            System.out.println("MEDICATIE");
            System.out.println(PatientMenuOption.MEDICATIONS.getChoice() + ": Toon medicatie");
        }

        if (user.canAdjustMedicationDosage()) {
            System.out.println(PatientMenuOption.UPDATE_DOSAGE.getChoice() + ": Pas medicatiedosis aan");
        }

        if (user.canOpenConsultMenu()) {
            System.out.println();
            System.out.println("CONSULTEN");
            System.out.println(PatientMenuOption.VIEW_CONSULTS.getChoice() + ": Toon consulten");
        }

        if (user.canWriteConsult()) {
            System.out.println(PatientMenuOption.WRITE_CONSULT.getChoice() + ": Schrijf consult");
        }

        if (user.canViewAllergies()) {
            System.out.println();
            System.out.println("OVERIG");
            System.out.println(PatientMenuOption.VIEW_ALLERGIES.getChoice() + ": Toon allergieen");
        }

        System.out.print("Maak een keuze: ");
    }

    public void printPatientsHeader() {
        System.out.println("Patientenlijst:");
    }

    public void printPatients(List<Patient> patients) {
        printPatientsHeader();
        for (Patient patient : patients) {
            System.out.printf("[%d] %s%n", patient.getId(), patient.fullName());
        }
    }
}
