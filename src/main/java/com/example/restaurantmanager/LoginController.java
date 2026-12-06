
package com.example.restaurantmanager;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;

public class LoginController {

    @FXML
    private ComboBox<Employee> employeeComboBox;

    @FXML
    private Label messageLabel;

    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    @FXML
    public void initialize() {

        employeeComboBox.setItems(
                FXCollections.observableArrayList(
                        employeeDAO.findAll()
                )
        );

        employeeComboBox.setConverter(new StringConverter<Employee>() {

            @Override
            public String toString(Employee employee) {
                if (employee == null) {
                    return "";
                }

                return employee.getFirstName() + " "
                        + employee.getLastName();
            }

            @Override
            public Employee fromString(String string) {
                return null;
            }
        });
    }

    @FXML
    private void login() {

        Employee selectedEmployee = employeeComboBox.getValue();

        if (selectedEmployee == null) {
            messageLabel.setText("Επιλέξτε έναν εργαζόμενο!");
            return;
        }

        UserSession.setCurrentEmployee(selectedEmployee);

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("main-view.fxml")
            );

            Scene scene = new Scene(loader.load(), 1100, 720);

            Stage stage = (Stage) employeeComboBox
                    .getScene().getWindow();

            stage.setTitle("Restaurant Manager");
            stage.setScene(scene);
            stage.setMaximized(true);
            stage.setResizable(true);

        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Σφάλμα κατά το άνοιγμα της εφαρμογής.");
        }
    }

    @FXML
    private void closeWindow(ActionEvent event) {
        Button button = (Button) event.getSource();
        Stage stage = (Stage) button.getScene().getWindow();
        stage.close();
    }
}
