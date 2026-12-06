
package com.example.restaurantmanager;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.Map;

public class HistoryController {

    @FXML private TableView<AuditLog> historyTable;

    @FXML private TableColumn<AuditLog, String> tableColumn;
    @FXML private TableColumn<AuditLog, String> operationColumn;
    @FXML private TableColumn<AuditLog, String> dateColumn;
    @FXML private TableColumn<AuditLog, String> userColumn;
    @FXML private TableColumn<AuditLog, String> detailsColumn;

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @FXML
    public void initialize() {
        tableColumn.setCellValueFactory(
                new PropertyValueFactory<>("tableName"));

        operationColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        translateOperation(cell.getValue().getOperation())));

        dateColumn.setCellValueFactory(cell -> {
            if (cell.getValue().getChangedAt() == null) {
                return new SimpleStringProperty("");
            }

            return new SimpleStringProperty(
                    cell.getValue().getChangedAt().format(
                            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
                    )
            );
        });

        userColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getChangedBy() == null
                                ? "-"
                                : cell.getValue().getChangedBy()
                ));

        detailsColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(formatDetails(cell.getValue())));

        // Εμφάνιση ολόκληρης της πληροφορίας όταν περνάμε
        // το ποντίκι πάνω από τη λεπτομέρεια.
        detailsColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(item);
                    setTooltip(new Tooltip(item));
                }
            }
        });

        loadHistory();
    }

    private void loadHistory() {
        historyTable.setItems(
                FXCollections.observableArrayList(auditLogDAO.findAll())
        );
    }

    private String formatDetails(AuditLog log) {
        try {
            JsonNode oldData = log.getOldData() == null
                    ? null : objectMapper.readTree(log.getOldData());

            JsonNode newData = log.getNewData() == null
                    ? null : objectMapper.readTree(log.getNewData());

            String operation = log.getOperation();

            if ("INSERT".equalsIgnoreCase(operation)) {
                return formatFields(newData);
            }

            if ("DELETE".equalsIgnoreCase(operation)) {
                return formatFields(oldData);
            }

            if ("UPDATE".equalsIgnoreCase(operation)) {
                return formatChanges(oldData, newData, log.getTableName());
            }

            return "-";

        } catch (Exception e) {
            return "Δεν ήταν δυνατή η ανάγνωση των λεπτομερειών.";
        }
    }

    private String formatFields(JsonNode data) {
        if (data == null) return "-";

        StringBuilder result = new StringBuilder();
        Iterator<Map.Entry<String, JsonNode>> fields = data.fields();

        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();

            if (isIdField(field.getKey())) continue;

            if (result.length() > 0) result.append(" | ");

            result.append(translateField(field.getKey()))
                    .append(": ")
                    .append(field.getValue().asText());
        }

        return result.length() == 0 ? "-" : result.toString();
    }


    private String formatChanges(
            JsonNode oldData,
            JsonNode newData,
            String tableName) {
        if (oldData == null || newData == null) return "-";

        StringBuilder result = new StringBuilder();
        Iterator<Map.Entry<String, JsonNode>> fields = newData.fields();

        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();
            String key = field.getKey();

            // Κρύβουμε μόνο το πρωτεύον κλειδί,
            // όχι τα ξένα κλειδιά όπως customer_id και table_id.
            if (isPrimaryKeyField(tableName, key)) continue;

            JsonNode oldValue = oldData.get(key);
            JsonNode newValue = field.getValue();

            if (oldValue == null || !oldValue.equals(newValue)) {
                if (result.length() > 0) result.append(" | ");

                result.append(translateField(key))
                        .append(": ")
                        .append(oldValue == null ? "-" : oldValue.asText())
                        .append(" → ")
                        .append(newValue.asText());
            }
        }

        return result.length() == 0
                ? "Δεν άλλαξαν πεδία."
                : result.toString();
    }

    private boolean isIdField(String field) {
        return field.equalsIgnoreCase("id")
                || field.endsWith("_id");
    }

    private String translateOperation(String operation) {
        if (operation == null) return "-";

        return switch (operation.toUpperCase()) {
            case "INSERT" -> "Προσθήκη";
            case "UPDATE" -> "Επεξεργασία";
            case "DELETE" -> "Διαγραφή";
            default -> operation;
        };
    }

    private String translateField(String field) {
        return switch (field) {
            case "first_name" -> "Όνομα";
            case "last_name" -> "Επώνυμο";
            case "phone" -> "Τηλέφωνο";
            case "email" -> "Email";
            case "price" -> "Τιμή";
            case "item_name" -> "Προϊόν";
            case "description" -> "Περιγραφή";
            case "capacity" -> "Χωρητικότητα";
            case "table_number" -> "Αριθμός τραπεζιού";
            case "status" -> "Κατάσταση";
            case "amount" -> "Ποσό";
            case "payment_method" -> "Τρόπος πληρωμής";
            case "number_of_people" -> "Αριθμός ατόμων";
            case "reservation_datetime" -> "Ημερομηνία κράτησης";
            case "reservation_end" -> "Λήξη κράτησης";
            case "category_name" -> "Κατηγορία";
            case "is_available" -> "Διαθεσιμότητα";
            case "customer_id" -> "Κωδικός πελάτη";
            case "table_id" -> "Κωδικός τραπεζιού";
            default -> field;
        };
    }



    private boolean isPrimaryKeyField(String table, String field) {

        return switch (table.toLowerCase()) {
            case "categories" -> field.equalsIgnoreCase("category_id");
            case "customers" -> field.equalsIgnoreCase("customer_id");
            case "dining_tables" -> field.equalsIgnoreCase("table_id");
            case "employees" -> field.equalsIgnoreCase("employee_id");
            case "menu_items" -> field.equalsIgnoreCase("item_id");
            case "order_items" -> field.equalsIgnoreCase("order_item_id");
            case "orders" -> field.equalsIgnoreCase("order_id");
            case "payments" -> field.equalsIgnoreCase("payment_id");
            case "reservations" -> field.equalsIgnoreCase("reservation_id");
            default -> isIdField(field);
        };
    }

}
