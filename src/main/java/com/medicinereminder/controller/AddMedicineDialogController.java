package com.medicinereminder.controller;

import com.medicinereminder.database.DatabaseManager;
import com.medicinereminder.model.Medicine;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Controller for the Add Medicine Dialog
 */
public class AddMedicineDialogController {
    private static final Logger LOGGER = Logger.getLogger(AddMedicineDialogController.class.getName());
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    // FXML Elements
    @FXML private TextField nameField;
    @FXML private TextArea descriptionField;
    @FXML private TextField dosageField;
    @FXML private ComboBox<String> frequencyComboBox;
    @FXML private CheckBox morningCheckBox;
    @FXML private TextField morningTimeField;
    @FXML private CheckBox afternoonCheckBox;
    @FXML private TextField afternoonTimeField;
    @FXML private CheckBox eveningCheckBox;
    @FXML private TextField eveningTimeField;
    @FXML private CheckBox nightCheckBox;
    @FXML private TextField nightTimeField;
    @FXML private TextArea instructionsField;
    @FXML private TextField doctorField;
    @FXML private TextField pharmacyField;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        setupFrequencyComboBox();
        setupTimeFields();
        setupValidation();
    }

    private void setupFrequencyComboBox() {
        List<String> frequencies = List.of(
            "Once daily",
            "Twice daily", 
            "Three times daily",
            "Four times daily",
            "Every 6 hours",
            "Every 8 hours",
            "Every 12 hours",
            "As needed",
            "Custom"
        );
        frequencyComboBox.setItems(FXCollections.observableArrayList(frequencies));
        frequencyComboBox.getSelectionModel().selectFirst();
    }

    private void setupTimeFields() {
        // Set default times
        morningTimeField.setText("08:00");
        afternoonTimeField.setText("14:00");
        eveningTimeField.setText("18:00");
        nightTimeField.setText("22:00");
        
        // Set default selections based on frequency
        frequencyComboBox.setOnAction(e -> {
            String selected = frequencyComboBox.getValue();
            switch (selected) {
                case "Once daily":
                    morningCheckBox.setSelected(true);
                    afternoonCheckBox.setSelected(false);
                    eveningCheckBox.setSelected(false);
                    nightCheckBox.setSelected(false);
                    break;
                case "Twice daily":
                    morningCheckBox.setSelected(true);
                    afternoonCheckBox.setSelected(false);
                    eveningCheckBox.setSelected(true);
                    nightCheckBox.setSelected(false);
                    break;
                case "Three times daily":
                    morningCheckBox.setSelected(true);
                    afternoonCheckBox.setSelected(true);
                    eveningCheckBox.setSelected(true);
                    nightCheckBox.setSelected(false);
                    break;
                case "Four times daily":
                    morningCheckBox.setSelected(true);
                    afternoonCheckBox.setSelected(true);
                    eveningCheckBox.setSelected(true);
                    nightCheckBox.setSelected(true);
                    break;
            }
        });
        
        // Trigger initial selection
        frequencyComboBox.getOnAction().handle(null);
    }

    private void setupValidation() {
        // Add validation listeners
        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.trim().isEmpty()) {
                nameField.setStyle("-fx-border-color: red;");
            } else {
                nameField.setStyle("");
            }
        });
        
        dosageField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.trim().isEmpty()) {
                dosageField.setStyle("-fx-border-color: red;");
            } else {
                dosageField.setStyle("");
            }
        });
    }

    @FXML
    private void handleAddMedicine() {
        if (!validateInput()) {
            return;
        }

        try {
            Medicine medicine = createMedicineFromInput();
            int medicineId = dbManager.addMedicine(medicine);
            
            if (medicineId > 0) {
                LOGGER.info("Medicine added successfully with ID: " + medicineId);
                // Generate doses for today (and optionally tomorrow) so UI shows entries
                java.time.LocalDate today = java.time.LocalDate.now();
                dbManager.generateDosesForDate(medicineId, medicine.getSchedule(), today);
                dbManager.generateDosesForDate(medicineId, medicine.getSchedule(), today.plusDays(1));
                showSuccessMessage("Medicine added successfully!");
                closeDialog();
            } else {
                showError("Failed to add medicine to database.");
            }
            
        } catch (SQLException e) {
            LOGGER.severe("Database error while adding medicine: " + e.getMessage());
            showError("Database error: " + e.getMessage());
        } catch (Exception e) {
            LOGGER.severe("Error creating medicine: " + e.getMessage());
            showError("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    private boolean validateInput() {
        // Clear previous error
        hideError();
        
        // Validate required fields
        if (nameField.getText() == null || nameField.getText().trim().isEmpty()) {
            showError("Medicine name is required.");
            return false;
        }
        
        if (dosageField.getText() == null || dosageField.getText().trim().isEmpty()) {
            showError("Dosage is required.");
            return false;
        }
        
        // Validate that at least one time is selected
        if (!morningCheckBox.isSelected() && !afternoonCheckBox.isSelected() && 
            !eveningCheckBox.isSelected() && !nightCheckBox.isSelected()) {
            showError("Please select at least one time for medication.");
            return false;
        }
        
        // Validate time formats
        if (!validateTimeField(morningCheckBox, morningTimeField) ||
            !validateTimeField(afternoonCheckBox, afternoonTimeField) ||
            !validateTimeField(eveningCheckBox, eveningTimeField) ||
            !validateTimeField(nightCheckBox, nightTimeField)) {
            return false;
        }
        
        return true;
    }

    private boolean validateTimeField(CheckBox checkBox, TextField timeField) {
        if (checkBox.isSelected()) {
            try {
                LocalTime.parse(timeField.getText(), DateTimeFormatter.ofPattern("HH:mm"));
            } catch (DateTimeParseException e) {
                showError("Invalid time format for " + checkBox.getText() + ". Use HH:MM format (e.g., 08:00).");
                return false;
            }
        }
        return true;
    }

    private Medicine createMedicineFromInput() {
        Medicine medicine = new Medicine();
        
        medicine.setName(nameField.getText().trim());
        medicine.setDescription(descriptionField.getText() != null ? descriptionField.getText().trim() : "");
        medicine.setDosage(dosageField.getText().trim());
        medicine.setFrequency(frequencyComboBox.getValue());
        medicine.setInstructions(instructionsField.getText() != null ? instructionsField.getText().trim() : "");
        medicine.setDoctorName(doctorField.getText() != null ? doctorField.getText().trim() : "");
        medicine.setPharmacyInfo(pharmacyField.getText() != null ? pharmacyField.getText().trim() : "");
        medicine.setActive(true);
        
        // Create schedule from selected times
        List<LocalTime> schedule = new ArrayList<>();
        if (morningCheckBox.isSelected()) {
            schedule.add(LocalTime.parse(morningTimeField.getText(), DateTimeFormatter.ofPattern("HH:mm")));
        }
        if (afternoonCheckBox.isSelected()) {
            schedule.add(LocalTime.parse(afternoonTimeField.getText(), DateTimeFormatter.ofPattern("HH:mm")));
        }
        if (eveningCheckBox.isSelected()) {
            schedule.add(LocalTime.parse(eveningTimeField.getText(), DateTimeFormatter.ofPattern("HH:mm")));
        }
        if (nightCheckBox.isSelected()) {
            schedule.add(LocalTime.parse(nightTimeField.getText(), DateTimeFormatter.ofPattern("HH:mm")));
        }
        
        // Sort schedule by time
        schedule.sort(LocalTime::compareTo);
        medicine.setSchedule(schedule);
        
        return medicine;
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
    }

    private void hideError() {
        errorLabel.setVisible(false);
    }

    private void showSuccessMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void closeDialog() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }
}

