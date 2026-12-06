

package com.example.restaurantmanager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class PaymentsController {

    @FXML private ComboBox<String> revenueMethodCombo;
    @FXML private Label revenueResultLabel;

    @FXML private TableView<Payment> paymentsTable;
    @FXML private TableColumn<Payment, Long> idColumn;
    @FXML private TableColumn<Payment, String> orderColumn;
    @FXML private TableColumn<Payment, String> dateColumn;
    @FXML private TableColumn<Payment, BigDecimal> amountColumn;
    @FXML private TableColumn<Payment, String> methodColumn;
    @FXML private TableColumn<Payment, String> statusColumn;

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("paymentId"));

        orderColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        String.valueOf(cell.getValue().getOrder().getOrderId())
                ));

        dateColumn.setCellValueFactory(cell -> {
            LocalDateTime date = cell.getValue().getPaymentDate();
            return new SimpleStringProperty(
                    date == null ? "" :
                            date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
            );
        });

        amountColumn.setCellValueFactory(
                new PropertyValueFactory<>("amount"));

        methodColumn.setCellValueFactory(
                new PropertyValueFactory<>("paymentMethod"));

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status"));

        loadPayments();

        revenueMethodCombo.setItems(
                FXCollections.observableArrayList("ALL", "CASH", "CARD")
        );
        revenueMethodCombo.setValue("ALL");
        revenueResultLabel.setText("Επίλεξε τρόπο πληρωμής.");

    }



    private void loadPayments() {
        paymentsTable.setItems(
                FXCollections.observableArrayList(paymentDAO.findAll())
        );
    }

    // CREATE
    @FXML
    private void addPayment() {
        TextInputDialog orderDialog = new TextInputDialog();
        orderDialog.setTitle("Νέα Πληρωμή");
        orderDialog.setHeaderText("Σύνδεση με παραγγελία");
        orderDialog.setContentText("ID παραγγελίας:");

        Optional<String> orderInput = orderDialog.showAndWait();
        if (orderInput.isEmpty()) return;

        Long orderId;
        try {
            orderId = Long.parseLong(orderInput.get().trim());
        } catch (NumberFormatException e) {
            showMessage("Το ID παραγγελίας πρέπει να είναι αριθμός.");
            return;
        }

        Order order = orderDAO.findById(orderId);
        if (order == null) {
            showMessage("Δεν βρέθηκε παραγγελία με αυτό το ID.");
            return;
        }

        TextInputDialog amountDialog = new TextInputDialog();
        amountDialog.setTitle("Νέα Πληρωμή");
        amountDialog.setContentText("Ποσό (€):");

        Optional<String> amountInput = amountDialog.showAndWait();
        if (amountInput.isEmpty()) return;

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountInput.get().trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                showMessage("Το ποσό πρέπει να είναι μεγαλύτερο από μηδέν.");
                return;
            }
        } catch (NumberFormatException e) {
            showMessage("Μη έγκυρο ποσό.");
            return;
        }

        ChoiceDialog<String> methodDialog =
                new ChoiceDialog<>("CASH", "CASH", "CARD");
        methodDialog.setTitle("Νέα Πληρωμή");
        methodDialog.setHeaderText("Επιλογή τρόπου πληρωμής");
        Optional<String> method = methodDialog.showAndWait();
        if (method.isEmpty()) return;

        ChoiceDialog<String> statusDialog =
                new ChoiceDialog<>("PENDING", "PENDING", "COMPLETED");
        statusDialog.setTitle("Νέα Πληρωμή");
        statusDialog.setHeaderText("Επιλογή κατάστασης");
        Optional<String> status = statusDialog.showAndWait();
        if (status.isEmpty()) return;

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setAmount(amount);
        payment.setPaymentMethod(method.get());
        payment.setStatus(status.get());

        if (paymentDAO.saveValidated(payment)) {
            showMessage("Η πληρωμή καταχωρήθηκε επιτυχώς.");
        } else {
            showMessage("Η πληρωμή δεν καταχωρήθηκε. Έλεγξε το υπόλοιπο της παραγγελίας.");
        }

        loadPayments();
    }

    // UPDATE
    @FXML
    private void editPayment() {
        Payment selected =
                paymentsTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Επιλέξτε πρώτα μία πληρωμή.");
            return;
        }

        TextInputDialog amountDialog =
                new TextInputDialog(selected.getAmount().toString());
        amountDialog.setTitle("Επεξεργασία Πληρωμής");
        amountDialog.setContentText("Ποσό (€):");

        Optional<String> amountInput = amountDialog.showAndWait();
        if (amountInput.isEmpty()) return;

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountInput.get().trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                showMessage("Το ποσό πρέπει να είναι μεγαλύτερο από μηδέν.");
                return;
            }
        } catch (NumberFormatException e) {
            showMessage("Μη έγκυρο ποσό.");
            return;
        }

        ChoiceDialog<String> methodDialog =
                new ChoiceDialog<>(
                        selected.getPaymentMethod(), "CASH", "CARD");
        methodDialog.setTitle("Επεξεργασία Πληρωμής");
        methodDialog.setContentText("Τρόπος πληρωμής:");

        Optional<String> method = methodDialog.showAndWait();
        if (method.isEmpty()) return;

        ChoiceDialog<String> statusDialog =
                new ChoiceDialog<>(
                        selected.getStatus(), "PENDING", "COMPLETED");
        statusDialog.setTitle("Επεξεργασία Πληρωμής");
        statusDialog.setContentText("Κατάσταση:");

        Optional<String> status = statusDialog.showAndWait();
        if (status.isEmpty()) return;

        selected.setAmount(amount);
        selected.setPaymentMethod(method.get());
        selected.setStatus(status.get());

        if (paymentDAO.updateValidated(selected)) {
            showMessage("Η πληρωμή ενημερώθηκε επιτυχώς.");
        } else {
            showMessage("Η αλλαγή δεν έγινε. Το ποσό μπορεί να ξεπερνά το υπόλοιπο της παραγγελίας.");
        }

        loadPayments();
    }

    // DELETE
    @FXML
    private void deletePayment() {
        Payment selected =
                paymentsTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Επιλέξτε πρώτα μία πληρωμή.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Διαγραφή Πληρωμής");
        alert.setHeaderText("Διαγραφή πληρωμής " + selected.getPaymentId());
        alert.setContentText("Είστε σίγουροι;");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            paymentDAO.delete(selected.getPaymentId());
            loadPayments();
        }
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void searchRevenue() {
        String method = revenueMethodCombo.getValue();

        if (method == null) {
            showMessage("Επίλεξε τρόπο πληρωμής.");
            return;
        }

        List<Object[]> results = paymentDAO.findRevenueByMethod(method);

        if (results.isEmpty()) {
            revenueResultLabel.setText(
                    "Δεν υπάρχουν ολοκληρωμένες πληρωμές."
            );
            return;
        }

        StringBuilder text = new StringBuilder();

        for (Object[] row : results) {
            String paymentMethod = (String) row[0];
            BigDecimal total = (BigDecimal) row[1];

            if (text.length() > 0) {
                text.append("     |     ");
            }

            text.append(paymentMethod)
                    .append(": ")
                    .append(total.setScale(2, java.math.RoundingMode.HALF_UP))
                    .append(" €");
        }

        revenueResultLabel.setText(text.toString());
    }

}
