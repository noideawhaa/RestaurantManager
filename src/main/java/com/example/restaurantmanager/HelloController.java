
package com.example.restaurantmanager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloController {

    @FXML
    private RadioButton table1;

    @FXML
    private RadioButton table2;

    @FXML
    private RadioButton table3;

    @FXML
    private RadioButton table4;

    @FXML
    private RadioButton table5;

    private final ToggleGroup tableGroup = new ToggleGroup();

    @FXML
    public void initialize() {

        table1.setToggleGroup(tableGroup);
        table2.setToggleGroup(tableGroup);
        table3.setToggleGroup(tableGroup);
        table4.setToggleGroup(tableGroup);
        table5.setToggleGroup(tableGroup);

    }

    @FXML
    private void openTable1() {
        openTableDetails(1);
    }

    @FXML
    private void openTable2() {
        openTableDetails(2);
    }

    @FXML
    private void openTable3() {
        openTableDetails(3);
    }

    @FXML
    private void openTable4() {
        openTableDetails(4);
    }

    @FXML
    private void openTable5() {
        openTableDetails(5);
    }

    private void openTableDetails(int tableId) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("table-details.fxml")
            );

            Scene scene = new Scene(loader.load());

            TableDetailsController controller = loader.getController();
            controller.setTableId(tableId);

            Stage stage = new Stage();
            stage.setTitle("Restaurant Manager - Table " + tableId);
            stage.setScene(scene);
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void closeWindow(ActionEvent event) {
        Button button = (Button) event.getSource();
        Stage stage = (Stage) button.getScene().getWindow();
        stage.close();
    }
}

