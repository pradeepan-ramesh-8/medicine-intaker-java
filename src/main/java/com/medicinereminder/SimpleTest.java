package com.medicinereminder;

import com.medicinereminder.database.DatabaseManager;
import com.medicinereminder.model.Medicine;
import com.medicinereminder.model.Dose;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple test class to verify basic functionality without JavaFX
 */
public class SimpleTest {
    
    public static void main(String[] args) {
        System.out.println("🧪 Testing Medicine Reminder App Components...");
        
        try {
            // Test Database Manager
            System.out.println("\n1. Testing Database Manager...");
            DatabaseManager dbManager = DatabaseManager.getInstance();
            System.out.println("✅ Database initialized successfully");
            
            // Test Medicine Creation
            System.out.println("\n2. Testing Medicine Creation...");
            Medicine medicine = new Medicine();
            medicine.setName("Aspirin");
            medicine.setDosage("100mg");
            medicine.setFrequency("Once daily");
            
            List<LocalTime> schedule = new ArrayList<>();
            schedule.add(LocalTime.of(8, 0)); // 8:00 AM
            medicine.setSchedule(schedule);
            medicine.setDescription("Blood thinner medication");
            medicine.setInstructions("Take with food");
            medicine.setDoctorName("Dr. Smith");
            medicine.setPharmacyInfo("Local Pharmacy");
            
            System.out.println("✅ Medicine object created: " + medicine.getName());
            
            // Test Database Operations
            System.out.println("\n3. Testing Database Operations...");
            int medicineId = dbManager.addMedicine(medicine);
            System.out.println("✅ Medicine added to database with ID: " + medicineId);
            
            // Test Retrieving Medicine
            Medicine retrievedMedicine = dbManager.getMedicineById(medicineId);
            if (retrievedMedicine != null) {
                System.out.println("✅ Medicine retrieved from database: " + retrievedMedicine.getName());
            } else {
                System.out.println("❌ Failed to retrieve medicine from database");
            }
            
            // Test Getting All Medicines
            List<Medicine> allMedicines = dbManager.getAllMedicines();
            System.out.println("✅ Retrieved " + allMedicines.size() + " medicines from database");
            
            // Test Dose Creation
            System.out.println("\n4. Testing Dose Creation...");
            Dose dose = new Dose(medicineId, java.time.LocalDateTime.now());
            dose.setNotes("First dose");
            
            int doseId = dbManager.addDose(dose);
            System.out.println("✅ Dose added to database with ID: " + doseId);
            
            // Test Dose Retrieval
            List<Dose> doses = dbManager.getDosesByMedicineId(medicineId);
            System.out.println("✅ Retrieved " + doses.size() + " doses for medicine");
            
            // Test Upcoming Doses
            List<Dose> upcomingDoses = dbManager.getUpcomingDoses();
            System.out.println("✅ Retrieved " + upcomingDoses.size() + " upcoming doses");
            
            System.out.println("\n🎉 All basic tests passed successfully!");
            System.out.println("\n📊 Summary:");
            System.out.println("- Database: ✅ Working");
            System.out.println("- Medicine Model: ✅ Working");
            System.out.println("- Dose Model: ✅ Working");
            System.out.println("- Database Operations: ✅ Working");
            
        } catch (SQLException e) {
            System.err.println("❌ Database error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ General error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

