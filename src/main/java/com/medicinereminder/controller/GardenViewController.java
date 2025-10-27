package com.medicinereminder.controller;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.util.Duration;

/**
 * Minimal garden view controller to visualize adherence as plant vitality.
 * This first iteration uses placeholder shapes and simple animations.
 */
public class GardenViewController {
    @FXML private Group plantGroup;
    @FXML private Ellipse leafLeft;
    @FXML private Ellipse leafRight;
    @FXML private Ellipse bud;
    @FXML private Circle pulseRing;
    @FXML private Label statusLabel;
    @FXML private Label coachLabel;

    public enum GardenState { NEUTRAL, DUE, TAKEN, MISSED }

    @FXML
    private void initialize() {
        setState(GardenState.NEUTRAL, null);
    }

    public void setState(GardenState state, String message) {
        switch (state) {
            case DUE -> playDuePulse(message);
            case TAKEN -> playTakenPerk(message);
            case MISSED -> setDesaturated(message);
            default -> setNeutral(message);
        }
        updateCoachMessage(state);
    }

    private void setNeutral(String message) {
        setSaturation(1.0);
        statusLabel.setText(message == null ? "" : message);
        pulseRing.setOpacity(0);
        plantGroup.setScaleX(1.0);
        plantGroup.setScaleY(1.0);
    }

    private void playDuePulse(String message) {
        statusLabel.setText(message == null ? "Dose due" : message);
        setSaturation(1.0);
        FadeTransition ft = new FadeTransition(Duration.millis(1400), pulseRing);
        ft.setFromValue(0.0);
        ft.setToValue(0.6);
        ft.setAutoReverse(true);
        ft.setCycleCount(3);
        ft.play();
    }

    private void playTakenPerk(String message) {
        statusLabel.setText(message == null ? "Dose taken" : message);
        setSaturation(1.0);
        ScaleTransition st = new ScaleTransition(Duration.millis(300), plantGroup);
        st.setFromX(0.96);
        st.setFromY(0.96);
        st.setToX(1.04);
        st.setToY(1.04);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.play();
    }

    private void setDesaturated(String message) {
        statusLabel.setText(message == null ? "Missed dose" : message);
        setSaturation(0.6);
    }

    private void setSaturation(double factor) {
        // Simple desaturation via opacity as placeholder; can be replaced by color adjustments
        leafLeft.setOpacity(factor);
        leafRight.setOpacity(factor);
        bud.setOpacity(factor);
    }

    private void updateCoachMessage(GardenState state) {
        String text;
        switch (state) {
            case DUE -> text = "Time to water your garden. Press and hold to take.";
            case TAKEN -> text = "Well done! Your plant feels refreshed.";
            case MISSED -> text = "It happens. A quick watering now helps it perk up.";
            default -> text = "You're doing great. Next dose will show here.";
        }
        coachLabel.setText(text);
    }
}


