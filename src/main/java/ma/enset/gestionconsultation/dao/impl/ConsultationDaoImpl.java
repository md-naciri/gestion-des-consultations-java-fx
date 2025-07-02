package ma.enset.gestionconsultation.dao.impl;

import ma.enset.gestionconsultation.dao.ConsultationDao;
import ma.enset.gestionconsultation.dao.DatabaseConnection;
import ma.enset.gestionconsultation.entities.Consultation;
import ma.enset.gestionconsultation.entities.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConsultationDaoImpl implements ConsultationDao {

    @Override
    public void save(Consultation consultation) throws SQLException {
        String sql = "INSERT INTO CONSULTATION(date_consultation, description, id_patient) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, consultation.getDateConsultation());
            stmt.setString(2, consultation.getDescription());
            stmt.setInt(3, consultation.getPatient().getIdPatient());
            stmt.executeUpdate();
        }
    }

    @Override
    public void update(Consultation consultation) throws SQLException {
        String sql = "UPDATE CONSULTATION SET date_consultation = ?, description = ?, id_patient = ? WHERE id_consultation = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, consultation.getDateConsultation());
            stmt.setString(2, consultation.getDescription());
            stmt.setInt(3, consultation.getPatient().getIdPatient());
            stmt.setInt(4, consultation.getIdConsultation());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Consultation consultation) throws SQLException {
        String sql = "DELETE FROM CONSULTATION WHERE id_consultation = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, consultation.getIdConsultation());
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Consultation> findAll() throws SQLException {
        String sql = """
            SELECT c.id_consultation, c.date_consultation, c.description, 
                   p.id_patient, p.nom, p.prenom, p.tel
            FROM CONSULTATION c 
            JOIN PATIENTS p ON c.id_patient = p.id_patient 
            ORDER BY c.date_consultation DESC
        """;
        
        List<Consultation> consultations = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                consultations.add(mapResultSetToConsultation(rs));
            }
        }
        return consultations;
    }

    @Override
    public Consultation findById(Integer id) throws SQLException {
        String sql = """
            SELECT c.id_consultation, c.date_consultation, c.description, 
                   p.id_patient, p.nom, p.prenom, p.tel
            FROM CONSULTATION c 
            JOIN PATIENTS p ON c.id_patient = p.id_patient 
            WHERE c.id_consultation = ?
        """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToConsultation(rs);
                }
            }
        }
        return null;
    }

    private Consultation mapResultSetToConsultation(ResultSet rs) throws SQLException {
        Consultation consultation = new Consultation();
        consultation.setIdConsultation(rs.getInt("id_consultation"));
        consultation.setDateConsultation(rs.getDate("date_consultation"));
        consultation.setDescription(rs.getString("description"));

        Patient patient = new Patient();
        patient.setIdPatient(rs.getInt("id_patient"));
        patient.setNom(rs.getString("nom"));
        patient.setPrenom(rs.getString("prenom"));
        patient.setTelephone(rs.getString("tel"));
        
        consultation.setPatient(patient);
        return consultation;
    }
}