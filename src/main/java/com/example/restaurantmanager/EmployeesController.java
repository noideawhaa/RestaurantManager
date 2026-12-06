
package com.example.restaurantmanager;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

public class EmployeesController {

    @FXML
    private TableView<Employee> employeesTable;

    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    @FXML
    public void initialize() {
        loadEmployees();
    }

    private void loadEmployees() {
        employeesTable.setItems(
                FXCollections.observableArrayList(
                        employeeDAO.findAll()
                )
        );
    }

    @FXML
    private void closeWindow(ActionEvent event) {
        Button button = (Button) event.getSource();
        Stage stage = (Stage) button.getScene().getWindow();
        stage.close();
    }
}
