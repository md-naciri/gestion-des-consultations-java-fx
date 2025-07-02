package ma.enset.gestionconsultation.entities;

import java.sql.Date;
import java.time.LocalDate;

public class Consultation {
    private int idConsultation;
    private Date dateConsultation;
    private String description;
    private Patient patient;

    public Consultation() {}

    public Consultation(Date dateConsultation, String description, Patient patient) {
        this.dateConsultation = dateConsultation;
        this.description = description;
        this.patient = patient;
    }

    public int getIdConsultation() {
        return idConsultation;
    }

    public void setIdConsultation(int idConsultation) {
        this.idConsultation = idConsultation;
    }

    public Date getDateConsultation() {
        return dateConsultation;
    }

    public void setDateConsultation(Date dateConsultation) {
        this.dateConsultation = dateConsultation;
    }

    public void setDateConsultation(LocalDate localDate) {
        this.dateConsultation = Date.valueOf(localDate);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }
}