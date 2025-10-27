package com.medicinereminder.controller;

import com.medicinereminder.database.DatabaseManager;
import com.medicinereminder.model.Dose;
import com.medicinereminder.model.Medicine;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Logger;

/**
 * Controller for the main window of the Medicine Reminder App
 */
public class MainWindowController {
    private static final Logger LOGGER = Logger.getLogger(MainWindowController.class.getName());
    private final DatabaseManager dbManager = DatabaseManager.getInstance();
    private final ObservableList<Medicine> medicinesList = FXCollections.observableArrayList();
    private final ObservableList<String> recentActivityItems = FXCollections.observableArrayList();

    // FXML Elements
    @FXML private Label activeMedicinesLabel;
    @FXML private Label todayDosesLabel;
    @FXML private Label missedDosesLabel;
    @FXML private ListView<String> recentActivityList;
    @FXML private TableView<Medicine> medicinesTable;
    @FXML private TableColumn<Medicine, String> nameColumn;
    @FXML private TableColumn<Medicine, String> dosageColumn;
    @FXML private TableColumn<Medicine, String> frequencyColumn;
    @FXML private TableColumn<Medicine, String> scheduleColumn;
    @FXML private TableColumn<Medicine, String> statusColumn;
    @FXML private TableColumn<Medicine, Void> actionsColumn;
    @FXML private VBox todayScheduleContainer;
    @FXML private VBox upcomingDosesContainer;
    @FXML private TextArea reportTextArea;
    @FXML private CheckBox enableNotificationsCheckBox;
    @FXML private CheckBox soundNotificationsCheckBox;
    @FXML private Spinner<Integer> reminderAdvanceSpinner;
    @FXML private ComboBox<String> dashboardStyleCombo;
    @FXML private StackPane dashboardHost;
    @FXML private TabPane mainTabPane;

    @FXML
    public void initialize() {
        setupTableColumns();
        setupSpinner();
        loadInitialData();
        setupRefreshTimer();
        // bind recent activity data to list view
        if (recentActivityList != null) {
            recentActivityList.setItems(recentActivityItems);
        }
        setupDashboardSwitcher();
        // Refresh schedule when user switches to the Schedule tab
        if (mainTabPane != null) {
            mainTabPane.getSelectionModel().selectedIndexProperty().addListener((obs, o, n) -> {
                if (n != null && n.intValue() == 2) {
                    refreshSchedule();
                }
            });
        }
    }

    private void setupTableColumns() {
        // Configure table columns
        nameColumn.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        dosageColumn.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getDosage()));
        frequencyColumn.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getFrequency()));
        scheduleColumn.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(formatSchedule(data.getValue().getSchedule())));
        statusColumn.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().isActive() ? "Active" : "Inactive"));

        // Setup actions column
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox buttonBox = new HBox(5, editBtn, deleteBtn);

            {
                editBtn.setOnAction(e -> {
                    Medicine medicine = getTableView().getItems().get(getIndex());
                    showEditMedicineDialog(medicine);
                });
                deleteBtn.setOnAction(e -> {
                    Medicine medicine = getTableView().getItems().get(getIndex());
                    deleteMedicine(medicine);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttonBox);
                }
            }
        });

        medicinesTable.setItems(medicinesList);
        medicinesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void setupSpinner() {
        SpinnerValueFactory<Integer> valueFactory = 
            new SpinnerValueFactory.IntegerSpinnerValueFactory(5, 60, 15);
        reminderAdvanceSpinner.setValueFactory(valueFactory);
    }

    private void setupDashboardSwitcher() {
        if (dashboardStyleCombo != null) {
            dashboardStyleCombo.getItems().setAll("Zen Garden", "Minimal Cards");
            dashboardStyleCombo.getSelectionModel().select("Minimal Cards");
            dashboardStyleCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
                loadDashboard(newV);
            });
        }
        loadDashboard("Minimal Cards");
    }

    private void loadDashboard(String style) {
        if (dashboardHost == null) return;
        try {
            Parent view;
            if ("Minimal Cards".equals(style)) {
                view = FXMLLoader.load(getClass().getResource("/fxml/MinimalDashboardView.fxml"));
                // Wire buttons to controller actions
                Button addBtn = (Button) view.lookup("#addBtn");
                Button scheduleBtn = (Button) view.lookup("#scheduleBtn");
                Button reportBtn = (Button) view.lookup("#reportBtn");
                if (addBtn != null) addBtn.setOnAction(e -> showAddMedicineDialog());
                if (scheduleBtn != null) {
                    scheduleBtn.setOnAction(e -> {
                        if (mainTabPane != null) mainTabPane.getSelectionModel().select(2);
                    });
                }
                if (reportBtn != null) reportBtn.setOnAction(e -> generateWeeklyReport());
            } else {
                view = FXMLLoader.load(getClass().getResource("/fxml/GardenView.fxml"));
            }
            dashboardHost.getChildren().setAll(view);
        } catch (IOException e) {
            LOGGER.severe("Error loading dashboard: " + e.getMessage());
        }
    }

    private void loadInitialData() {
        refreshDashboard();
        refreshMedicinesTable();
        refreshSchedule();
    }

    private void setupRefreshTimer() {
        // Refresh data every minute
        javafx.animation.Timeline timeline = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(
                javafx.util.Duration.minutes(1),
                event -> Platform.runLater(this::refreshDashboard)
            )
        );
        timeline.setCycleCount(javafx.animation.Timeline.INDEFINITE);
        timeline.play();
    }

    private void refreshDashboard() {
        try {
            // Mark overdue scheduled doses as missed to keep counts accurate
            dbManager.markOverdueDosesAsMissed();
            List<Medicine> medicines = dbManager.getAllMedicines();
            int activeCount = (int) medicines.stream().filter(Medicine::isActive).count();
            
            // Count today's doses
            int todayCount = 0;
            int missedCount = 0;
            LocalDate today = LocalDate.now();
            
            for (Medicine medicine : medicines) {
                if (medicine.isActive()) {
                    List<Dose> doses = dbManager.getDosesByMedicineId(medicine.getId());
                    for (Dose dose : doses) {
                        if (dose.getScheduledTime().toLocalDate().equals(today)) {
                            todayCount++;
                            if (dose.getStatus() == Dose.DoseStatus.MISSED) {
                                missedCount++;
                            }
                        }
                    }
                }
            }

            // Update UI on JavaFX thread
            final int todayCountFinal = todayCount;
            final int missedCountFinal = missedCount;
            Platform.runLater(() -> {
                activeMedicinesLabel.setText(String.valueOf(activeCount));
                todayDosesLabel.setText(String.valueOf(todayCountFinal));
                missedDosesLabel.setText(String.valueOf(missedCountFinal));
            });

        } catch (SQLException e) {
            LOGGER.severe("Error refreshing dashboard: " + e.getMessage());
        }
    }

    private void refreshMedicinesTable() {
        try {
            List<Medicine> medicines = dbManager.getAllMedicines();
            medicinesList.clear();
            medicinesList.addAll(medicines);
        } catch (SQLException e) {
            LOGGER.severe("Error refreshing medicines table: " + e.getMessage());
        }
    }

    private void refreshSchedule() {
        try {
            // Clear existing content
            todayScheduleContainer.getChildren().clear();
            upcomingDosesContainer.getChildren().clear();

            // Load today's schedule
            List<Dose> todayDoses = getTodayDoses();
            for (Dose dose : todayDoses) {
                todayScheduleContainer.getChildren().add(createDoseCard(dose));
            }

            // Load upcoming doses
            List<Dose> upcomingDoses = dbManager.getUpcomingDoses();
            for (Dose dose : upcomingDoses) {
                upcomingDosesContainer.getChildren().add(createDoseCard(dose));
            }

        } catch (SQLException e) {
            LOGGER.severe("Error refreshing schedule: " + e.getMessage());
        }
    }

    private List<Dose> getTodayDoses() throws SQLException {
        List<Dose> today = new java.util.ArrayList<>();
        LocalDate todayDate = LocalDate.now();
        List<Medicine> medicines = dbManager.getAllMedicines();
        for (Medicine med : medicines) {
            for (Dose dose : dbManager.getDosesByMedicineId(med.getId())) {
                if (dose.getScheduledTime() != null
                        && dose.getScheduledTime().toLocalDate().equals(todayDate)
                        && dose.getStatus() == Dose.DoseStatus.SCHEDULED) {
                    today.add(dose);
                }
            }
        }
        if (today.isEmpty()) {
            // Generate at least one dose for today per medicine based on schedule
            for (Medicine med : medicines) {
                dbManager.generateDosesForDate(med.getId(), med.getSchedule(), todayDate);
            }
            // Re-read
            for (Medicine med : medicines) {
                for (Dose dose : dbManager.getDosesByMedicineId(med.getId())) {
                    if (dose.getScheduledTime() != null
                            && dose.getScheduledTime().toLocalDate().equals(todayDate)
                            && dose.getStatus() == Dose.DoseStatus.SCHEDULED) {
                        today.add(dose);
                    }
                }
            }
        }
        // Sort by time ascending
        today.sort(java.util.Comparator.comparing(Dose::getScheduledTime));
        return today;
    }

    private VBox createDoseCard(Dose dose) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color: white; -fx-padding: 10; -fx-border-color: #ecf0f1; -fx-border-radius: 5;");
        
        try {
            Medicine medicine = dbManager.getMedicineById(dose.getMedicineId());
            Label nameLabel = new Label(medicine.getName());
            nameLabel.setStyle("-fx-font-weight: bold;");
            
            Label timeLabel = new Label(dose.getScheduledTime().format(DateTimeFormatter.ofPattern("HH:mm")));
            Label statusLabel = new Label(dose.getStatus().toString());
            
            HBox actionsBox = new HBox(5);
            if (dose.getStatus() == Dose.DoseStatus.SCHEDULED) {
                Button takeBtn = new Button("Take Now");
                takeBtn.setOnAction(e -> markDoseAsTaken(dose));
                actionsBox.getChildren().add(takeBtn);
            }
            
            card.getChildren().addAll(nameLabel, timeLabel, statusLabel, actionsBox);
            
        } catch (SQLException e) {
            LOGGER.severe("Error creating dose card: " + e.getMessage());
        }
        
        return card;
    }

    private String formatSchedule(List<LocalTime> schedule) {
        if (schedule == null || schedule.isEmpty()) return "No schedule";
        StringBuilder sb = new StringBuilder();
        for (LocalTime time : schedule) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(time.format(DateTimeFormatter.ofPattern("HH:mm")));
        }
        return sb.toString();
    }

    // Action Methods
    @FXML
    private void showAddMedicineDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddMedicineDialog.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Add New Medicine");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.UTILITY);
            
            stage.showAndWait();
            
            // Refresh data after dialog closes
            refreshMedicinesTable();
            refreshDashboard();
            refreshSchedule();
            
        } catch (IOException e) {
            LOGGER.severe("Error showing add medicine dialog: " + e.getMessage());
        }
    }

    @FXML
    private void showMarkDoseDialog() {
        try {
            List<Dose> todayDoses = getTodayDoses();
            if (todayDoses.isEmpty()) {
                showAlert("Mark Dose", "No scheduled doses for today.");
                return;
            }
            // Prefer a dose that is due now or most recently due
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            Dose best = todayDoses.stream()
                    .min(java.util.Comparator.comparing(d -> java.time.Duration.between(d.getScheduledTime(), now).abs()))
                    .orElse(todayDoses.get(0));

            // If only one or the best is within 60 minutes window, mark directly
            boolean withinWindow = Math.abs(java.time.Duration.between(best.getScheduledTime(), now).toMinutes()) <= 60;
            if (todayDoses.size() == 1 || withinWindow) {
                try {
                    best.markAsTaken();
                    dbManager.updateDose(best);
                    refreshSchedule();
                    refreshDashboard();
                    showAlert("Taken", "Marked dose at " + best.getScheduledTime().toLocalTime() + " as taken.");
                    return;
                } catch (SQLException e) {
                    LOGGER.severe("Error marking dose as taken: " + e.getMessage());
                    showAlert("Error", "Failed to mark dose as taken: " + e.getMessage());
                    return;
                }
            }

            // Otherwise, let user pick
            ChoiceDialog<Dose> dialog = new ChoiceDialog<>(best, todayDoses);
            dialog.setTitle("Mark Dose Taken");
            dialog.setHeaderText("Select the dose you have taken");
            dialog.setContentText("Dose:");
            dialog.showAndWait().ifPresent(dose -> {
                try {
                    dose.markAsTaken();
                    dbManager.updateDose(dose);
                    refreshSchedule();
                    refreshDashboard();
                    showAlert("Taken", "Marked dose at " + dose.getScheduledTime().toLocalTime() + " as taken.");
                } catch (SQLException e) {
                    LOGGER.severe("Error marking dose as taken: " + e.getMessage());
                    showAlert("Error", "Failed to mark dose as taken: " + e.getMessage());
                }
            });
        } catch (SQLException e) {
            LOGGER.severe("Error loading doses: " + e.getMessage());
            showAlert("Error", "Failed to load doses: " + e.getMessage());
        }
    }

    @FXML
    private void showReports() {
        if (mainTabPane != null) {
            mainTabPane.getSelectionModel().select(3);
            generateWeeklyReport();
        }
    }

    @FXML
    private void generateWeeklyReport() {
        generateReport("Weekly");
    }

    @FXML
    private void generateMonthlyReport() {
        generateReport("Monthly");
    }

    @FXML
    private void exportToPDF() {
        try {
            String content = reportTextArea.getText();
            if (content == null || content.isBlank()) {
                generateReport("Weekly");
                content = reportTextArea.getText();
            }
            java.nio.file.Path out = java.nio.file.Paths.get("report-" + java.time.LocalDate.now() + ".txt");
            java.nio.file.Files.writeString(out, content);
            showAlert("Export", "Report saved to " + out.toAbsolutePath());
        } catch (Exception e) {
            showAlert("Export", "Failed to save report: " + e.getMessage());
        }
    }

    @FXML
    private void backupData() {
        try {
            java.nio.file.Path p = dbManager.backupDatabase();
            showAlert("Backup", "Backup saved: " + p.toAbsolutePath());
        } catch (Exception e) {
            showAlert("Backup", "Backup failed: " + e.getMessage());
        }
    }

    @FXML
    private void restoreData() {
        try {
            java.nio.file.Path src = dbManager.restoreLatestBackup();
            if (src == null) {
                showAlert("Restore", "No backups found.");
                return;
            }
            dbManager.reopenConnection();
            refreshMedicinesTable();
            refreshSchedule();
            refreshDashboard();
            showAlert("Restore", "Restored from: " + src.toAbsolutePath());
        } catch (Exception e) {
            showAlert("Restore", "Restore failed: " + e.getMessage());
        }
    }

    @FXML
    private void clearAllData() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Clear All Data");
        alert.setHeaderText("Are you sure?");
        alert.setContentText("This will permanently delete all medicine and dose data. This action cannot be undone.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    dbManager.clearAllData();
                    refreshMedicinesTable();
                    refreshSchedule();
                    refreshDashboard();
                    showAlert("Clear Data", "All data cleared.");
                } catch (SQLException e) {
                    showAlert("Error", "Failed to clear data: " + e.getMessage());
                }
            }
        });
    }

    // Window Control Methods
    @FXML
    private void minimizeWindow() {
        Stage stage = (Stage) activeMedicinesLabel.getScene().getWindow();
        stage.setIconified(true);
    }

    @FXML
    private void closeWindow() {
        Platform.exit();
    }

    @FXML
    private void toggleFullScreen() {
        Stage stage = (Stage) activeMedicinesLabel.getScene().getWindow();
        stage.setFullScreenExitHint("");
        stage.setFullScreen(!stage.isFullScreen());
    }

    // Helper Methods
    private void showEditMedicineDialog(Medicine medicine) {
        showAlert("Edit Medicine", "Medicine editing will be implemented in the next phase.");
    }

    private void deleteMedicine(Medicine medicine) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Medicine");
        alert.setHeaderText("Are you sure?");
        alert.setContentText("This will remove " + medicine.getName() + " from your medicine list.");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    dbManager.deleteMedicine(medicine.getId());
                    refreshMedicinesTable();
                    refreshDashboard();
                } catch (SQLException e) {
                    LOGGER.severe("Error deleting medicine: " + e.getMessage());
                    showAlert("Error", "Failed to delete medicine: " + e.getMessage());
                }
            }
        });
    }

    private void markDoseAsTaken(Dose dose) {
        try {
            dose.markAsTaken();
            dbManager.updateDose(dose);
            refreshSchedule();
            refreshDashboard();
            
            // Add to recent activity
            String activity = "Dose taken: " + dose.getScheduledTime().format(DateTimeFormatter.ofPattern("HH:mm"));
            recentActivityItems.add(0, activity);
            if (recentActivityItems.size() > 10) {
                recentActivityItems.remove(10, recentActivityItems.size());
            }
            
        } catch (SQLException e) {
            LOGGER.severe("Error marking dose as taken: " + e.getMessage());
            showAlert("Error", "Failed to mark dose as taken: " + e.getMessage());
        }
    }

    private void generateReport(String type) {
        try {
            StringBuilder report = new StringBuilder();
            report.append(type).append(" Medicine Report\n");
            report.append("Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");
            
            List<Medicine> medicines = dbManager.getAllMedicines();
            report.append("Total Active Medicines: ").append(medicines.size()).append("\n\n");
            
            for (Medicine medicine : medicines) {
                report.append("Medicine: ").append(medicine.getName()).append("\n");
                report.append("Dosage: ").append(medicine.getDosage()).append("\n");
                report.append("Frequency: ").append(medicine.getFrequency()).append("\n");
                report.append("Schedule: ").append(formatSchedule(medicine.getSchedule())).append("\n");
                
                List<Dose> doses = dbManager.getDosesByMedicineId(medicine.getId());
                long takenCount = doses.stream().filter(d -> d.getStatus() == Dose.DoseStatus.TAKEN).count();
                long missedCount = doses.stream().filter(d -> d.getStatus() == Dose.DoseStatus.MISSED).count();
                
                report.append("Doses Taken: ").append(takenCount).append("\n");
                report.append("Doses Missed: ").append(missedCount).append("\n");
                report.append("Compliance Rate: ").append(doses.isEmpty() ? "0%" : String.format("%.1f%%", (double)takenCount/doses.size()*100)).append("\n\n");
            }
            
            reportTextArea.setText(report.toString());
            
        } catch (SQLException e) {
            LOGGER.severe("Error generating report: " + e.getMessage());
            showAlert("Error", "Failed to generate report: " + e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

