package com.medicinereminder.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a single dose of medicine
 */
public class Dose {
    private int id;
    private int medicineId;
    private LocalDateTime scheduledTime;
    private LocalDateTime takenTime;
    private DoseStatus status;
    private String notes;
    private boolean reminderSent;

    public enum DoseStatus {
        SCHEDULED,
        TAKEN,
        MISSED,
        SKIPPED
    }

    // Constructors
    public Dose() {
        this.status = DoseStatus.SCHEDULED;
        this.reminderSent = false;
    }

    public Dose(int medicineId, LocalDateTime scheduledTime) {
        this.medicineId = medicineId;
        this.scheduledTime = scheduledTime;
        this.status = DoseStatus.SCHEDULED;
        this.reminderSent = false;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }

    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; }

    public LocalDateTime getTakenTime() { return takenTime; }
    public void setTakenTime(LocalDateTime takenTime) { this.takenTime = takenTime; }

    public DoseStatus getStatus() { return status; }
    public void setStatus(DoseStatus status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isReminderSent() { return reminderSent; }
    public void setReminderSent(boolean reminderSent) { this.reminderSent = reminderSent; }

    // Helper methods
    public void markAsTaken() {
        this.status = DoseStatus.TAKEN;
        this.takenTime = LocalDateTime.now();
    }

    public void markAsMissed() {
        this.status = DoseStatus.MISSED;
    }

    public void markAsSkipped() {
        this.status = DoseStatus.SKIPPED;
    }

    public boolean isOverdue() {
        return status == DoseStatus.SCHEDULED && 
               LocalDateTime.now().isAfter(scheduledTime.plusMinutes(30));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Dose dose = (Dose) o;
        return id == dose.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Dose{" +
                "id=" + id +
                ", medicineId=" + medicineId +
                ", scheduledTime=" + scheduledTime +
                ", status=" + status +
                ", takenTime=" + takenTime +
                '}';
    }
}

