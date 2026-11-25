package org.example.repository;

import org.example.model.Patient;
import org.example.model.TriageGroup;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PostgresPatientsRepository {
    private static final String URL = "jdbc:postgresql://localhost:5432/Patients"; // Проверьте имя базы!
    private static final String USER = "postgres";
    private static final String PASSWORD = "14032006";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void savePatient(Patient patient) {
        String sql = "INSERT INTO patients (id, full_name, policy_number, birth_date, decease, triage_group) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (id) DO UPDATE SET " +
                "full_name = EXCLUDED.full_name, " +
                "policy_number = EXCLUDED.policy_number, " +
                "birth_date = EXCLUDED.birth_date, " +
                "decease = EXCLUDED.decease, " +
                "triage_group = EXCLUDED.triage_group";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, patient.getId());
            pstmt.setString(2, patient.getFullName());
            pstmt.setString(3, patient.getPolicyNumber());

            // Правильная передача LocalDate в PostgreSQL
            pstmt.setObject(4, patient.getBirthDate());

            pstmt.setString(5, patient.getDecease());
            pstmt.setString(6, patient.getTriageGroup().name());

            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Пациент успешно сохранён/обновлён в БД: " + patient.getFullName());

        } catch (SQLException e) {
            System.err.println("Ошибка при сохранении пациента: " + e.getMessage());
        }
    }

    public static List<Patient> findAll() {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM patients";

        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Patient p = new Patient(
                        rs.getLong("id"),
                        rs.getString("full_name"),
                        rs.getString("policy_number"),
                        rs.getObject("birth_date", LocalDate.class),
                        rs.getString("decease")
                );
                p.setTriageGroup(TriageGroup.valueOf(rs.getString("triage_group")));
                patients.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }
}