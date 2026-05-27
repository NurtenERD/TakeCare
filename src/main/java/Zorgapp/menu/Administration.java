package Zorgapp.menu;

import Zorgapp.model.Consult;
import Zorgapp.model.Medication;
import Zorgapp.model.Patient;
import Zorgapp.model.PatientManager;
import Zorgapp.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Administration {
    static final int STOP = 0;
    static final int PATIENT_MENU = 1;
    static final int BACK = 0;
    static final int VIEW = 1;
    static final int BMI = 2;
    static final int LIST = 3;
    static final int MEDICATIONS = 4;
    static final int UPDATE_DOSAGE = 5;
    static final int VIEW_CONSULTS = 6;
    static final int WRITE_CONSULT = 7;
    static final int VIEW_ALLERGIES = 8;
    static final int NO_INPUT = -2;

    private final PatientManager patientManager;
    private final User currentUser;
    private final MenuPrinter menuPrinter;

    public Administration(User user) {
        currentUser = user;
        patientManager = new PatientManager();
        menuPrinter = new MenuPrinter();
    }

    public void menu(Scanner scanner) {
        boolean nextCycle = true;

        while (nextCycle) {
            menuPrinter.printMainMenu();
            int choice = readChoice(scanner);
            if (choice == NO_INPUT) {
                break;
            }
            nextCycle = handleMainChoice(choice, scanner);
        }
    }

    private boolean handleMainChoice(int choice, Scanner scanner) {
        switch (choice) {
            case STOP:
                return false;
            case PATIENT_MENU:
                patientMenu(scanner);
                return true;
            default:
                System.out.println("Keuze is ongeldig. Kies 0 of 1.");
                return true;
        }
    }

    private boolean isChoiceAvailableForRole(int choice) {
        return switch (choice) {
            case BACK, VIEW, BMI, LIST -> true;
            case MEDICATIONS -> currentUser.canOpenMedicationMenu();
            case UPDATE_DOSAGE -> currentUser.canAdjustMedicationDosage();
            case VIEW_CONSULTS -> currentUser.canOpenConsultMenu();
            case WRITE_CONSULT -> currentUser.canWriteConsult();
            case VIEW_ALLERGIES -> currentUser.canViewAllergies();
            default -> false;
        };
    }

    private void patientMenu(Scanner scanner) {
        boolean inPatientMenu = true;

        while (inPatientMenu) {
            menuPrinter.printPatientMenu(patientManager.getCurrentPatient(), currentUser);
            int choice = readChoice(scanner);

            if (choice == NO_INPUT) {
                break;
            }

            if (choice < 0 || !isChoiceAvailableForRole(choice)) {
                System.out.println("Deze optie is niet beschikbaar.");
                continue;
            }

            switch (choice) {
                case BACK -> inPatientMenu = false;
                case VIEW -> showCurrentPatientData();
                case BMI -> showCurrentPatientBmi();
                case LIST -> printPatients(scanner);
                case MEDICATIONS -> showVisibleMedications();
                case UPDATE_DOSAGE -> updateMedicationDosage(scanner);
                case VIEW_CONSULTS -> showVisibleConsults();
                case WRITE_CONSULT -> writeConsult(scanner);
                case VIEW_ALLERGIES -> showAllergies();
                default -> System.out.println("Keuze is ongeldig. Kies 0 t/m 8.");
            }
        }
    }

    private void showCurrentPatientData() {
        patientManager.getCurrentPatient().viewData();
    }

    private void showCurrentPatientBmi() {
        System.out.printf("BMI van %s: %.1f%n",
                patientManager.getCurrentPatient().fullName(),
                patientManager.getCurrentPatient().calculateBmi());
    }

    private void printPatients(Scanner scanner) {
        menuPrinter.printPatientsHeader();
        for (Patient patient : patientManager.getPatients()) {
            System.out.printf("[%d] %s%n", patient.getId(), patient.fullName());
        }
        selectPatient(scanner);
    }

    private void selectPatient(Scanner scanner) {
        System.out.print("Voer een patient-id in: ");
        int selectedId = readChoice(scanner);

        if (selectedId == NO_INPUT || selectedId < 0) {
            return;
        }

        if (patientManager.selectPatientById(selectedId)) {
            System.out.println("Gekozen patient: " + patientManager.getCurrentPatient().fullName());
        } else {
            System.out.println("Patient niet gevonden.");
        }
    }

    private void showVisibleMedications() {
        List<Medication> visibleMedications = getVisibleMedications();

        if (visibleMedications.isEmpty()) {
            System.out.println("Geen zichtbare medicatie voor deze rol.");
            return;
        }

        System.out.println("Zichtbare medicatie:");
        for (Medication medication : visibleMedications) {
            System.out.printf("[%d] %s%n", medication.getId(), medication.getDescription());
        }
    }

    private void updateMedicationDosage(Scanner scanner) {
        if (!currentUser.canAdjustMedicationDosage()) {
            System.out.println("Je rol mag de medicatiedosis niet aanpassen.");
            return;
        }

        showVisibleMedications();
        System.out.print("Voer de medicatie-id in: ");
        int medicationId = readChoice(scanner);
        Medication medication = findVisibleMedicationById(medicationId);
        if (medication == null) {
            System.out.println("Medicatie niet gevonden of niet toegankelijk.");
            return;
        }

        System.out.print("Voer de nieuwe dosering in mg in: ");
        double newDosage = readDouble(scanner);
        if (Double.isNaN(newDosage)) {
            return;
        }

        patientManager.getCurrentPatient().getMedicationManager().updateMedication(
                medicationId, medication.getType(), medication.getName(), newDosage);
        System.out.println("Dosering aangepast.");
    }

    private List<Medication> getVisibleMedications() {
        List<Medication> visibleMedications = new ArrayList<>();
        for (Medication medication : patientManager.getCurrentPatient().getMedicationManager().getMedications()) {
            if (currentUser.canViewMedication(medication)) {
                visibleMedications.add(medication);
            }
        }
        return visibleMedications;
    }

    private Medication findVisibleMedicationById(int id) {
        for (Medication medication : getVisibleMedications()) {
            if (medication.getId() == id) {
                return medication;
            }
        }
        return null;
    }

    private void showVisibleConsults() {
        List<Consult> visibleConsults = getVisibleConsults();

        if (visibleConsults.isEmpty()) {
            System.out.println("Geen zichtbare consulten voor deze rol.");
            return;
        }

        System.out.println("Zichtbare consulten:");
        for (Consult consult : visibleConsults) {
            String sensitivity = consult.isSensitive() ? "gevoelig" : "niet-gevoelig";
            System.out.printf("[%d] %s (%s, %s): %s%n",
                    consult.getId(), consult.getAuthorName(), consult.getAuthorRole(), sensitivity, consult.getNote());
        }
    }

    private void writeConsult(Scanner scanner) {
        if (!currentUser.canWriteConsult()) {
            System.out.println("Je rol mag geen consulten schrijven.");
            return;
        }

        System.out.print("Schrijf het consult: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String note = scanner.nextLine().trim();
        if (note.isBlank()) {
            System.out.println("Consulttekst is verplicht.");
            return;
        }

        boolean sensitive = currentUser.canWriteSensitiveConsult()
                && askYesNo(scanner, "Is dit consult gevoelig? (j/n): ");
        patientManager.getCurrentPatient().getConsultManager().addConsult(
                currentUser.getUserName(), currentUser.getRole(), note, sensitive);
        System.out.println("Consult opgeslagen.");
    }

    private List<Consult> getVisibleConsults() {
        List<Consult> visibleConsults = new ArrayList<>();
        for (Consult consult : patientManager.getCurrentPatient().getConsultManager().getConsults()) {
            if (currentUser.canViewConsult(consult)) {
                visibleConsults.add(consult);
            }
        }
        return visibleConsults;
    }

    private void showAllergies() {
        if (!currentUser.canViewAllergies()) {
            System.out.println("Je rol mag geen allergieen inzien.");
            return;
        }

        List<String> allergies = patientManager.getCurrentPatient().getAllergies();
        if (allergies.isEmpty()) {
            System.out.println("Geen allergieen bekend.");
            return;
        }

        System.out.println("Allergieen:");
        for (String allergy : allergies) {
            System.out.println("- " + allergy);
        }
    }

    private int readChoice(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            System.out.println("Geen invoer ontvangen. Programma stopt.");
            return NO_INPUT;
        }

        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Ongeldige invoer. Gebruik alleen cijfers.");
            return -1;
        }
    }

    private double readDouble(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            System.out.println("Geen invoer ontvangen. Terug naar het menu.");
            return Double.NaN;
        }

        try {
            return Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            System.out.println("Ongeldige invoer. Gebruik een geldig getal.");
            return Double.NaN;
        }
    }

    private boolean askYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return false;
            }
            String answer = scanner.nextLine().trim().toLowerCase();
            if ("j".equals(answer) || "ja".equals(answer)) {
                return true;
            }
            if ("n".equals(answer) || "nee".equals(answer)) {
                return false;
            }
            System.out.println("Antwoord met j of n.");
        }
    }
}
