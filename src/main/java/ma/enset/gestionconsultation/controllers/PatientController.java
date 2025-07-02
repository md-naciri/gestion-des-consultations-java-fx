package ma.enset.gestionconsultation.controllers;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ma.enset.gestionconsultation.entities.Patient;
import ma.enset.gestionconsultation.service.CabinetService;
import ma.enset.gestionconsultation.service.impl.CabinetServiceImpl;
import ma.enset.gestionconsultation.utils.AlertUtils;

import java.net.URL;
import java.util.ResourceBundle;

public class PatientController implements Initializable {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField telephoneField;
    @FXML private TextField rechercheField;
    @FXML private TableView<Patient> patientsTable;
    @FXML private TableColumn<Patient, Integer> idColumn;
    @FXML private TableColumn<Patient, String> nomColumn;
    @FXML private TableColumn<Patient, String> prenomColumn;
    @FXML private TableColumn<Patient, String> telephoneColumn;
    @FXML private Button ajouterBtn;
    @FXML private Button modifierBtn;
    @FXML private Button supprimerBtn;
    @FXML private Label messageLabel;

    private CabinetService cabinetService;
    private ObservableList<Patient> patients;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cabinetService = CabinetServiceImpl.getInstance();
        setupTableColumns();
        loadPatients();
        setupEventHandlers();
        updateButtonStates();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("idPatient"));
        nomColumn.setCellValueFactory(new PropertyValueFactory<>("nom"));
        prenomColumn.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        telephoneColumn.setCellValueFactory(new PropertyValueFactory<>("telephone"));
    }

    private void loadPatients() {
        patients = cabinetService.getPatientsObservable();
        patientsTable.setItems(patients);
    }

    private void setupEventHandlers() {
        rechercheField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                patients.setAll(cabinetService.getAllPatients());
            } else {
                patients.setAll(cabinetService.rechercherPatients(newValue.trim()));
            }
        });

        patientsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                fillFormFields(newSelection);
            } else {
                clearFormFields();
            }
            updateButtonStates();
        });
    }

    private void fillFormFields(Patient patient) {
        nomField.setText(patient.getNom());
        prenomField.setText(patient.getPrenom());
        telephoneField.setText(patient.getTelephone());
    }

    private void clearFormFields() {
        nomField.clear();
        prenomField.clear();
        telephoneField.clear();
    }

    private void updateButtonStates() {
        boolean patientSelected = patientsTable.getSelectionModel().getSelectedItem() != null;
        modifierBtn.setDisable(!patientSelected);
        supprimerBtn.setDisable(!patientSelected);
    }

    @FXML
    private void ajouterPatient() {
        if (!validateFields()) return;

        try {
            Patient patient = new Patient(
                nomField.getText().trim(),
                prenomField.getText().trim(),
                telephoneField.getText().trim()
            );
            
            cabinetService.ajouterPatient(patient);
            refreshData();
            clearFormFields();
            showSuccessMessage("Patient ajouté avec succès");
        } catch (Exception e) {
            AlertUtils.showError("Erreur", "Impossible d'ajouter le patient: " + e.getMessage());
        }
    }

    @FXML
    private void modifierPatient() {
        Patient selectedPatient = patientsTable.getSelectionModel().getSelectedItem();
        if (selectedPatient == null || !validateFields()) return;

        try {
            selectedPatient.setNom(nomField.getText().trim());
            selectedPatient.setPrenom(prenomField.getText().trim());
            selectedPatient.setTelephone(telephoneField.getText().trim());
            
            cabinetService.modifierPatient(selectedPatient);
            refreshData();
            clearFormFields();
            showSuccessMessage("Patient modifié avec succès");
        } catch (Exception e) {
            AlertUtils.showError("Erreur", "Impossible de modifier le patient: " + e.getMessage());
        }
    }

    @FXML
    private void supprimerPatient() {
        Patient selectedPatient = patientsTable.getSelectionModel().getSelectedItem();
        if (selectedPatient == null) return;

        if (AlertUtils.showConfirmation("Confirmation", 
            "Êtes-vous sûr de vouloir supprimer le patient " + selectedPatient.getNomComplet() + " ?")) {
            try {
                cabinetService.supprimerPatient(selectedPatient);
                refreshData();
                clearFormFields();
                showSuccessMessage("Patient supprimé avec succès");
            } catch (Exception e) {
                AlertUtils.showError("Erreur", "Impossible de supprimer le patient: " + e.getMessage());
            }
        }
    }

    private boolean validateFields() {
        if (nomField.getText().trim().isEmpty() || 
            prenomField.getText().trim().isEmpty() || 
            telephoneField.getText().trim().isEmpty()) {
            AlertUtils.showWarning("Validation", "Tous les champs sont obligatoires");
            return false;
        }
        return true;
    }

    private void refreshData() {
        cabinetService.actualiserPatients();
        patientsTable.refresh();
    }

    private void showSuccessMessage(String message) {
        messageLabel.setText(message);
        messageLabel.setVisible(true);
    }
}