package com.mycompany.manajemen_ticketing;

import com.mycompany.manajemen_ticketing.model.TicketingService;
import com.mycompany.manajemen_ticketing.view.TicketingView;
import com.mycompany.manajemen_ticketing.controller.TicketingController;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.application.Platform;

// Main: menyatukan Model, View dan Controller.
public class MainGUI extends Application {
    @Override
    public void start(Stage stage) {
        TicketingService model;
        try { model = new TicketingService(); }
        catch (IllegalStateException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR, ex.getMessage());
            alert.setHeaderText("Data tidak dapat dibuka"); alert.showAndWait();
            Platform.exit(); return;
        }
        TicketingView view = new TicketingView(stage);
        new TicketingController(model, view);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
