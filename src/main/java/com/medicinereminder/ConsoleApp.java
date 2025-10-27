package com.medicinereminder;

import com.medicinereminder.database.DatabaseManager;
import com.medicinereminder.model.Dose;
import com.medicinereminder.model.Medicine;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

/**
 * Console-based version of the Medicine Reminder App
 * Demonstrates all core functionality without JavaFX
 */
public class ConsoleApp {
    private static final Logger LOGGER = Logger.getLogger(ConsoleApp.class.getName());
    private static final DatabaseManager dbManager = DatabaseManager.getInstance();
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        System.out.println("💊 Welcome to Medicine Reminder & Tracker Console App!");
        System.out.println("=====================================================\n");
        
        showMainMenu();
    }

    private static void showMainMenu() {
        while (true) {
            System.out.println("\n📋 MAIN MENU");
            System.out.println("1. Add New Medicine");
            System.out.println("2. View All Medicines");
            System.out.println("3. Add Dose");
            System.out.println("4. View Today's Schedule");
            System.out.println("5. Mark Dose as Taken");
            System.out.println("6. Generate Report");
            System.out.println("7. Exit");
            System.out.print("\nSelect an option (1-7): ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    addNewMedicine();
                    break;
                case "2":
                    viewAllMedicines();
                    break;
                case "3":
                    addDose();
                    break;
                case "4":
                    viewTodaySchedule();
                    break;
                case "5":
                    markDoseAsTaken();
                    break;
                case "6":
                    generateReport();
                    break;
                case "7":
                    System.out.println("\n👋 Thank you for using Medicine Reminder App!");
                    System.exit(0);
                default:
                    System.out.println("❌ Invalid option. Please try again.");
            }
        }
    }

    private static void addNewMedicine() {
        System.out.println("\n💊 ADD NEW MEDICINE");
        System.out.println("===================");
        
        try {
            Medicine medicine = new Medicine();
            
            System.out.print("Medicine Name: ");
            medicine.setName(scanner.nextLine().trim());
            
            System.out.print("Description (optional): ");
            medicine.setDescription(scanner.nextLine().trim());
            
            System.out.print("Dosage (e.g., 100mg, 1 tablet): ");
            medicine.setDosage(scanner.nextLine().trim());
            
            System.out.print("Frequency (e.g., Once daily, Twice daily): ");
            medicine.setFrequency(scanner.nextLine().trim());
            
            System.out.println("\nSchedule Setup:");
            List<LocalTime> schedule = new ArrayList<>();
            
            System.out.print("Morning time (HH:MM) or press Enter to skip: ");
            String morningTime = scanner.nextLine().trim();
            if (!morningTime.isEmpty()) {
                schedule.add(LocalTime.parse(morningTime, timeFormatter));
            }
            
            System.out.print("Afternoon time (HH:MM) or press Enter to skip: ");
            String afternoonTime = scanner.nextLine().trim();
            if (!afternoonTime.isEmpty()) {
                schedule.add(LocalTime.parse(afternoonTime, timeFormatter));
            }
            
            System.out.print("Evening time (HH:MM) or press Enter to skip: ");
            String eveningTime = scanner.nextLine().trim();
            if (!eveningTime.isEmpty()) {
                schedule.add(LocalTime.parse(eveningTime, timeFormatter));
            }
            
            System.out.print("Night time (HH:MM) or press Enter to skip: ");
            String nightTime = scanner.nextLine().trim();
            if (!nightTime.isEmpty()) {
                schedule.add(LocalTime.parse(nightTime, timeFormatter));
            }
            
            if (schedule.isEmpty()) {
                System.out.println("❌ At least one time must be specified!");
                return;
            }
            
            medicine.setSchedule(schedule);
            
            System.out.print("Special Instructions (optional): ");
            medicine.setInstructions(scanner.nextLine().trim());
            
            System.out.print("Doctor Name (optional): ");
            medicine.setDoctorName(scanner.nextLine().trim());
            
            System.out.print("Pharmacy Info (optional): ");
            medicine.setPharmacyInfo(scanner.nextLine().trim());
            
            medicine.setActive(true);
            
            int medicineId = dbManager.addMedicine(medicine);
            System.out.println("✅ Medicine added successfully with ID: " + medicineId);
            
        } catch (Exception e) {
            System.out.println("❌ Error adding medicine: " + e.getMessage());
        }
    }

    private static void viewAllMedicines() {
        System.out.println("\n📋 ALL MEDICINES");
        System.out.println("================");
        
        try {
            List<Medicine> medicines = dbManager.getAllMedicines();
            
            if (medicines.isEmpty()) {
                System.out.println("No medicines found.");
                return;
            }
            
            for (Medicine medicine : medicines) {
                System.out.println("\nID: " + medicine.getId());
                System.out.println("Name: " + medicine.getName());
                System.out.println("Dosage: " + medicine.getDosage());
                System.out.println("Frequency: " + medicine.getFrequency());
                System.out.println("Schedule: " + formatSchedule(medicine.getSchedule()));
                System.out.println("Status: " + (medicine.isActive() ? "Active" : "Inactive"));
                if (medicine.getDoctorName() != null && !medicine.getDoctorName().isEmpty()) {
                    System.out.println("Doctor: " + medicine.getDoctorName());
                }
                System.out.println("---");
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error retrieving medicines: " + e.getMessage());
        }
    }

    private static void addDose() {
        System.out.println("\n💊 ADD DOSE");
        System.out.println("===========");
        
        try {
            // Show available medicines
            List<Medicine> medicines = dbManager.getAllMedicines();
            if (medicines.isEmpty()) {
                System.out.println("❌ No medicines available. Please add a medicine first.");
                return;
            }
            
            System.out.println("Available Medicines:");
            for (Medicine medicine : medicines) {
                System.out.println(medicine.getId() + ". " + medicine.getName());
            }
            
            System.out.print("\nSelect Medicine ID: ");
            int medicineId = Integer.parseInt(scanner.nextLine().trim());
            
            Medicine selectedMedicine = dbManager.getMedicineById(medicineId);
            if (selectedMedicine == null) {
                System.out.println("❌ Invalid Medicine ID!");
                return;
            }
            
            System.out.print("Scheduled Date (yyyy-MM-dd) or press Enter for today: ");
            String dateStr = scanner.nextLine().trim();
            LocalDate date = dateStr.isEmpty() ? LocalDate.now() : LocalDate.parse(dateStr);
            
            System.out.print("Scheduled Time (HH:MM): ");
            String timeStr = scanner.nextLine().trim();
            LocalTime time = LocalTime.parse(timeStr, timeFormatter);
            
            LocalDateTime scheduledTime = LocalDateTime.of(date, time);
            
            Dose dose = new Dose(medicineId, scheduledTime);
            
            System.out.print("Notes (optional): ");
            dose.setNotes(scanner.nextLine().trim());
            
            int doseId = dbManager.addDose(dose);
            System.out.println("✅ Dose added successfully with ID: " + doseId);
            
        } catch (Exception e) {
            System.out.println("❌ Error adding dose: " + e.getMessage());
        }
    }

    private static void viewTodaySchedule() {
        System.out.println("\n📅 TODAY'S SCHEDULE");
        System.out.println("===================");
        
        try {
            LocalDate today = LocalDate.now();
            List<Medicine> medicines = dbManager.getAllMedicines();
            
            if (medicines.isEmpty()) {
                System.out.println("No medicines scheduled for today.");
                return;
            }
            
            boolean hasSchedule = false;
            for (Medicine medicine : medicines) {
                if (medicine.isActive()) {
                    List<Dose> doses = dbManager.getDosesByMedicineId(medicine.getId());
                    List<Dose> todayDoses = new ArrayList<>();
                    
                    for (Dose dose : doses) {
                        if (dose.getScheduledTime().toLocalDate().equals(today)) {
                            todayDoses.add(dose);
                        }
                    }
                    
                    if (!todayDoses.isEmpty()) {
                        hasSchedule = true;
                        System.out.println("\n💊 " + medicine.getName() + " (" + medicine.getDosage() + ")");
                        for (Dose dose : todayDoses) {
                            String status = dose.getStatus().toString();
                            String time = dose.getScheduledTime().format(timeFormatter);
                            System.out.println("  " + time + " - " + status);
                        }
                    }
                }
            }
            
            if (!hasSchedule) {
                System.out.println("No medicines scheduled for today.");
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error retrieving schedule: " + e.getMessage());
        }
    }

    private static void markDoseAsTaken() {
        System.out.println("\n✅ MARK DOSE AS TAKEN");
        System.out.println("=====================");
        
        try {
            LocalDate today = LocalDate.now();
            List<Medicine> medicines = dbManager.getAllMedicines();
            
            if (medicines.isEmpty()) {
                System.out.println("❌ No medicines available.");
                return;
            }
            
            System.out.println("Today's Doses:");
            List<Dose> availableDoses = new ArrayList<>();
            
            for (Medicine medicine : medicines) {
                if (medicine.isActive()) {
                    List<Dose> doses = dbManager.getDosesByMedicineId(medicine.getId());
                    for (Dose dose : doses) {
                        if (dose.getScheduledTime().toLocalDate().equals(today) && 
                            dose.getStatus() == Dose.DoseStatus.SCHEDULED) {
                            availableDoses.add(dose);
                            System.out.println(dose.getId() + ". " + medicine.getName() + 
                                             " at " + dose.getScheduledTime().format(timeFormatter));
                        }
                    }
                }
            }
            
            if (availableDoses.isEmpty()) {
                System.out.println("No scheduled doses available to mark as taken.");
                return;
            }
            
            System.out.print("\nSelect Dose ID to mark as taken: ");
            int doseId = Integer.parseInt(scanner.nextLine().trim());
            
            Dose selectedDose = null;
            for (Dose dose : availableDoses) {
                if (dose.getId() == doseId) {
                    selectedDose = dose;
                    break;
                }
            }
            
            if (selectedDose == null) {
                System.out.println("❌ Invalid Dose ID!");
                return;
            }
            
            selectedDose.markAsTaken();
            dbManager.updateDose(selectedDose);
            System.out.println("✅ Dose marked as taken successfully!");
            
        } catch (Exception e) {
            System.out.println("❌ Error marking dose as taken: " + e.getMessage());
        }
    }

    private static void generateReport() {
        System.out.println("\n📊 MEDICINE COMPLIANCE REPORT");
        System.out.println("=============================");
        
        try {
            List<Medicine> medicines = dbManager.getAllMedicines();
            
            if (medicines.isEmpty()) {
                System.out.println("No medicines found for report generation.");
                return;
            }
            
            System.out.println("Report Generated: " + LocalDateTime.now().format(dateTimeFormatter));
            System.out.println("Total Active Medicines: " + medicines.size());
            System.out.println("\n" + "=".repeat(60));
            
            for (Medicine medicine : medicines) {
                System.out.println("\n💊 " + medicine.getName());
                System.out.println("   Dosage: " + medicine.getDosage());
                System.out.println("   Frequency: " + medicine.getFrequency());
                System.out.println("   Schedule: " + formatSchedule(medicine.getSchedule()));
                
                List<Dose> doses = dbManager.getDosesByMedicineId(medicine.getId());
                long takenCount = doses.stream().filter(d -> d.getStatus() == Dose.DoseStatus.TAKEN).count();
                long missedCount = doses.stream().filter(d -> d.getStatus() == Dose.DoseStatus.MISSED).count();
                long scheduledCount = doses.stream().filter(d -> d.getStatus() == Dose.DoseStatus.SCHEDULED).count();
                
                System.out.println("   Doses Taken: " + takenCount);
                System.out.println("   Doses Missed: " + missedCount);
                System.out.println("   Doses Scheduled: " + scheduledCount);
                
                if (!doses.isEmpty()) {
                    double complianceRate = (double) takenCount / doses.size() * 100;
                    System.out.println("   Compliance Rate: " + String.format("%.1f%%", complianceRate));
                }
                
                System.out.println("   " + "-".repeat(40));
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error generating report: " + e.getMessage());
        }
    }

    private static String formatSchedule(List<LocalTime> schedule) {
        if (schedule == null || schedule.isEmpty()) return "No schedule";
        StringBuilder sb = new StringBuilder();
        for (LocalTime time : schedule) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(time.format(timeFormatter));
        }
        return sb.toString();
    }
}

