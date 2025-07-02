package ma.enset.gestionconsultation.dao.impl;

import ma.enset.gestionconsultation.dao.DatabaseConnection;
import ma.enset.gestionconsultation.dao.PatientDao;
import ma.enset.gestionconsultation.entities.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PatientDaoImpl implements PatientDao {

    @Override
    public void save(Patient patient) throws SQLException {
        String sql = "INSERT INTO PATIENTS(nom, prenom, tel) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, patient.getNom());
            stmt.setString(2, patient.getPrenom());
            stmt.setString(3, patient.getTelephone());
            stmt.executeUpdate();
        }
    }

    @Override
    public void update(Patient patient) throws SQLException {
        String sql = "UPDATE PATIENTS SET nom = ?, prenom = ?, tel = ? WHERE id_patient = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, patient.getNom());
            stmt.setString(2, patient.getPrenom());
            stmt.setString(3, patient.getTelephone());
            stmt.setInt(4, patient.getIdPatient());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Patient patient) throws SQLException {
        String sql = "DELETE FROM PATIENTS WHERE id_patient = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, patient.getIdPatient());
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Patient> findAll() throws SQLException {
        String sql = "SELECT * FROM PATIENTS ORDER BY nom, prenom";
        List<Patient> patients = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                patients.add(mapResultSetToPatient(rs));
            }
        }
        return patients;
    }

    @Override
    public Patient findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM PATIENTS WHERE id_patient = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPatient(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Patient> searchByName(String query) throws SQLException {
        String sql = "SELECT * FROM PATIENTS WHERE nom LIKE ? OR prenom LIKE ? ORDER BY nom, prenom";
        List<Patient> patients = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String searchPattern = "%" + query + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    patients.add(mapResultSetToPatient(rs));
                }
            }
        }
        return patients;
    }

    private Patient mapResultSetToPatient(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setIdPatient(rs.getInt("id_patient"));
        patient.setNom(rs.getString("nom"));
        patient.setPrenom(rs.getString("prenom"));
        patient.setTelephone(rs.getString("tel"));
        return patient;
    }
}