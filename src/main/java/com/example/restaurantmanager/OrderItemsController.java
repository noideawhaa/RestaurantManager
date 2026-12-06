
package com.example.restaurantmanager;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class OrderItemsController {

    @FXML private TableView<OrderItem> itemsTable;
    @FXML private TableColumn<OrderItem, String> productColumn;
    @FXML private TableColumn<OrderItem, Integer> quantityColumn;
    @FXML private TableColumn<OrderItem, BigDecimal> priceColumn;
    @FXML private TableColumn<OrderItem, BigDecimal> subtotalColumn;
    @FXML private Label totalLabel;

    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();

    private Long orderId;

    @FXML
    public void initialize() {

        productColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getMenuItem().getItemName()
                )
        );

        quantityColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getQuantity()
                )
        );

        priceColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getUnitPrice()
                )
        );

        subtotalColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getUnitPrice().multiply(
                                BigDecimal.valueOf(data.getValue().getQuantity())
                        )
                )
        );
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
        loadItems();
    }

    private void loadItems() {

        List<OrderItem> items = orderItemDAO.findByOrderId(orderId);

        itemsTable.setItems(
                FXCollections.observableArrayList(items)
        );

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : items) {
            BigDecimal subtotal = item.getUnitPrice().multiply(
                    BigDecimal.valueOf(item.getQuantity())
            );

            total = total.add(subtotal);
        }

        totalLabel.setText(
                total.setScale(2, RoundingMode.HALF_UP) + " €"
        );
    }

    @FXML
    private void addItem() {

        List<MenuItem> availableItems = menuItemDAO.findAll()
                .stream()
                .filter(item -> Boolean.TRUE.equals(item.getAvailable()))
                .toList();

        if (availableItems.isEmpty()) {
            showMessage("Δεν υπάρχουν διαθέσιμα προϊόντα.");
            return;
        }

        Map<String, MenuItem> choices = new LinkedHashMap<>();

        for (MenuItem item : availableItems) {
            String description = item.getItemName()
                    + " - " + item.getPrice() + " €";

            choices.put(description, item);
        }

        ChoiceDialog<String> productDialog =
                new ChoiceDialog<>(choices.keySet().iterator().next(),
                        choices.keySet());

        productDialog.setTitle("Προσθήκη προϊόντος");
        productDialog.setHeaderText("Επίλεξε προϊόν");
        productDialog.setContentText("Προϊόν:");

        Optional<String> selected = productDialog.showAndWait();

        if (selected.isEmpty()) return;

        MenuItem menuItem = choices.get(selected.get());

        TextInputDialog quantityDialog = new TextInputDialog("1");
        quantityDialog.setTitle("Ποσότητα");
        quantityDialog.setHeaderText("Πόσα τεμάχια θέλεις;");
        quantityDialog.setContentText("Ποσότητα:");

        Optional<String> quantityResult = quantityDialog.showAndWait();

        if (quantityResult.isEmpty()) return;

        try {
            int quantity = Integer.parseInt(quantityResult.get());

            if (quantity <= 0) {
                showMessage("Η ποσότητα πρέπει να είναι μεγαλύτερη από 0.");
                return;
            }

            boolean success = orderItemDAO.addItem(
                    orderId,
                    menuItem.getItemId(),
                    quantity
            );

            if (success) {
                loadItems();
                showMessage("Το προϊόν προστέθηκε επιτυχώς.");
            } else {
                showMessage("Δεν ήταν δυνατή η προσθήκη. Έλεγξε ότι η παραγγελία είναι OPEN και δεν έχει πληρωμή.");
            }

        } catch (NumberFormatException e) {
            showMessage("Πληκτρολόγησε έγκυρο ακέραιο αριθμό.");
        }
    }

    @FXML
    private void removeItem() {

        OrderItem selected = itemsTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showMessage("Επίλεξε πρώτα ένα προϊόν από τη λίστα.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Αφαίρεση προϊόντος");
        confirm.setHeaderText("Θέλεις να αφαιρέσεις το προϊόν;");

        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        boolean success = orderItemDAO.deleteItem(
                selected.getOrderItemId()
        );

        if (success) {
            loadItems();
            showMessage("Το προϊόν αφαιρέθηκε.");
        } else {
            showMessage("Δεν ήταν δυνατή η αφαίρεση του προϊόντος.");
        }
    }

    @FXML
    private void closeWindow() {
        Stage stage = (Stage) itemsTable.getScene().getWindow();
        stage.close();
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
