package ma.enset.gestionconsultation.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ma.enset.gestionconsultation.entities.Consultation;
import ma.enset.gestionconsultation.entities.Patient;
import ma.enset.gestionconsultation.service.CabinetService;
import ma.enset.gestionconsultation.service.impl.CabinetServiceImpl;
import ma.enset.gestionconsultation.utils.AlertUtils;

import java.net.URL;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class ConsultationController implements Initializable {

    @FXML private DatePicker dateField;
    @FXML private ComboBox<Patient> patientCombo;
    @FXML private TextArea descriptionArea;
    @FXML private TableView<Consultation> consultationsTable;
    @FXML private TableColumn<Consultation, Integer> idColumn;
    @FXML private TableColumn<Consultation, Date> dateColumn;
    @FXML private TableColumn<Consultation, String> descriptionColumn;
    @FXML private TableColumn<Consultation, String> patientColumn;
    @FXML private Button ajouterBtn;
    @FXML private Button modifierBtn;
    @FXML private Button supprimerBtn;
    @FXML private Label messageLabel;

    private CabinetService cabinetService;
    private ObservableList<Consultation> consultations;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cabinetService = CabinetServiceImpl.getInstance();
        setupTableColumns();
        loadData();
        setupEventHandlers();
        updateButtonStates();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("idConsultation"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("dateConsultation"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        patientColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getPatient().getNomComplet()));
    }

    private void loadData() {
        patientCombo.setItems(cabinetService.getPatientsObservable());
        consultations = FXCollections.observableArrayList(cabinetService.getAllConsultations());
        consultationsTable.setItems(consultations);
    }

    private void setupEventHandlers() {
        consultationsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                fillFormFields(newSelection);
            } else {
                clearFormFields();
            }
            updateButtonStates();
        });
    }

    private void fillFormFields(Consultation consultation) {
        dateField.setValue(consultation.getDateConsultation().toLocalDate());
        descriptionArea.setText(consultation.getDescription());
        
        for (Patient patient : patientCombo.getItems()) {
            if (patient.getIdPatient() == consultation.getPatient().getIdPatient()) {
                patientCombo.getSelectionModel().select(patient);
                break;
            }
        }
    }

    private void clearFormFields() {
        dateField.setValue(null);
        descriptionArea.clear();
        patientCombo.getSelectionModel().clearSelection();
    }

    private void updateButtonStates() {
        boolean consultationSelected = consultationsTable.getSelectionModel().getSelectedItem() != null;
        modifierBtn.setDisable(!consultationSelected);
        supprimerBtn.setDisable(!consultationSelected);
    }

    @FXML
    private void ajouterConsultation() {
        if (!validateFields()) return;

        try {
            Consultation consultation = new Consultation();
            consultation.setDateConsultation(dateField.getValue());
            consultation.setDescription(descriptionArea.getText().trim());
            consultation.setPatient(patientCombo.getSelectionModel().getSelectedItem());
            
            cabinetService.ajouterConsultation(consultation);
            refreshData();
            clearFormFields();
            showSuccessMessage("Consultation ajoutée avec succès");
        } catch (Exception e) {
            AlertUtils.showError("Erreur", "Impossible d'ajouter la consultation: " + e.getMessage());
        }
    }

    @FXML
    private void modifierConsultation() {
        Consultation selectedConsultation = consultationsTable.getSelectionModel().getSelectedItem();
        if (selectedConsultation == null || !validateFields()) return;

        try {
            selectedConsultation.setDateConsultation(dateField.getValue());
            selectedConsultation.setDescription(descriptionArea.getText().trim());
            selectedConsultation.setPatient(patientCombo.getSelectionModel().getSelectedItem());
            
            cabinetService.modifierConsultation(selectedConsultation);
            refreshData();
            clearFormFields();
            showSuccessMessage("Consultation modifiée avec succès");
        } catch (Exception e) {
            AlertUtils.showError("Erreur", "Impossible de modifier la consultation: " + e.getMessage());
        }
    }

    @FXML
    private void supprimerConsultation() {
        Consultation selectedConsultation = consultationsTable.getSelectionModel().getSelectedItem();
        if (selectedConsultation == null) return;

        if (AlertUtils.showConfirmation("Confirmation", 
            "Êtes-vous sûr de vouloir supprimer cette consultation ?")) {
            try {
                cabinetService.supprimerConsultation(selectedConsultation);
                refreshData();
                clearFormFields();
                showSuccessMessage("Consultation supprimée avec succès");
            } catch (Exception e) {
                AlertUtils.showError("Erreur", "Impossible de supprimer la consultation: " + e.getMessage());
            }
        }
    }

    private boolean validateFields() {
        if (dateField.getValue() == null) {
            AlertUtils.showWarning("Validation", "Veuillez sélectionner une date");
            return false;
        }
        if (descriptionArea.getText().trim().isEmpty()) {
            AlertUtils.showWarning("Validation", "Veuillez saisir une description");
            return false;
        }
        if (patientCombo.getSelectionModel().getSelectedItem() == null) {
            AlertUtils.showWarning("Validation", "Veuillez sélectionner un patient");
            return false;
        }
        return true;
    }

    private void refreshData() {
        consultations.setAll(cabinetService.getAllConsultations());
    }

    private void showSuccessMessage(String message) {
        messageLabel.setText(message);
        messageLabel.setVisible(true);
    }
}