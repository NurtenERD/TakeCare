package Zorgapp.menu;

import Zorgapp.model.Consult;
import Zorgapp.model.Medication;
import Zorgapp.model.Patient;
import Zorgapp.model.PatientManager;
import Zorgapp.model.User;
import Zorgapp.service.PatientDossierService;

import java.util.List;
import java.util.Scanner;

public class Administration {
    static final int NO_INPUT = ConsoleInput.NO_INPUT;

    private final PatientManager patientManager;
    private final User currentUser;
    private final MenuPrinter menuPrinter;
    private final ConsoleInput input;
    private final PatientDossierService dossierService;

    public Administration(User user) {
        currentUser = user;
        patientManager = new PatientManager();
        menuPrinter = new MenuPrinter();
        input = new ConsoleInput();
        dossierService = new PatientDossierService();
    }

    public void menu(Scanner scanner) {
        boolean nextCycle = true;

        while (nextCycle) {
            menuPrinter.printMainMenu();
            int choice = input.readChoice(scanner);
            if (choice == NO_INPUT) {
                break;
            }
            MainMenuOption option = MainMenuOption.fromChoice(choice);
            nextCycle = handleMainChoice(option, scanner);
        }
    }

    private boolean handleMainChoice(MainMenuOption option, Scanner scanner) {
        if (option == null) {
            System.out.println("Keuze is ongeldig. Kies 0 of 1.");
            return true;
        }

        return switch (option) {
            case STOP -> false;
            case PATIENT_MENU -> {
                patientMenu(scanner);
                yield true;
            }
        };
    }

    private boolean isChoiceAvailableForRole(PatientMenuOption option) {
        return switch (option) {
            case BACK, VIEW, BMI, LIST -> true;
            case MEDICATIONS -> currentUser.canOpenMedicationMenu();
            case UPDATE_DOSAGE -> currentUser.canAdjustMedicationDosage();
            case VIEW_CONSULTS -> currentUser.canOpenConsultMenu();
            case WRITE_CONSULT -> currentUser.canWriteConsult();
            case VIEW_ALLERGIES -> currentUser.canViewAllergies();
        };
    }

    private void patientMenu(Scanner scanner) {
        boolean inPatientMenu = true;

        while (inPatientMenu) {
            menuPrinter.printPatientMenu(currentPatient(), currentUser);
            int choice = input.readChoice(scanner);

            if (choice == NO_INPUT) {
                break;
            }

            PatientMenuOption option = PatientMenuOption.fromChoice(choice);
            if (choice < 0 || option == null || !isChoiceAvailableForRole(option)) {
                System.out.println("Deze optie is niet beschikbaar.");
                continue;
            }

            switch (option) {
                case BACK -> inPatientMenu = false;
                case VIEW -> showCurrentPatientData();
                case BMI -> showCurrentPatientBmi();
                case LIST -> printPatients(scanner);
                case MEDICATIONS -> showVisibleMedications();
                case UPDATE_DOSAGE -> updateMedicationDosage(scanner);
                case VIEW_CONSULTS -> showVisibleConsults();
                case WRITE_CONSULT -> writeConsult(scanner);
                case VIEW_ALLERGIES -> showAllergies();
            }
        }
    }

    private Patient currentPatient() {
        return patientManager.getCurrentPatient();
    }

    private void showCurrentPatientData() {
        currentPatient().viewData();
    }

    private void showCurrentPatientBmi() {
        System.out.printf("BMI van %s: %.1f%n",
                currentPatient().fullName(),
                currentPatient().calculateBmi());
    }

    private void printPatients(Scanner scanner) {
        menuPrinter.printPatients(patientManager.getPatients());
        selectPatient(scanner);
    }

    private void selectPatient(Scanner scanner) {
        System.out.print("Voer een patient-id in: ");
        int selectedId = input.readChoice(scanner);

        if (selectedId == NO_INPUT || selectedId < 0) {
            return;
        }

        if (patientManager.selectPatientById(selectedId)) {
            System.out.println("Gekozen patient: " + currentPatient().fullName());
        } else {
            System.out.println("Patient niet gevonden.");
        }
    }

    private void showVisibleMedications() {
        List<Medication> visibleMedications = dossierService.getVisibleMedications(
                currentPatient(), currentUser);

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
        int medicationId = input.readChoice(scanner);
        Medication medication = dossierService.findVisibleMedicationById(
                currentPatient(), currentUser, medicationId);
        if (medication == null) {
            System.out.println("Medicatie niet gevonden of niet toegankelijk.");
            return;
        }

        System.out.print("Voer de nieuwe dosering in mg in: ");
        double newDosage = input.readDouble(scanner);
        if (Double.isNaN(newDosage)) {
            return;
        }

        dossierService.updateMedicationDosage(currentPatient(), medication, newDosage);
        System.out.println("Dosering aangepast.");
    }

    private void showVisibleConsults() {
        List<Consult> visibleConsults = dossierService.getVisibleConsults(
                currentPatient(), currentUser);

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
                && input.askYesNo(scanner, "Is dit consult gevoelig? (j/n): ");
        dossierService.writeConsult(currentPatient(), currentUser, note, sensitive);
        System.out.println("Consult opgeslagen.");
    }

    private void showAllergies() {
        if (!currentUser.canViewAllergies()) {
            System.out.println("Je rol mag geen allergieen inzien.");
            return;
        }

        List<String> allergies = currentPatient().getAllergies();
        if (allergies.isEmpty()) {
            System.out.println("Geen allergieen bekend.");
            return;
        }

        System.out.println("Allergieen:");
        for (String allergy : allergies) {
            System.out.println("- " + allergy);
        }
    }

}
