
package com.example.restaurantmanager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
public class OrdersController {

    @FXML private TableView<Order> ordersTable;

    @FXML private DatePicker startDateField;
    @FXML private DatePicker endDateField;

    @FXML private TableColumn<Order, Long> idColumn;
    @FXML private TableColumn<Order, String> tableColumn;
    @FXML private TableColumn<Order, String> customerColumn;
    @FXML private TableColumn<Order, String> employeeColumn;
    @FXML private TableColumn<Order, String> dateColumn;
    @FXML private TableColumn<Order, BigDecimal> totalColumn;
    @FXML private TableColumn<Order, String> statusColumn;

    private final OrderDAO orderDAO = new OrderDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();



    @FXML
    public void initialize() {

        totalColumn.setCellValueFactory(
                new PropertyValueFactory<>("totalAmount"));

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("orderId"));

        tableColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        String.valueOf(cell.getValue()
                                .getReservation()
                                .getDiningTable()
                                .getTableNumber())
                )
        );

        customerColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getReservation().getCustomer().getFirstName()
                                + " " +
                                cell.getValue().getReservation().getCustomer().getLastName()
                )
        );

        employeeColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getEmployee().getFirstName()
                                + " " +
                                cell.getValue().getEmployee().getLastName()
                )
        );

        dateColumn.setCellValueFactory(cell -> {
            if (cell.getValue().getOrderDate() == null) {
                return new SimpleStringProperty("");
            }

            return new SimpleStringProperty(
                    cell.getValue().getOrderDate().format(
                            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                    )
            );
        });

        totalColumn.setCellValueFactory(
                new PropertyValueFactory<>("totalAmount"));

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status"));

        loadOrders();
    }



    private void loadOrders() {
        displayOrders(orderDAO.findAll());
    }

    private void displayOrders(List<Order> orders) {

        for (Order order : orders) {
            BigDecimal calculatedTotal =
                    orderDAO.calculateOrderTotal(order.getOrderId());

            order.setTotalAmount(calculatedTotal);
        }

        ordersTable.setItems(
                FXCollections.observableArrayList(orders)
        );
    }


    @FXML
    private void addOrder() {

        Employee employee = UserSession.getCurrentEmployee();

        if (employee == null) {
            showMessage("Σφάλμα", "Δεν έχει συνδεθεί υπάλληλος.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Νέα παραγγελία");
        dialog.setHeaderText("Δημιουργία παραγγελίας");
        dialog.setContentText("ID κράτησης:");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty()) return;

        try {
            Long reservationId = Long.parseLong(result.get().trim());

            Reservation reservation = reservationDAO.findById(reservationId);

            if (reservation == null) {
                showMessage("Σφάλμα", "Δεν βρέθηκε αυτή η κράτηση.");
                return;
            }

            if (!"SEATED".equalsIgnoreCase(reservation.getStatus())) {
                showMessage(
                        "Μη επιτρεπτή ενέργεια",
                        "Μπορείς να δημιουργήσεις παραγγελία μόνο για κράτηση με κατάσταση SEATED."
                );
                return;
            }

            Order order = new Order();
            order.setReservation(reservation);
            order.setEmployee(employee);
            order.setOrderDate(LocalDateTime.now());
            order.setTotalAmount(BigDecimal.ZERO);
            order.setStatus("OPEN");

            if (orderDAO.save(order)) {
                showMessage("Επιτυχία", "Η παραγγελία δημιουργήθηκε.");
                loadOrders();
            } else {
                showMessage("Σφάλμα", "Δεν αποθηκεύτηκε η παραγγελία.");
            }

        } catch (NumberFormatException e) {
            showMessage("Σφάλμα", "Πρέπει να πληκτρολογήσεις έγκυρο ID κράτησης.");
        }
    }

    @FXML
    private void editOrder() {

        Order selected = ordersTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Προσοχή", "Επίλεξε πρώτα μία παραγγελία.");
            return;
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>(
                selected.getStatus(),
                "OPEN",
                "COMPLETED"
        );

        dialog.setTitle("Επεξεργασία παραγγελίας");
        dialog.setHeaderText("Αλλαγή κατάστασης");
        dialog.setContentText("Κατάσταση:");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(status -> {
            if (orderDAO.updateStatus(selected.getOrderId(), status)) {
                showMessage("Επιτυχία", "Η κατάσταση ενημερώθηκε.");
                loadOrders();
            } else {
                showMessage("Σφάλμα", "Δεν έγινε η ενημέρωση.");
            }
        });
    }

    @FXML
    private void deleteOrder() {

        Order selected = ordersTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Προσοχή", "Επίλεξε πρώτα μία παραγγελία.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Διαγραφή παραγγελίας");
        confirm.setHeaderText("Διαγραφή παραγγελίας #" + selected.getOrderId());
        confirm.setContentText("Θέλεις σίγουρα να τη διαγράψεις;");

        Optional<ButtonType> answer = confirm.showAndWait();

        if (answer.isPresent() && answer.get() == ButtonType.OK) {

            if (orderDAO.delete(selected.getOrderId())) {
                showMessage("Επιτυχία", "Η παραγγελία διαγράφηκε.");
            } else {
                showMessage(
                        "Δεν είναι δυνατή η διαγραφή",
                        "Η παραγγελία έχει προϊόντα ή πληρωμές συνδεδεμένες μαζί της."
                );
            }

            loadOrders();
        }
    }

    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void manageItems() {

        Order selected = ordersTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showMessage("Προσοχή", "Επίλεξε πρώτα μια παραγγελία.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("order-items-view.fxml")
            );

            Parent root = loader.load();

            OrderItemsController controller = loader.getController();
            controller.setOrderId(selected.getOrderId());

            Stage stage = new Stage();
            stage.setTitle("Προϊόντα Παραγγελίας");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadOrders();

        } catch (IOException e) {
            e.printStackTrace();
            showMessage("Σφάλμα", "Δεν ήταν δυνατό να ανοίξει το παράθυρο προϊόντων.");
        }
    }



    @FXML
    private void calculateOrderTotal() {

        Order selected = ordersTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showMessage("Προσοχή", "Επίλεξε πρώτα μία παραγγελία.");
            return;
        }

        BigDecimal total = orderDAO.calculateOrderTotal(
                selected.getOrderId()
        );

        showMessage(
                "Σύνολο παραγγελίας",
                "Το συνολικό ποσό σύμφωνα με τη Stored Function είναι: "
                        + total + " €"
        );
    }


    @FXML
    private void searchOrdersByDate() {

        LocalDate startDate = startDateField.getValue();
        LocalDate endDate = endDateField.getValue();

        if (startDate == null || endDate == null) {
            showMessage("Προσοχή",
                    "Επίλεξε ημερομηνία έναρξης και λήξης.");
            return;
        }

        if (endDate.isBefore(startDate)) {
            showMessage("Προσοχή",
                    "Η ημερομηνία λήξης πρέπει να είναι μετά την έναρξη.");
            return;
        }

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        List<Order> results =
                orderDAO.findByDateRange(start, end);

        displayOrders(results);

        if (results.isEmpty()) {
            showMessage("Αναζήτηση",
                    "Δεν βρέθηκαν παραγγελίες σε αυτό το διάστημα.");
        }
    }

    @FXML
    private void clearOrderDateSearch() {
        startDateField.setValue(null);
        endDateField.setValue(null);
        loadOrders();
    }

}
