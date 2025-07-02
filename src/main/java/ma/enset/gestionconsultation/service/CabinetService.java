package ma.enset.gestionconsultation.service;

import javafx.collections.ObservableList;
import ma.enset.gestionconsultation.entities.Consultation;
import ma.enset.gestionconsultation.entities.Patient;

import java.util.List;

public interface CabinetService {
    void ajouterPatient(Patient patient);
    void modifierPatient(Patient patient);
    void supprimerPatient(Patient patient);
    Patient getPatient(int id);
    List<Patient> getAllPatients();
    List<Patient> rechercherPatients(String query);
    ObservableList<Patient> getPatientsObservable();
    void actualiserPatients();

    void ajouterConsultation(Consultation consultation);
    void modifierConsultation(Consultation consultation);
    void supprimerConsultation(Consultation consultation);
    Consultation getConsultation(int id);
    List<Consultation> getAllConsultations();
}