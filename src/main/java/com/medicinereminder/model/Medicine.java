package com.medicinereminder.model;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

/**
 * Represents a medicine with its properties and schedule
 */
public class Medicine {
    private int id;
    private String name;
    private String description;
    private String dosage;
    private String frequency; // daily, twice daily, etc.
    private List<LocalTime> schedule; // times to take medicine
    private String instructions;
    private boolean isActive;
    private LocalTime startDate;
    private LocalTime endDate;
    private String doctorName;
    private String pharmacyInfo;

    // Constructors
    public Medicine() {}

    public Medicine(String name, String dosage, String frequency, List<LocalTime> schedule) {
        this.name = name;
        this.dosage = dosage;
        this.frequency = frequency;
        this.schedule = schedule;
        this.isActive = true;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }

    public List<LocalTime> getSchedule() { return schedule; }
    public void setSchedule(List<LocalTime> schedule) { this.schedule = schedule; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public LocalTime getStartDate() { return startDate; }
    public void setStartDate(LocalTime startDate) { this.startDate = startDate; }

    public LocalTime getEndDate() { return endDate; }
    public void setEndDate(LocalTime endDate) { this.endDate = endDate; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getPharmacyInfo() { return pharmacyInfo; }
    public void setPharmacyInfo(String pharmacyInfo) { this.pharmacyInfo = pharmacyInfo; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Medicine medicine = (Medicine) o;
        return id == medicine.id && Objects.equals(name, medicine.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return "Medicine{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", dosage='" + dosage + '\'' +
                ", frequency='" + frequency + '\'' +
                ", schedule=" + schedule +
                ", isActive=" + isActive +
                '}';
    }
}

