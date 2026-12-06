
package com.example.restaurantmanager;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;

public class CustomerController {

    @FXML private TableView<Customer> customersTable;
    @FXML private TableColumn<Customer, Long> idColumn;
    @FXML private TableColumn<Customer, String> firstNameColumn;
    @FXML private TableColumn<Customer, String> lastNameColumn;
    @FXML private TableColumn<Customer, String> phoneColumn;
    @FXML private TableColumn<Customer, String> emailColumn;

    private final CustomerDAO customerDAO = new CustomerDAO();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        loadCustomers();
    }

    private void loadCustomers() {
        customersTable.setItems(
                FXCollections.observableArrayList(customerDAO.findAll())
        );
    }

    // CREATE
    @FXML
    private void addCustomer() {
        TextInputDialog firstNameDialog = new TextInputDialog();
        firstNameDialog.setTitle("Νέος Πελάτης");
        firstNameDialog.setHeaderText("Εισαγωγή στοιχείων πελάτη");
        firstNameDialog.setContentText("Όνομα:");

        Optional<String> firstName = firstNameDialog.showAndWait();
        if (firstName.isEmpty() || firstName.get().isBlank()) return;

        TextInputDialog lastNameDialog = new TextInputDialog();
        lastNameDialog.setTitle("Νέος Πελάτης");
        lastNameDialog.setContentText("Επώνυμο:");

        Optional<String> lastName = lastNameDialog.showAndWait();
        if (lastName.isEmpty() || lastName.get().isBlank()) return;

        TextInputDialog phoneDialog = new TextInputDialog();
        phoneDialog.setTitle("Νέος Πελάτης");
        phoneDialog.setContentText("Τηλέφωνο:");

        Optional<String> phone = phoneDialog.showAndWait();
        if (phone.isEmpty()) return;

        TextInputDialog emailDialog = new TextInputDialog();
        emailDialog.setTitle("Νέος Πελάτης");
        emailDialog.setContentText("Email:");

        Optional<String> email = emailDialog.showAndWait();
        if (email.isEmpty()) return;

        Customer customer = new Customer();
        customer.setFirstName(firstName.get().trim());
        customer.setLastName(lastName.get().trim());
        customer.setPhone(phone.get().trim());
        customer.setEmail(email.get().trim());

        customerDAO.save(customer);
        loadCustomers();
    }

    // UPDATE
    @FXML
    private void editCustomer() {
        Customer selected = customersTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Επιλέξτε πρώτα έναν πελάτη.");
            return;
        }

        TextInputDialog firstNameDialog = new TextInputDialog(selected.getFirstName());
        firstNameDialog.setTitle("Επεξεργασία Πελάτη");
        firstNameDialog.setContentText("Όνομα:");

        Optional<String> firstName = firstNameDialog.showAndWait();
        if (firstName.isEmpty() || firstName.get().isBlank()) return;

        TextInputDialog lastNameDialog = new TextInputDialog(selected.getLastName());
        lastNameDialog.setTitle("Επεξεργασία Πελάτη");
        lastNameDialog.setContentText("Επώνυμο:");

        Optional<String> lastName = lastNameDialog.showAndWait();
        if (lastName.isEmpty() || lastName.get().isBlank()) return;

        TextInputDialog phoneDialog = new TextInputDialog(
                selected.getPhone() == null ? "" : selected.getPhone()
        );
        phoneDialog.setTitle("Επεξεργασία Πελάτη");
        phoneDialog.setContentText("Τηλέφωνο:");

        Optional<String> phone = phoneDialog.showAndWait();
        if (phone.isEmpty()) return;

        TextInputDialog emailDialog = new TextInputDialog(
                selected.getEmail() == null ? "" : selected.getEmail()
        );
        emailDialog.setTitle("Επεξεργασία Πελάτη");
        emailDialog.setContentText("Email:");

        Optional<String> email = emailDialog.showAndWait();
        if (email.isEmpty()) return;

        selected.setFirstName(firstName.get().trim());
        selected.setLastName(lastName.get().trim());
        selected.setPhone(phone.get().trim());
        selected.setEmail(email.get().trim());

        customerDAO.update(selected);
        loadCustomers();
    }

    // DELETE
    @FXML
    private void deleteCustomer() {
        Customer selected = customersTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Επιλέξτε πρώτα έναν πελάτη.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Διαγραφή Πελάτη");
        alert.setHeaderText("Διαγραφή του " +
                selected.getFirstName() + " " + selected.getLastName());
        alert.setContentText("Είστε σίγουροι ότι θέλετε να συνεχίσετε;");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            customerDAO.delete(selected.getCustomerId());
            loadCustomers();
        }
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
