package Zorgapp.app;

import Zorgapp.model.ApothekerUser;
import Zorgapp.model.Consult;
import Zorgapp.model.FysioUser;
import Zorgapp.model.HuisartsUser;
import Zorgapp.model.Medication;
import Zorgapp.model.Patient;
import Zorgapp.model.PatientManager;
import Zorgapp.model.TandartsUser;
import Zorgapp.model.User;
import Zorgapp.model.UserRole;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ScrollPane.ScrollBarPolicy;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ZorgappFX extends Application {
    private final PatientManager patientManager = new PatientManager();

    private User currentUser;
    private Patient selectedPatient;
    private ComboBox<UserRole> roleChoice;
    private Label currentUserLabel;
    private Label roleBadgeLabel;
    private TextField patientSearchField;
    private Label patientSearchHintLabel;
    private ListView<Patient> patientList;
    private TitledPane patientSearchPane;
    private ObservableList<Patient> patients;
    private FilteredList<Patient> filteredPatients;
    private GridPane patientDetails;
    private TextArea resultArea;
    private Label patientNameLabel;
    private Label patientAvatarLabel;
    private Label patientMetaLabel;
    private Label headerAgeLabel;
    private Label headerBmiLabel;
    private Label bmiStatValue;
    private Label ageStatValue;
    private Label medicationStatValue;
    private Label consultStatValue;
    private Label allergyStatValue;
    private Label statusPatientLabel;
    private Label statusProfileLabel;
    private Label statusAccessLabel;
    private Label statusLastActionLabel;
    private Label outputTitleLabel;
    private Button dashboardNavButton;
    private Button patientsNavButton;
    private Button bmiNavButton;
    private Button medicationNavButton;
    private Button consultNavButton;
    private Button allergiesNavButton;
    private VBox medicationActionCard;
    private VBox updateDosageActionCard;
    private VBox consultActionCard;
    private VBox writeConsultActionCard;
    private VBox allergiesActionCard;
    private Label medicationStatusLabel;
    private Label updateDosageStatusLabel;
    private Label consultStatusLabel;
    private Label writeConsultStatusLabel;
    private Label allergiesStatusLabel;
    private Button medicationButton;
    private Button updateDosageButton;
    private Button consultButton;
    private Button writeConsultButton;
    private Button allergiesButton;

    @Override
    public void start(Stage stage) {
        currentUser = createUser(UserRole.HUISARTS);

        BorderPane root = new BorderPane();
        root.setTop(createTopBar());
        root.setLeft(createSidebar());
        root.setCenter(createPatientPanel());
        root.setRight(createActionPanel());
        root.setPadding(new Insets(12));
        root.getStyleClass().addAll("app-root", "dashboard-shell");

        refreshAll();

        Scene scene = new Scene(root, 1120, 740);
        scene.getStylesheets().add(ZorgappFX.class.getResource("zorgapp.css").toExternalForm());
        stage.setTitle("ZorgApp JavaFX");
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.show();
    }

    private HBox createTopBar() {
        roleChoice = new ComboBox<>(FXCollections.observableArrayList(UserRole.values()));
        roleChoice.setConverter(new StringConverter<>() {
            @Override
            public String toString(UserRole role) {
                return role == null ? "" : role.getDisplayName();
            }

            @Override
            public UserRole fromString(String value) {
                return null;
            }
        });
        roleChoice.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(UserRole role, boolean empty) {
                super.updateItem(role, empty);
                setText(empty || role == null ? "" : getProfileDisplayName(role));
            }
        });
        roleChoice.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(UserRole role, boolean empty) {
                super.updateItem(role, empty);
                setText(empty || role == null ? "" : role.getDisplayName());
            }
        });
        roleChoice.setValue(currentUser.getRole());
        roleChoice.valueProperty().addListener((observable, oldRole, newRole) -> {
            if (newRole != null) {
                currentUser = createUser(newRole);
                refreshAll();
            }
        });

        Label loginCaption = new Label("Ingelogd als");
        loginCaption.getStyleClass().add("login-caption");
        currentUserLabel = new Label();
        currentUserLabel.getStyleClass().add("login-user-name");
        roleBadgeLabel = new Label();
        roleBadgeLabel.getStyleClass().add("role-badge");

        Label appTitle = new Label("Take Care");
        appTitle.getStyleClass().add("app-title");

        Label appSubtitle = new Label("Patientendossier");
        appSubtitle.getStyleClass().add("app-subtitle");

        VBox brandBlock = new VBox(2, appTitle, appSubtitle);

        Label profileLabel = new Label("Actief profiel");
        profileLabel.getStyleClass().add("profile-label");

        VBox profileBlock = new VBox(4, profileLabel, roleChoice);
        profileBlock.getStyleClass().add("profile-block");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox loginBlock = new VBox(4, loginCaption, currentUserLabel, roleBadgeLabel);
        loginBlock.setAlignment(Pos.CENTER_LEFT);
        loginBlock.getStyleClass().add("login-block");

        HBox topBar = new HBox(16, brandBlock, spacer, profileBlock, loginBlock);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 12, 0));
        topBar.getStyleClass().add("top-bar");
        return topBar;
    }

    private VBox createSidebar() {
        dashboardNavButton = createSidebarButton("Dashboard", true);
        dashboardNavButton.setOnAction(event -> {
            setActiveSidebarButton(dashboardNavButton);
            refreshAll();
        });

        patientsNavButton = createSidebarButton("Patienten", false);
        patientsNavButton.setOnAction(event -> {
            setActiveSidebarButton(patientsNavButton);
            patientSearchPane.setExpanded(!patientSearchPane.isExpanded());
            if (patientSearchPane.isExpanded()) {
                patientSearchField.requestFocus();
            }
        });

        bmiNavButton = createSidebarButton("BMI", false);
        bmiNavButton.setOnAction(event -> {
            if (!hasSelectedPatient()) {
                showSelectPatientMessage();
                return;
            }
            setActiveSidebarButton(bmiNavButton);
            setLastAction("BMI bekeken");
            resultArea.setText(String.format("BMI van %s: %.1f",
                    selectedPatient.fullName(),
                    selectedPatient.calculateBmi()));
        });

        medicationNavButton = createSidebarButton("Medicatie", false);
        medicationNavButton.setOnAction(event -> {
            setActiveSidebarButton(medicationNavButton);
            showMedications();
        });

        consultNavButton = createSidebarButton("Consulten", false);
        consultNavButton.setOnAction(event -> {
            setActiveSidebarButton(consultNavButton);
            showConsults();
        });

        allergiesNavButton = createSidebarButton("Allergieen", false);
        allergiesNavButton.setOnAction(event -> {
            setActiveSidebarButton(allergiesNavButton);
            showAllergies();
        });

        VBox patientSearch = createPatientSearch();
        patientSearchPane = new TitledPane("Patient zoeken", patientSearch);
        patientSearchPane.setExpanded(false);
        patientSearchPane.getStyleClass().add("patient-search-pane");
        patientSearchPane.expandedProperty().addListener((observable, wasExpanded, isExpanded) -> {
            if (isExpanded) {
                patientSearchField.requestFocus();
            }
        });

        Label title = new Label("Menu");
        title.getStyleClass().add("sidebar-title");
        Label subtitle = new Label("ZorgApp dashboard");
        subtitle.getStyleClass().add("sidebar-subtitle");

        VBox box = new VBox(8,
                title,
                subtitle,
                dashboardNavButton,
                patientsNavButton,
                bmiNavButton,
                medicationNavButton,
                consultNavButton,
                allergiesNavButton,
                patientSearchPane);
        box.setPrefWidth(230);
        box.getStyleClass().add("sidebar");
        VBox.setVgrow(patientSearchPane, Priority.ALWAYS);
        return box;
    }

    private Button createSidebarButton(String text, boolean active) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.getStyleClass().add("sidebar-button");
        if (active) {
            button.getStyleClass().add("sidebar-button-active");
        }
        return button;
    }

    private void setActiveSidebarButton(Button activeButton) {
        List<Button> buttons = List.of(dashboardNavButton, patientsNavButton, bmiNavButton,
                medicationNavButton, consultNavButton, allergiesNavButton);
        for (Button button : buttons) {
            button.getStyleClass().remove("sidebar-button-active");
        }
        activeButton.getStyleClass().add("sidebar-button-active");
    }

    private VBox createPatientSearch() {
        patients = FXCollections.observableArrayList(patientManager.getPatients());
        filteredPatients = new FilteredList<>(patients, patient -> true);

        patientSearchField = new TextField();
        patientSearchField.setPromptText("Zoek patient...");
        patientSearchField.getStyleClass().add("search-field");
        patientSearchField.textProperty().addListener((observable, oldValue, newValue) -> filterPatients(newValue));

        patientSearchHintLabel = new Label("Typ een naam of patient-ID om resultaten te tonen.");
        patientSearchHintLabel.setWrapText(true);
        patientSearchHintLabel.getStyleClass().add("patient-search-hint");

        patientList = new ListView<>(filteredPatients);
        patientList.setPrefWidth(250);
        patientList.setVisible(false);
        patientList.setManaged(false);
        patientList.getSelectionModel().selectedItemProperty().addListener((observable, oldPatient, newPatient) -> {
            if (newPatient != null) {
                patientManager.selectPatientById(newPatient.getId());
                selectedPatient = newPatient;
                refreshAll();
            }
        });

        VBox patientSearchContent = new VBox(8, patientSearchField, patientSearchHintLabel, patientList);
        patientSearchContent.getStyleClass().add("patient-search-content");
        VBox.setVgrow(patientList, Priority.ALWAYS);
        return patientSearchContent;
    }

    private void filterPatients(String searchText) {
        String query = searchText == null ? "" : searchText.trim().toLowerCase();
        boolean hasSearch = !query.isBlank();
        patientList.setVisible(hasSearch);
        patientList.setManaged(hasSearch);
        patientSearchHintLabel.setVisible(true);
        patientSearchHintLabel.setManaged(true);

        filteredPatients.setPredicate(patient -> {
            if (!hasSearch) {
                return true;
            }

            return String.valueOf(patient.getId()).contains(query)
                    || patient.getFirstName().toLowerCase().contains(query)
                    || patient.getSurname().toLowerCase().contains(query)
                    || patient.fullName().toLowerCase().contains(query);
        });

        Patient currentPatient = selectedPatient;
        if (!hasSearch) {
            patientSearchHintLabel.setText("Typ een naam of patient-ID om resultaten te tonen.");
            if (currentPatient != null) {
                patientList.getSelectionModel().select(currentPatient);
            } else {
                patientList.getSelectionModel().clearSelection();
            }
        } else if (filteredPatients.contains(currentPatient)) {
            patientSearchHintLabel.setText(filteredPatients.size() + " resultaat/resultaten gevonden.");
            patientList.getSelectionModel().select(currentPatient);
        } else if (!filteredPatients.isEmpty()) {
            patientSearchHintLabel.setText(filteredPatients.size() + " resultaat/resultaten gevonden.");
            patientList.getSelectionModel().selectFirst();
        } else {
            patientSearchHintLabel.setText("Geen patienten gevonden.");
            resultArea.setText("Geen patienten gevonden voor: " + searchText);
        }
    }

    private ScrollPane createPatientPanel() {
        patientAvatarLabel = new Label();
        patientAvatarLabel.getStyleClass().add("patient-avatar");
        patientNameLabel = new Label();
        patientNameLabel.getStyleClass().add("patient-name");
        patientMetaLabel = new Label();
        patientMetaLabel.getStyleClass().add("patient-meta");
        headerAgeLabel = new Label();
        headerAgeLabel.getStyleClass().add("patient-meta");
        headerBmiLabel = new Label();
        headerBmiLabel.getStyleClass().add("patient-meta");

        VBox patientTitleBlock = new VBox(4, patientNameLabel, patientMetaLabel);
        patientTitleBlock.setMinWidth(0);
        HBox patientIdentityBlock = new HBox(12, patientAvatarLabel, patientTitleBlock);
        patientIdentityBlock.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(patientTitleBlock, Priority.ALWAYS);
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        VBox headerFacts = new VBox(4, headerAgeLabel, headerBmiLabel);
        headerFacts.setAlignment(Pos.CENTER_RIGHT);
        HBox patientHeader = new HBox(16, patientIdentityBlock, headerSpacer, headerFacts);
        patientHeader.getStyleClass().add("patient-header-card");

        bmiStatValue = new Label();
        ageStatValue = new Label();
        medicationStatValue = new Label();
        consultStatValue = new Label();
        allergyStatValue = new Label();
        FlowPane statCards = new FlowPane(10, 10,
                createStatCard("BMI", bmiStatValue, "Gezondheidsindicator"),
                createStatCard("Leeftijd", ageStatValue, "Jaren"),
                createStatCard("Medicaties", medicationStatValue, "Beschikbaar"),
                createStatCard("Consulten", consultStatValue, "Dossierregels"),
                createStatCard("Allergieen", allergyStatValue, "Bekend"));

        patientDetails = new GridPane();
        patientDetails.setHgap(14);
        patientDetails.setVgap(8);
        patientDetails.setPadding(new Insets(14));
        patientDetails.getStyleClass().add("patient-details-grid");

        Label detailsTitle = new Label("Dossieroverzicht");
        detailsTitle.getStyleClass().add("section-title");
        Label detailsSubtitle = new Label("Belangrijkste patientgegevens uit het huidige dossier.");
        detailsSubtitle.getStyleClass().add("patient-meta");
        VBox patientDetailsCard = new VBox(10, detailsTitle, detailsSubtitle, patientDetails);
        patientDetailsCard.getStyleClass().addAll("details-panel", "card");

        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setPrefRowCount(3);
        resultArea.setMaxHeight(96);
        resultArea.getStyleClass().add("result-area");

        Label detailTitle = new Label("Status");
        detailTitle.getStyleClass().add("section-title");
        outputTitleLabel = new Label("Uitvoer");
        outputTitleLabel.getStyleClass().add("status-output-title");

        statusPatientLabel = createStatusLine();
        statusProfileLabel = createStatusLine();
        statusAccessLabel = createStatusLine();
        statusLastActionLabel = createStatusLine();

        VBox statusSummary = new VBox(4, statusPatientLabel, statusProfileLabel, statusAccessLabel, statusLastActionLabel);
        statusSummary.getStyleClass().add("status-summary");

        VBox statusCard = new VBox(8, detailTitle, statusSummary, outputTitleLabel, resultArea);
        statusCard.getStyleClass().add("details-status-card");

        VBox panel = new VBox(14, patientHeader, statCards, patientDetailsCard, statusCard);
        panel.getStyleClass().addAll("content-panel", "content-area");

        ScrollPane scrollPane = new ScrollPane(panel);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("content-scroll");
        return scrollPane;
    }

    private VBox createStatCard(String title, Label valueLabel, String subtitle) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-title");
        valueLabel.getStyleClass().add("stat-value");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setWrapText(true);
        subtitleLabel.getStyleClass().add("patient-meta");
        VBox card = new VBox(4, titleLabel, valueLabel, subtitleLabel);
        card.getStyleClass().add("stat-card");
        return card;
    }

    private Label createStatusLine() {
        Label label = new Label();
        label.setWrapText(true);
        label.getStyleClass().add("status-text");
        return label;
    }

    private ScrollPane createActionPanel() {
        medicationButton = createActionButton("Medicatie bekijken", "Toon medicatie die zichtbaar is voor de gekozen rol.");
        medicationButton.setOnAction(event -> showMedications());

        updateDosageButton = createActionButton("Dosering aanpassen", "Alleen beschikbaar voor de huisarts.");
        updateDosageButton.setOnAction(event -> updateMedicationDosage());

        consultButton = createActionButton("Consulten bekijken", "Toon consulten die zichtbaar zijn voor de gekozen rol.");
        consultButton.setOnAction(event -> showConsults());

        writeConsultButton = createActionButton("Consult schrijven", "Beschikbaar voor huisarts en fysio.");
        writeConsultButton.setOnAction(event -> writeConsult());

        allergiesButton = createActionButton("Allergieen bekijken", "Beschikbaar voor tandarts en apotheker.");
        allergiesButton.setOnAction(event -> showAllergies());

        medicationStatusLabel = createActionStatusLabel();
        updateDosageStatusLabel = createActionStatusLabel();
        consultStatusLabel = createActionStatusLabel();
        writeConsultStatusLabel = createActionStatusLabel();
        allergiesStatusLabel = createActionStatusLabel();

        medicationActionCard = createActionCard("Medicatie bekijken", "Bekijk medicatie die zichtbaar is voor deze rol.", medicationStatusLabel, medicationButton);
        updateDosageActionCard = createActionCard("Dosering aanpassen", "Alleen beschikbaar voor rollen met wijzigrechten.", updateDosageStatusLabel, updateDosageButton);
        consultActionCard = createActionCard("Consulten bekijken", "Bekijk consulten die toegankelijk zijn voor deze rol.", consultStatusLabel, consultButton);
        writeConsultActionCard = createActionCard("Consult schrijven", "Voeg een nieuw consult toe als jouw rol dit mag.", writeConsultStatusLabel, writeConsultButton);
        allergiesActionCard = createActionCard("Allergieen bekijken", "Bekijk allergieen als jouw rol toegang heeft.", allergiesStatusLabel, allergiesButton);

        Label title = new Label("Acties");
        title.getStyleClass().add("section-title");
        Label subtitle = new Label("Beschikbare opties voor het actieve profiel.");
        subtitle.setWrapText(true);
        subtitle.getStyleClass().add("action-description");

        VBox actions = new VBox(10,
                title,
                subtitle,
                medicationActionCard,
                updateDosageActionCard,
                consultActionCard,
                writeConsultActionCard,
                allergiesActionCard);
        actions.setPadding(new Insets(0, 0, 0, 12));
        actions.setPrefWidth(255);
        actions.getStyleClass().add("action-panel");

        ScrollPane scrollPane = new ScrollPane(actions);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefWidth(270);
        scrollPane.setHbarPolicy(ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("action-panel-scroll");
        return scrollPane;
    }

    private VBox createActionCard(String title, String description, Label statusLabel, Button button) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("section-title");
        Label descriptionLabel = new Label(description);
        descriptionLabel.setWrapText(true);
        descriptionLabel.getStyleClass().add("action-description");
        VBox card = new VBox(8, titleLabel, descriptionLabel, statusLabel, button);
        card.getStyleClass().add("action-card");
        return card;
    }

    private Label createActionStatusLabel() {
        Label label = new Label();
        label.getStyleClass().add("action-status");
        return label;
    }

    private Button createActionButton(String text, String tooltip) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setTooltip(new Tooltip(tooltip));
        button.getStyleClass().addAll("action-button", "primary-button");
        return button;
    }

    private void refreshAll() {
        currentUserLabel.setText(currentUser.getUserName());
        roleBadgeLabel.setText(currentUser.getRole().getDisplayName());

        if (!hasSelectedPatient()) {
            showEmptyPatientState();
            return;
        }

        Patient patient = selectedPatient;
        patientAvatarLabel.setText(getPatientInitials(patient));
        patientNameLabel.setText(patient.getFirstName() + " " + patient.getSurname());
        patientMetaLabel.setText("Patient ID " + patient.getId() + " - Geboren op " + patient.getDateOfBirth());
        headerAgeLabel.setText("Leeftijd: " + patient.getAge() + " jaar");
        headerBmiLabel.setText(String.format("BMI: %.1f", patient.calculateBmi()));
        bmiStatValue.setText(String.format("%.1f", patient.calculateBmi()));
        ageStatValue.setText(patient.getAge() + " jaar");
        medicationStatValue.setText(String.valueOf(patient.getMedicationManager().getMedications().size()));
        consultStatValue.setText(String.valueOf(patient.getConsultManager().getConsults().size()));
        allergyStatValue.setText(String.valueOf(patient.getAllergies().size()));
        statusPatientLabel.setText("Geselecteerde patient: " + patient.fullName());
        statusProfileLabel.setText("Actief profiel: " + getProfileDisplayName(currentUser.getRole()));
        statusAccessLabel.setText("Toegang: " + getAccessSummary());
        setLastAction("dashboard geopend");

        patientDetails.getChildren().clear();
        addDetailRow(0, "Naam", patient.getFirstName() + " " + patient.getSurname());
        addDetailRow(1, "Geboortedatum", patient.getDateOfBirth().toString());
        addDetailRow(2, "Leeftijd", patient.getAge() + " jaar");
        addDetailRow(3, "Lengte", String.format("%.2f m", patient.getHeight()));
        addDetailRow(4, "Gewicht", String.format("%.1f kg", patient.getWeight()));
        addDetailRow(5, "BMI", String.format("%.1f", patient.calculateBmi()));
        addDetailRow(6, "Medicaties", String.valueOf(patient.getMedicationManager().getMedications().size()));
        addDetailRow(7, "Consulten", String.valueOf(patient.getConsultManager().getConsults().size()));
        addDetailRow(8, "Allergieen", String.valueOf(patient.getAllergies().size()));

        medicationButton.setDisable(!currentUser.canOpenMedicationMenu());
        updateDosageButton.setDisable(!currentUser.canAdjustMedicationDosage());
        consultButton.setDisable(!currentUser.canOpenConsultMenu());
        writeConsultButton.setDisable(!currentUser.canWriteConsult());
        allergiesButton.setDisable(!currentUser.canViewAllergies());
        medicationNavButton.setDisable(!currentUser.canOpenMedicationMenu());
        consultNavButton.setDisable(!currentUser.canOpenConsultMenu());
        allergiesNavButton.setDisable(!currentUser.canViewAllergies());
        resetSidebarWhenActiveItemIsDisabled();
        setActionCardDisabled(medicationActionCard, !currentUser.canOpenMedicationMenu());
        setActionCardDisabled(updateDosageActionCard, !currentUser.canAdjustMedicationDosage());
        setActionCardDisabled(consultActionCard, !currentUser.canOpenConsultMenu());
        setActionCardDisabled(writeConsultActionCard, !currentUser.canWriteConsult());
        setActionCardDisabled(allergiesActionCard, !currentUser.canViewAllergies());
        updateActionStatus(medicationStatusLabel, currentUser.canOpenMedicationMenu());
        updateActionStatus(updateDosageStatusLabel, currentUser.canAdjustMedicationDosage());
        updateActionStatus(consultStatusLabel, currentUser.canOpenConsultMenu());
        updateActionStatus(writeConsultStatusLabel, currentUser.canWriteConsult());
        updateActionStatus(allergiesStatusLabel, currentUser.canViewAllergies());

        resultArea.setText("Geselecteerde patient: " + patient.fullName()
                + "\nActief profiel: " + getProfileDisplayName(currentUser.getRole())
                + "\nBeschikbare acties worden bepaald door de gekozen rol.");
    }

    private boolean hasSelectedPatient() {
        return selectedPatient != null;
    }

    private void showEmptyPatientState() {
        patientAvatarLabel.setText("");
        patientNameLabel.setText("Selecteer een patient");
        patientMetaLabel.setText("Zoek links op naam of patient-ID om een dossier te openen.");
        headerAgeLabel.setText("Leeftijd: -");
        headerBmiLabel.setText("BMI: -");
        bmiStatValue.setText("-");
        ageStatValue.setText("-");
        medicationStatValue.setText("-");
        consultStatValue.setText("-");
        allergyStatValue.setText("-");

        patientDetails.getChildren().clear();
        addDetailRow(0, "Status", "Geen patient geselecteerd");
        addDetailRow(1, "Volgende stap", "Open Patient zoeken en kies een patient uit de resultaten.");

        statusPatientLabel.setText("Geselecteerde patient: geen");
        statusProfileLabel.setText("Actief profiel: " + getProfileDisplayName(currentUser.getRole()));
        statusAccessLabel.setText("Toegang: kies eerst een patient om dossieracties te gebruiken.");
        setLastAction("dashboard geopend");
        resultArea.setText("Selecteer een patient om het dossier te bekijken.");

        setPatientActionsDisabled(true);
        resetSidebarWhenActiveItemIsDisabled();
    }

    private void setPatientActionsDisabled(boolean disabled) {
        medicationButton.setDisable(disabled || !currentUser.canOpenMedicationMenu());
        updateDosageButton.setDisable(disabled || !currentUser.canAdjustMedicationDosage());
        consultButton.setDisable(disabled || !currentUser.canOpenConsultMenu());
        writeConsultButton.setDisable(disabled || !currentUser.canWriteConsult());
        allergiesButton.setDisable(disabled || !currentUser.canViewAllergies());
        bmiNavButton.setDisable(disabled);
        medicationNavButton.setDisable(disabled || !currentUser.canOpenMedicationMenu());
        consultNavButton.setDisable(disabled || !currentUser.canOpenConsultMenu());
        allergiesNavButton.setDisable(disabled || !currentUser.canViewAllergies());
        setActionCardDisabled(medicationActionCard, medicationButton.isDisabled());
        setActionCardDisabled(updateDosageActionCard, updateDosageButton.isDisabled());
        setActionCardDisabled(consultActionCard, consultButton.isDisabled());
        setActionCardDisabled(writeConsultActionCard, writeConsultButton.isDisabled());
        setActionCardDisabled(allergiesActionCard, allergiesButton.isDisabled());
        if (disabled) {
            updateActionStatus(medicationStatusLabel, false, "Selecteer eerst een patient");
            updateActionStatus(updateDosageStatusLabel, false, "Selecteer eerst een patient");
            updateActionStatus(consultStatusLabel, false, "Selecteer eerst een patient");
            updateActionStatus(writeConsultStatusLabel, false, "Selecteer eerst een patient");
            updateActionStatus(allergiesStatusLabel, false, "Selecteer eerst een patient");
        } else {
            updateActionStatus(medicationStatusLabel, !medicationButton.isDisabled());
            updateActionStatus(updateDosageStatusLabel, !updateDosageButton.isDisabled());
            updateActionStatus(consultStatusLabel, !consultButton.isDisabled());
            updateActionStatus(writeConsultStatusLabel, !writeConsultButton.isDisabled());
            updateActionStatus(allergiesStatusLabel, !allergiesButton.isDisabled());
        }
    }

    private void showSelectPatientMessage() {
        resultArea.setText("Selecteer eerst een patient om deze actie te gebruiken.");
    }

    private String getAccessSummary() {
        List<String> access = new ArrayList<>();
        if (currentUser.canOpenMedicationMenu()) {
            access.add("medicatie");
        }
        if (currentUser.canAdjustMedicationDosage()) {
            access.add("dosering aanpassen");
        }
        if (currentUser.canOpenConsultMenu()) {
            access.add("consulten");
        }
        if (currentUser.canWriteConsult()) {
            access.add("consult schrijven");
        }
        if (currentUser.canViewAllergies()) {
            access.add("allergieen");
        }
        return access.isEmpty() ? "alleen basisgegevens" : String.join(", ", access);
    }

    private void setLastAction(String action) {
        if (statusLastActionLabel != null) {
            statusLastActionLabel.setText("Laatste actie: " + action);
        }
    }

    private String getPatientInitials(Patient patient) {
        String firstInitial = patient.getFirstName().isBlank() ? "" : patient.getFirstName().substring(0, 1);
        String surnameInitial = patient.getSurname().isBlank() ? "" : patient.getSurname().substring(0, 1);
        return (firstInitial + surnameInitial).toUpperCase();
    }

    private void resetSidebarWhenActiveItemIsDisabled() {
        List<Button> buttons = List.of(bmiNavButton, medicationNavButton, consultNavButton, allergiesNavButton);
        for (Button button : buttons) {
            if (button.isDisabled() && button.getStyleClass().contains("sidebar-button-active")) {
                setActiveSidebarButton(dashboardNavButton);
                return;
            }
        }
    }

    private void setActionCardDisabled(VBox card, boolean disabled) {
        card.getStyleClass().removeAll("action-card-disabled");
        if (disabled) {
            card.getStyleClass().add("action-card-disabled");
        }
    }

    private void updateActionStatus(Label label, boolean available) {
        updateActionStatus(label, available, available ? "Beschikbaar" : "Niet beschikbaar voor dit profiel");
    }

    private void updateActionStatus(Label label, boolean available, String text) {
        label.setText(text);
        label.getStyleClass().removeAll("action-status-available", "action-status-disabled");
        label.getStyleClass().add(available ? "action-status-available" : "action-status-disabled");
    }

    private void addDetailRow(int row, String label, String value) {
        Label key = new Label(label + ":");
        key.getStyleClass().add("detail-key");
        Label val = new Label(value);
        val.getStyleClass().add("detail-value");
        patientDetails.add(key, 0, row);
        patientDetails.add(val, 1, row);
    }

    private void showMedications() {
        if (!hasSelectedPatient()) {
            showSelectPatientMessage();
            return;
        }
        setLastAction("medicatie bekeken");
        List<Medication> medications = getVisibleMedications();
        if (medications.isEmpty()) {
            resultArea.setText("Geen zichtbare medicatie voor deze rol.");
            return;
        }

        StringBuilder builder = new StringBuilder("Zichtbare medicatie:\n");
        for (Medication medication : medications) {
            builder.append(String.format("[%d] %s%n", medication.getId(), medication.getDescription()));
        }
        resultArea.setText(builder.toString());
    }

    private void updateMedicationDosage() {
        if (!hasSelectedPatient()) {
            showSelectPatientMessage();
            return;
        }
        setLastAction("dosering aanpassen");
        List<Medication> medications = getVisibleMedications();
        if (medications.isEmpty()) {
            showInfo("Geen medicatie", "Er is geen medicatie beschikbaar om aan te passen.");
            return;
        }

        ChoiceDialog<Medication> medicationDialog = new ChoiceDialog<>(medications.get(0), medications);
        medicationDialog.setTitle("Dosering aanpassen");
        medicationDialog.setHeaderText("Kies medicatie");
        medicationDialog.setContentText("Medicatie:");
        Optional<Medication> selectedMedication = medicationDialog.showAndWait();
        if (selectedMedication.isEmpty()) {
            return;
        }

        Medication medication = selectedMedication.get();
        TextInputDialog dosageDialog = new TextInputDialog(String.format("%.1f", medication.getDosage()));
        dosageDialog.setTitle("Dosering aanpassen");
        dosageDialog.setHeaderText(medication.getName());
        dosageDialog.setContentText("Nieuwe dosering in mg:");
        Optional<String> dosageInput = dosageDialog.showAndWait();
        if (dosageInput.isEmpty()) {
            return;
        }

        try {
            double newDosage = Double.parseDouble(dosageInput.get().trim().replace(',', '.'));
            selectedPatient.getMedicationManager().updateMedication(
                    medication.getId(), medication.getType(), medication.getName(), newDosage);
            refreshAll();
            showMedications();
        } catch (IllegalArgumentException e) {
            showInfo("Ongeldige dosering", e.getMessage());
        }
    }

    private void showConsults() {
        if (!hasSelectedPatient()) {
            showSelectPatientMessage();
            return;
        }
        setLastAction("consulten bekeken");
        List<Consult> consults = getVisibleConsults();
        if (consults.isEmpty()) {
            resultArea.setText("Geen zichtbare consulten voor deze rol.");
            return;
        }

        StringBuilder builder = new StringBuilder("Zichtbare consulten:\n");
        for (Consult consult : consults) {
            String sensitivity = consult.isSensitive() ? "gevoelig" : "niet-gevoelig";
            builder.append(String.format("[%d] %s (%s, %s):%n%s%n%n",
                    consult.getId(),
                    consult.getAuthorName(),
                    consult.getAuthorRole().getDisplayName(),
                    sensitivity,
                    consult.getNote()));
        }
        resultArea.setText(builder.toString());
    }

    private void writeConsult() {
        if (!hasSelectedPatient()) {
            showSelectPatientMessage();
            return;
        }
        setLastAction("consult schrijven");
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Consult schrijven");
        dialog.setHeaderText("Nieuw consult voor " + selectedPatient.fullName());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextArea noteArea = new TextArea();
        noteArea.setWrapText(true);
        noteArea.setPrefRowCount(5);
        CheckBox sensitiveCheck = new CheckBox("Gevoelig consult");
        sensitiveCheck.setDisable(!currentUser.canWriteSensitiveConsult());

        VBox content = new VBox(8, new Label("Consulttekst:"), noteArea, sensitiveCheck);
        dialog.getDialogPane().setContent(content);
        dialog.setResultConverter(button -> button == ButtonType.OK ? noteArea.getText() : null);

        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return;
        }

        String note = result.get().trim();
        if (note.isBlank()) {
            showInfo("Consult niet opgeslagen", "Consulttekst is verplicht.");
            return;
        }

        selectedPatient.getConsultManager().addConsult(
                currentUser.getUserName(),
                currentUser.getRole(),
                note,
                sensitiveCheck.isSelected() && currentUser.canWriteSensitiveConsult());
        refreshAll();
        showConsults();
    }

    private void showAllergies() {
        if (!hasSelectedPatient()) {
            showSelectPatientMessage();
            return;
        }
        setLastAction("allergieen bekeken");
        List<String> allergies = selectedPatient.getAllergies();
        if (allergies.isEmpty()) {
            resultArea.setText("Geen allergieen bekend.");
            return;
        }

        StringBuilder builder = new StringBuilder("Allergieen:\n");
        for (String allergy : allergies) {
            builder.append("- ").append(allergy).append('\n');
        }
        resultArea.setText(builder.toString());
    }

    private List<Medication> getVisibleMedications() {
        List<Medication> visible = new ArrayList<>();
        if (!hasSelectedPatient()) {
            return visible;
        }
        for (Medication medication : selectedPatient.getMedicationManager().getMedications()) {
            if (currentUser.canViewMedication(medication)) {
                visible.add(medication);
            }
        }
        return visible;
    }

    private List<Consult> getVisibleConsults() {
        List<Consult> visible = new ArrayList<>();
        if (!hasSelectedPatient()) {
            return visible;
        }
        for (Consult consult : selectedPatient.getConsultManager().getConsults()) {
            if (currentUser.canViewConsult(consult)) {
                visible.add(consult);
            }
        }
        return visible;
    }

    private User createUser(UserRole role) {
        return switch (role) {
            case HUISARTS -> new HuisartsUser(1, "Eric Veldman");
            case APOTHEKER -> new ApothekerUser(2, "Jan Broekhuizen");
            case FYSIO -> new FysioUser(3, "Sanne Koelewijn");
            case TANDARTS -> new TandartsUser(4, "Eva Kok");
        };
    }

    private String getProfileDisplayName(UserRole role) {
        User user = createUser(role);
        return String.format("%s - %s", user.getUserName(), role.getDisplayName());
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
