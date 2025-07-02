package ma.enset.gestionconsultation.service.impl;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import ma.enset.gestionconsultation.dao.ConsultationDao;
import ma.enset.gestionconsultation.dao.PatientDao;
import ma.enset.gestionconsultation.dao.impl.ConsultationDaoImpl;
import ma.enset.gestionconsultation.dao.impl.PatientDaoImpl;
import ma.enset.gestionconsultation.entities.Consultation;
import ma.enset.gestionconsultation.entities.Patient;
import ma.enset.gestionconsultation.service.CabinetService;

import java.sql.SQLException;
import java.util.List;

public class CabinetServiceImpl implements CabinetService {
    private static CabinetServiceImpl instance;
    private final PatientDao patientDao;
    private final ConsultationDao consultationDao;
    private final ObservableList<Patient> patientsObservable;

    private CabinetServiceImpl() {
        this.patientDao = new PatientDaoImpl();
        this.consultationDao = new ConsultationDaoImpl();
        this.patientsObservable = FXCollections.observableArrayList();
    }

    public static CabinetServiceImpl getInstance() {
        if (instance == null) {
            instance = new CabinetServiceImpl();
        }
        return instance;
    }

    @Override
    public void ajouterPatient(Patient patient) {
        try {
            patientDao.save(patient);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'ajout du patient", e);
        }
    }

    @Override
    public void modifierPatient(Patient patient) {
        try {
            patientDao.update(patient);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la modification du patient", e);
        }
    }

    @Override
    public void supprimerPatient(Patient patient) {
        try {
            patientDao.delete(patient);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression du patient", e);
        }
    }

    @Override
    public Patient getPatient(int id) {
        try {
            return patientDao.findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche du patient", e);
        }
    }

    @Override
    public List<Patient> getAllPatients() {
        try {
            return patientDao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des patients", e);
        }
    }

    @Override
    public List<Patient> rechercherPatients(String query) {
        try {
            return patientDao.searchByName(query);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche des patients", e);
        }
    }

    @Override
    public ObservableList<Patient> getPatientsObservable() {
        if (patientsObservable.isEmpty()) {
            patientsObservable.setAll(getAllPatients());
        }
        return patientsObservable;
    }

    @Override
    public void actualiserPatients() {
        patientsObservable.setAll(getAllPatients());
    }

    @Override
    public void ajouterConsultation(Consultation consultation) {
        try {
            consultationDao.save(consultation);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'ajout de la consultation", e);
        }
    }

    @Override
    public void modifierConsultation(Consultation consultation) {
        try {
            consultationDao.update(consultation);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la modification de la consultation", e);
        }
    }

    @Override
    public void supprimerConsultation(Consultation consultation) {
        try {
            consultationDao.delete(consultation);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de la consultation", e);
        }
    }

    @Override
    public Consultation getConsultation(int id) {
        try {
            return consultationDao.findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche de la consultation", e);
        }
    }

    @Override
    public List<Consultation> getAllConsultations() {
        try {
            return consultationDao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des consultations", e);
        }
    }
}