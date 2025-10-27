package com.medicinereminder.database;

import com.medicinereminder.model.Dose;
import com.medicinereminder.model.Medicine;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Manages SQLite database operations for the Medicine Reminder App
 */
public class DatabaseManager {
    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());
    private static final String DB_URL = "jdbc:sqlite:medicine_reminder.db";
    
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        initializeDatabase();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void initializeDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTables();
            LOGGER.info("Database initialized successfully");
        } catch (SQLException e) {
            LOGGER.severe("Failed to initialize database: " + e.getMessage());
        }
    }

    public synchronized void reopenConnection() {
        closeConnection();
        try {
            connection = DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            LOGGER.severe("Failed to reopen database: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        // Create medicines table
        String createMedicinesTable = """
            CREATE TABLE IF NOT EXISTS medicines (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                description TEXT,
                dosage TEXT NOT NULL,
                frequency TEXT NOT NULL,
                schedule TEXT NOT NULL,
                instructions TEXT,
                is_active BOOLEAN DEFAULT 1,
                start_date TEXT,
                end_date TEXT,
                doctor_name TEXT,
                pharmacy_info TEXT
            )
        """;

        // Create doses table
        String createDosesTable = """
            CREATE TABLE IF NOT EXISTS doses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                medicine_id INTEGER NOT NULL,
                scheduled_time TEXT NOT NULL,
                taken_time TEXT,
                status TEXT NOT NULL,
                notes TEXT,
                reminder_sent BOOLEAN DEFAULT 0,
                FOREIGN KEY (medicine_id) REFERENCES medicines (id)
            )
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createMedicinesTable);
            stmt.execute(createDosesTable);
        }
    }

    // Medicine operations
    public int addMedicine(Medicine medicine) throws SQLException {
        String sql = """
            INSERT INTO medicines (name, description, dosage, frequency, schedule, 
                                 instructions, is_active, start_date, end_date, 
                                 doctor_name, pharmacy_info)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, medicine.getName());
            pstmt.setString(2, medicine.getDescription());
            pstmt.setString(3, medicine.getDosage());
            pstmt.setString(4, medicine.getFrequency());
            pstmt.setString(5, scheduleToString(medicine.getSchedule()));
            pstmt.setString(6, medicine.getInstructions());
            pstmt.setBoolean(7, medicine.isActive());
            pstmt.setString(8, medicine.getStartDate() != null ? medicine.getStartDate().toString() : null);
            pstmt.setString(9, medicine.getEndDate() != null ? medicine.getEndDate().toString() : null);
            pstmt.setString(10, medicine.getDoctorName());
            pstmt.setString(11, medicine.getPharmacyInfo());

            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public List<Medicine> getAllMedicines() throws SQLException {
        List<Medicine> medicines = new ArrayList<>();
        String sql = "SELECT * FROM medicines WHERE is_active = 1 ORDER BY name";

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Medicine medicine = new Medicine();
                medicine.setId(rs.getInt("id"));
                medicine.setName(rs.getString("name"));
                medicine.setDescription(rs.getString("description"));
                medicine.setDosage(rs.getString("dosage"));
                medicine.setFrequency(rs.getString("frequency"));
                medicine.setSchedule(stringToSchedule(rs.getString("schedule")));
                medicine.setInstructions(rs.getString("instructions"));
                medicine.setActive(rs.getBoolean("is_active"));
                // Parse dates if needed
                medicine.setDoctorName(rs.getString("doctor_name"));
                medicine.setPharmacyInfo(rs.getString("pharmacy_info"));
                
                medicines.add(medicine);
            }
        }
        return medicines;
    }

    public Medicine getMedicineById(int id) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Medicine medicine = new Medicine();
                    medicine.setId(rs.getInt("id"));
                    medicine.setName(rs.getString("name"));
                    medicine.setDescription(rs.getString("description"));
                    medicine.setDosage(rs.getString("dosage"));
                    medicine.setFrequency(rs.getString("frequency"));
                    medicine.setSchedule(stringToSchedule(rs.getString("schedule")));
                    medicine.setInstructions(rs.getString("instructions"));
                    medicine.setActive(rs.getBoolean("is_active"));
                    medicine.setDoctorName(rs.getString("doctor_name"));
                    medicine.setPharmacyInfo(rs.getString("pharmacy_info"));
                    
                    return medicine;
                }
            }
        }
        return null;
    }

    public boolean updateMedicine(Medicine medicine) throws SQLException {
        String sql = """
            UPDATE medicines SET name=?, description=?, dosage=?, frequency=?, 
                               schedule=?, instructions=?, is_active=?, start_date=?, 
                               end_date=?, doctor_name=?, pharmacy_info=?
            WHERE id=?
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, medicine.getName());
            pstmt.setString(2, medicine.getDescription());
            pstmt.setString(3, medicine.getDosage());
            pstmt.setString(4, medicine.getFrequency());
            pstmt.setString(5, scheduleToString(medicine.getSchedule()));
            pstmt.setString(6, medicine.getInstructions());
            pstmt.setBoolean(7, medicine.isActive());
            pstmt.setString(8, medicine.getStartDate() != null ? medicine.getStartDate().toString() : null);
            pstmt.setString(9, medicine.getEndDate() != null ? medicine.getEndDate().toString() : null);
            pstmt.setString(10, medicine.getDoctorName());
            pstmt.setString(11, medicine.getPharmacyInfo());
            pstmt.setInt(12, medicine.getId());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteMedicine(int id) throws SQLException {
        String sql = "UPDATE medicines SET is_active = 0 WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Dose operations
    public int addDose(Dose dose) throws SQLException {
        String sql = """
            INSERT INTO doses (medicine_id, scheduled_time, taken_time, status, notes, reminder_sent)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, dose.getMedicineId());
            pstmt.setString(2, dose.getScheduledTime().toString());
            pstmt.setString(3, dose.getTakenTime() != null ? dose.getTakenTime().toString() : null);
            pstmt.setString(4, dose.getStatus().name());
            pstmt.setString(5, dose.getNotes());
            pstmt.setBoolean(6, dose.isReminderSent());

            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public List<Dose> getDosesByMedicineId(int medicineId) throws SQLException {
        List<Dose> doses = new ArrayList<>();
        String sql = "SELECT * FROM doses WHERE medicine_id = ? ORDER BY scheduled_time DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, medicineId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Dose dose = new Dose();
                    dose.setId(rs.getInt("id"));
                    dose.setMedicineId(rs.getInt("medicine_id"));
                    dose.setScheduledTime(LocalDateTime.parse(rs.getString("scheduled_time")));
                    if (rs.getString("taken_time") != null) {
                        dose.setTakenTime(LocalDateTime.parse(rs.getString("taken_time")));
                    }
                    dose.setStatus(Dose.DoseStatus.valueOf(rs.getString("status")));
                    dose.setNotes(rs.getString("notes"));
                    dose.setReminderSent(rs.getBoolean("reminder_sent"));
                    
                    doses.add(dose);
                }
            }
        }
        return doses;
    }

    public boolean updateDose(Dose dose) throws SQLException {
        String sql = """
            UPDATE doses SET medicine_id=?, scheduled_time=?, taken_time=?, 
                           status=?, notes=?, reminder_sent=?
            WHERE id=?
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, dose.getMedicineId());
            pstmt.setString(2, dose.getScheduledTime().toString());
            pstmt.setString(3, dose.getTakenTime() != null ? dose.getTakenTime().toString() : null);
            pstmt.setString(4, dose.getStatus().name());
            pstmt.setString(5, dose.getNotes());
            pstmt.setBoolean(6, dose.isReminderSent());
            pstmt.setInt(7, dose.getId());

            return pstmt.executeUpdate() > 0;
        }
    }

    // Maintenance operations
    public void clearAllData() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("DELETE FROM doses");
            stmt.executeUpdate("DELETE FROM medicines");
        }
    }

    public java.nio.file.Path backupDatabase() throws java.io.IOException {
        java.nio.file.Path db = java.nio.file.Paths.get("medicine_reminder.db");
        java.nio.file.Path backups = java.nio.file.Paths.get("backups");
        java.nio.file.Files.createDirectories(backups);
        String ts = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        java.nio.file.Path dest = backups.resolve("medicine_reminder-" + ts + ".db");
        java.nio.file.Files.copy(db, dest, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        return dest;
    }

    public java.nio.file.Path restoreLatestBackup() throws java.io.IOException {
        java.nio.file.Path backups = java.nio.file.Paths.get("backups");
        if (!java.nio.file.Files.exists(backups)) return null;
        try (java.util.stream.Stream<java.nio.file.Path> stream = java.nio.file.Files.list(backups)) {
            java.util.Optional<java.nio.file.Path> latest = stream
                    .filter(p -> p.getFileName().toString().startsWith("medicine_reminder-") && p.getFileName().toString().endsWith(".db"))
                    .max(java.util.Comparator.comparingLong(p -> p.toFile().lastModified()));
            if (latest.isPresent()) {
                java.nio.file.Files.copy(latest.get(), java.nio.file.Paths.get("medicine_reminder.db"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                return latest.get();
            }
        }
        return null;
    }

    // Dose generation utilities
    public void generateDosesForDate(int medicineId, List<java.time.LocalTime> schedule, java.time.LocalDate date) throws SQLException {
        if (schedule == null || schedule.isEmpty()) return;
        for (java.time.LocalTime time : schedule) {
            java.time.LocalDateTime dt = java.time.LocalDateTime.of(date, time);
            ensureDoseExists(medicineId, dt);
        }
    }

    public void ensureDoseExists(int medicineId, java.time.LocalDateTime scheduled) throws SQLException {
        String checkSql = "SELECT id FROM doses WHERE medicine_id=? AND scheduled_time=?";
        try (PreparedStatement ps = connection.prepareStatement(checkSql)) {
            ps.setInt(1, medicineId);
            ps.setString(2, scheduled.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return;
            }
        }
        Dose dose = new Dose();
        dose.setMedicineId(medicineId);
        dose.setScheduledTime(scheduled);
        dose.setStatus(Dose.DoseStatus.SCHEDULED);
        addDose(dose);
    }

    public int markOverdueDosesAsMissed() throws SQLException {
        String sql = "UPDATE doses SET status='MISSED' WHERE status='SCHEDULED' AND scheduled_time < ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, java.time.LocalDateTime.now().toString());
            return ps.executeUpdate();
        }
    }

    public List<Dose> getUpcomingDoses() throws SQLException {
        List<Dose> doses = new ArrayList<>();
        String sql = """
            SELECT d.*, m.name as medicine_name 
            FROM doses d 
            JOIN medicines m ON d.medicine_id = m.id 
            WHERE d.status = 'SCHEDULED' AND d.scheduled_time > ? 
            ORDER BY d.scheduled_time
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, LocalDateTime.now().toString());
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Dose dose = new Dose();
                    dose.setId(rs.getInt("id"));
                    dose.setMedicineId(rs.getInt("medicine_id"));
                    dose.setScheduledTime(LocalDateTime.parse(rs.getString("scheduled_time")));
                    dose.setStatus(Dose.DoseStatus.valueOf(rs.getString("status")));
                    dose.setNotes(rs.getString("notes"));
                    dose.setReminderSent(rs.getBoolean("reminder_sent"));
                    
                    doses.add(dose);
                }
            }
        }
        return doses;
    }

    // Helper methods for schedule conversion
    private String scheduleToString(List<LocalTime> schedule) {
        if (schedule == null || schedule.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (LocalTime time : schedule) {
            if (sb.length() > 0) sb.append(",");
            sb.append(time.toString());
        }
        return sb.toString();
    }

    private List<LocalTime> stringToSchedule(String scheduleStr) {
        List<LocalTime> schedule = new ArrayList<>();
        if (scheduleStr == null || scheduleStr.trim().isEmpty()) return schedule;
        
        String[] times = scheduleStr.split(",");
        for (String time : times) {
            try {
                schedule.add(LocalTime.parse(time.trim()));
            } catch (Exception e) {
                LOGGER.warning("Failed to parse time: " + time);
            }
        }
        return schedule;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            LOGGER.severe("Error closing database connection: " + e.getMessage());
        }
    }
}

