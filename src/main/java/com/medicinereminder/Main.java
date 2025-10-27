package com.medicinereminder;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.util.logging.Logger;

/**
 * Main application class for Medicine Reminder App
 */
public class Main extends Application {
	private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
	private double xOffset = 0;
	private double yOffset = 0;

	@Override
	public void start(Stage primaryStage) {
		try {
			// Load the main FXML
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainWindow.fxml"));
			Parent root = loader.load();

			// Create scene
			Scene scene = new Scene(root);
			scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

			// Configure stage
			primaryStage.setTitle("Medicine Reminder & Tracker");
			primaryStage.setScene(scene);
			primaryStage.initStyle(StageStyle.UNDECORATED); // Custom window style
			primaryStage.setResizable(true);
			primaryStage.setAlwaysOnTop(false);

			// Make window draggable
			root.setOnMousePressed(event -> {
				xOffset = event.getSceneX();
				yOffset = event.getSceneY();
			});

			root.setOnMouseDragged(event -> {
				primaryStage.setX(event.getScreenX() - xOffset);
				primaryStage.setY(event.getScreenY() - yOffset);
			});

			// Launch full-screen with ESC to exit
			primaryStage.setFullScreenExitHint("");
			primaryStage.setFullScreen(true);

			// Show the stage
			primaryStage.show();
			LOGGER.info("Application started successfully");

		} catch (IOException e) {
			LOGGER.severe("Failed to load main window: " + e.getMessage());
			e.printStackTrace();
		}
	}

	@Override
	public void stop() {
		// Cleanup resources
		LOGGER.info("Application shutting down");
	}

	public static void main(String[] args) {
		launch(args);
	}
}

