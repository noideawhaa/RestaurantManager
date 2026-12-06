
package com.example.restaurantmanager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;

import java.io.IOException;

public class MainController {

    @FXML
    private AnchorPane contentArea;

    @FXML
    public void initialize() {
        loadPage("hello-view.fxml");
    }

    private void loadPage(String page) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(page)
            );

            Pane view = loader.load();

            contentArea.getChildren().setAll(view);

            AnchorPane.setTopAnchor(view, 0.0);
            AnchorPane.setBottomAnchor(view, 0.0);
            AnchorPane.setLeftAnchor(view, 0.0);
            AnchorPane.setRightAnchor(view, 0.0);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showHome() {
        loadPage("hello-view.fxml");
    }

    @FXML
    private void showTables() {
        loadPage("hello-view.fxml");
    }

    @FXML
    private void showReservations() {
        loadPage("reservations-view.fxml");
    }

    @FXML
    private void showOrders() {
        loadPage("orders-view.fxml");
    }

    @FXML
    private void showMenu() {
        loadPage("menu-view.fxml");
    }

    @FXML
    private void showCustomers() {
        loadPage("customers-view.fxml");
    }

    @FXML
    private void showPayments() {
        loadPage("payments-view.fxml");
    }

    @FXML
    private void showHistory() {
        loadPage("history-view.fxml");
    }
}
