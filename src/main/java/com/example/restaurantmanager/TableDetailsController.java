
package com.example.restaurantmanager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.List;

public class TableDetailsController {

    @FXML private Label tableTitle;
    @FXML private Label customerName;
    @FXML private Label customerPhone;
    @FXML private Label numberOfPeople;
    @FXML private Label tableStatus;
    @FXML private Label reservationStatus;
    @FXML private Label totalAmount;
    @FXML private Label paymentStatus;

    @FXML private TableView<OrderItem> orderItemsTable;

    @FXML private TableColumn<OrderItem, String> itemColumn;
    @FXML private TableColumn<OrderItem, String> quantityColumn;
    @FXML private TableColumn<OrderItem, String> priceColumn;
    @FXML private TableColumn<OrderItem, String> subtotalColumn;

    private final DiningTableDAO diningTableDAO = new DiningTableDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    @FXML
    public void initialize() {

        itemColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getMenuItem().getItemName()
                ));

        quantityColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        String.valueOf(cell.getValue().getQuantity())
                ));

        priceColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        formatMoney(cell.getValue().getUnitPrice())
                ));

        subtotalColumn.setCellValueFactory(cell -> {
            OrderItem item = cell.getValue();

            BigDecimal subtotal = item.getUnitPrice().multiply(
                    BigDecimal.valueOf(item.getQuantity())
            );

            return new SimpleStringProperty(formatMoney(subtotal));
        });
    }

    public void setTableId(int tableId) {

        DiningTable table = diningTableDAO.findById((long) tableId);

        if (table == null) {
            tableTitle.setText("ΤΡΑΠΕΖΙ");
            tableStatus.setText("Δεν βρέθηκε");
            return;
        }

        tableTitle.setText("ΤΡΑΠΕΖΙ " + table.getTableNumber());

        tableStatus.setText(
                translateTableStatus(table.getStatus())
        );

        // Βρίσκουμε την τελευταία μη ακυρωμένη κράτηση
        Reservation reservation =
                reservationDAO.findLatestByTableId((long) tableId);

        if (reservation == null) {
            customerName.setText("-");
            customerPhone.setText("-");
            numberOfPeople.setText("-");
            reservationStatus.setText("Δεν υπάρχει κράτηση");

            orderItemsTable.setItems(
                    FXCollections.observableArrayList()
            );

            totalAmount.setText("0.00 €");
            paymentStatus.setText("Δεν υπάρχει πληρωμή");
            return;
        }

        // Στοιχεία πελάτη και κράτησης
        Customer customer = reservation.getCustomer();

        customerName.setText(
                customer.getFirstName() + " " +
                        customer.getLastName()
        );

        customerPhone.setText(
                customer.getPhone() == null
                        ? "-"
                        : customer.getPhone()
        );

        numberOfPeople.setText(
                String.valueOf(reservation.getNumberOfPeople())
        );

        reservationStatus.setText(
                translateReservationStatus(reservation.getStatus())
        );

        // Προϊόντα παραγγελίας
        List<OrderItem> items =
                orderItemDAO.findByReservationId(
                        reservation.getReservationId()
                );

        orderItemsTable.setItems(
                FXCollections.observableArrayList(items)
        );

        // Υπολογισμός συνολικού ποσού
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : items) {
            BigDecimal subtotal = item.getUnitPrice().multiply(
                    BigDecimal.valueOf(item.getQuantity())
            );

            total = total.add(subtotal);
        }

        totalAmount.setText(formatMoney(total));

        // Κατάσταση πληρωμών
        List<Payment> payments =
                paymentDAO.findByReservationId(
                        reservation.getReservationId()
                );

        if (payments.isEmpty()) {
            paymentStatus.setText("Δεν υπάρχει πληρωμή");
        } else {
            boolean allCompleted = payments.stream()
                    .allMatch(p ->
                            "COMPLETED".equalsIgnoreCase(p.getStatus())
                    );

            paymentStatus.setText(
                    allCompleted
                            ? "Ολοκληρωμένη"
                            : "Εκκρεμεί"
            );
        }
    }

    private String formatMoney(BigDecimal amount) {
        return String.format("%.2f €", amount);
    }

    private String translateTableStatus(String status) {
        if (status == null) return "-";

        return switch (status.toUpperCase()) {
            case "AVAILABLE", "FREE" -> "Ελεύθερο";
            case "OCCUPIED" -> "Κατειλημμένο";
            case "RESERVED" -> "Κρατημένο";
            default -> status;
        };
    }

    private String translateReservationStatus(String status) {
        if (status == null) return "-";

        return switch (status.toUpperCase()) {
            case "CONFIRMED" -> "Επιβεβαιωμένη";
            case "PENDING" -> "Σε αναμονή";
            case "SEATED" -> "Σε εξέλιξη";
            case "CANCELLED" -> "Ακυρωμένη";
            case "NO_SHOW" -> "Δεν εμφανίστηκε";
            default -> status;
        };
    }

    @FXML
    private void closeWindow(ActionEvent event) {
        Button button = (Button) event.getSource();
        Stage stage = (Stage) button.getScene().getWindow();
        stage.close();
    }
}
