
package com.example.restaurantmanager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class ReservationController {

    @FXML private TableView<Reservation> reservationsTable;

    @FXML private TextField customerSearchField;

    @FXML private DatePicker availabilityDateField;
    @FXML private TextField availabilityStartField;
    @FXML private TextField availabilityEndField;


    @FXML private TableColumn<Reservation, Long> idColumn;
    @FXML private TableColumn<Reservation, String> customerColumn;
    @FXML private TableColumn<Reservation, String> tableColumn;
    @FXML private TableColumn<Reservation, String> dateColumn;
    @FXML private TableColumn<Reservation, String> timeColumn;
    @FXML private TableColumn<Reservation, Integer> peopleColumn;
    @FXML private TableColumn<Reservation, String> statusColumn;

    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final DiningTableDAO diningTableDAO = new DiningTableDAO();

    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DateTimeFormatter timeFormat =
            DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {

        idColumn.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("reservationId")
        );

        customerColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getCustomer().getFirstName()
                                + " "
                                + cell.getValue().getCustomer().getLastName()
                )
        );

        tableColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        String.valueOf(
                                cell.getValue().getDiningTable().getTableNumber())
                )
        );

        dateColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getReservationDateTime()
                                .format(dateFormat)
                )
        );

        timeColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getReservationDateTime()
                                .format(timeFormat)
                                + " - "
                                + cell.getValue().getReservationEnd().format(timeFormat)
                )
        );

        peopleColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        cell.getValue().getNumberOfPeople())
        );

        statusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        translateStatus(cell.getValue().getStatus()))
        );

        loadReservations();
    }

    private void loadReservations() {
        reservationsTable.setItems(
                FXCollections.observableArrayList(reservationDAO.findAll())
        );
    }

    @FXML
    private void addReservation() {

        Reservation reservation = new Reservation();

        if (!fillReservation(reservation, false)) return;

        reservation.setStatus("CONFIRMED");

        if (reservationDAO.saveWithSerializable(reservation)) {
            loadReservations();
            showMessage("Η κράτηση καταχωρήθηκε επιτυχώς.");
        } else {
            showMessage("Η κράτηση δεν καταχωρήθηκε. "
                    + "Το τραπέζι δεν είναι διαθέσιμο ή υπήρξε ταυτόχρονη κράτηση.");
        }
    }

    @FXML
    private void editReservation() {

        Reservation selected =
                reservationsTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Επίλεξε πρώτα μία κράτηση.");
            return;
        }

        if ("CANCELLED".equalsIgnoreCase(selected.getStatus())
                || "NO_SHOW".equalsIgnoreCase(selected.getStatus())
                || "COMPLETED".equalsIgnoreCase(selected.getStatus())) {
            showMessage("Δεν μπορείς να επεξεργαστείς αυτή την κράτηση.");
            return;
        }

        System.out.println("1. Ξεκίνησε η επεξεργασία.");

        if (!fillReservation(selected, true)) {
            System.out.println("2. Σταμάτησε στη fillReservation.");
            return;
        }

        System.out.println("2. Η fillReservation ολοκληρώθηκε.");

        boolean updated = reservationDAO.updateWithSerializable(selected);

        System.out.println("3. Αποτέλεσμα ενημέρωσης: " + updated);

        if (updated) {
            loadReservations();
            showMessage("Η κράτηση ενημερώθηκε επιτυχώς.");
        } else {
            showMessage("Η ενημέρωση δεν έγινε. "
                    + "Το τραπέζι δεν είναι διαθέσιμο ή υπήρξε ταυτόχρονη κράτηση.");
        }
    }
    private boolean fillReservation(
            Reservation reservation, boolean editing) {

        Customer customer = chooseCustomer(
                editing ? reservation.getCustomer().getCustomerId() : null);

        if (customer == null) return false;

        DiningTable table = chooseTable(
                editing ? reservation.getDiningTable().getTableId() : null);

        if (table == null) return false;

        String dateDefault = editing
                ? reservation.getReservationDateTime().toLocalDate().toString()
                : LocalDate.now().toString();

        String startDefault = editing
                ? reservation.getReservationDateTime().toLocalTime().toString()
                : "19:00";

        String endDefault = editing
                ? reservation.getReservationEnd().toLocalTime().toString()
                : "21:00";

        String dateText = askText(
                "Κράτηση", "Ημερομηνία (YYYY-MM-DD):", dateDefault);
        if (dateText == null) return false;

        String startText = askText(
                "Κράτηση", "Ώρα έναρξης (HH:mm):", startDefault);
        if (startText == null) return false;

        String endText = askText(
                "Κράτηση", "Ώρα λήξης (HH:mm):", endDefault);
        if (endText == null) return false;

        String peopleText = askText(
                "Κράτηση", "Αριθμός ατόμων:",
                editing
                        ? String.valueOf(reservation.getNumberOfPeople())
                        : "2");

        if (peopleText == null) return false;

        LocalDateTime start;
        LocalDateTime end;
        int people;

        try {
            LocalDate date = LocalDate.parse(dateText.trim());
            LocalTime startTime = LocalTime.parse(startText.trim());
            LocalTime endTime = LocalTime.parse(endText.trim());

            start = LocalDateTime.of(date, startTime);
            end = LocalDateTime.of(date, endTime);

            people = Integer.parseInt(peopleText.trim());

            if (people <= 0) {
                showMessage("Ο αριθμός ατόμων πρέπει να είναι θετικός.");
                return false;
            }

            if (people > table.getCapacity()) {
                showMessage("Το τραπέζι έχει χωρητικότητα "
                        + table.getCapacity() + " ατόμων.");
                return false;
            }

            if (!end.isAfter(start)) {
                showMessage("Η ώρα λήξης πρέπει να είναι μετά την ώρα έναρξης.");
                return false;
            }

            if (!reservationDAO.isTableAvailable(
                    table.getTableId(),
                    start,
                    end,
                    editing ? reservation.getReservationId() : null)) {

                showMessage("Το τραπέζι είναι ήδη κρατημένο "
                        + "για το συγκεκριμένο χρονικό διάστημα.");

                return false;
            }


        } catch (Exception e) {
            showMessage("Μη έγκυρη ημερομηνία, ώρα ή αριθμός ατόμων.");
            return false;
        }

        String type = chooseType(
                editing ? reservation.getReservationType() : "ADVANCE");

        if (type == null) return false;

        System.out.println("Πελάτης που επιλέχθηκε: "
                + customer.getCustomerId() + " - "
                + customer.getFirstName() + " "
                + customer.getLastName());

        reservation.setCustomer(customer);

        System.out.println("Πελάτης στην κράτηση μετά την αλλαγή: "
                + reservation.getCustomer().getCustomerId() + " - "
                + reservation.getCustomer().getFirstName() + " "
                + reservation.getCustomer().getLastName());
        reservation.setDiningTable(table);
        reservation.setReservationDateTime(start);
        reservation.setReservationEnd(end);
        reservation.setNumberOfPeople(people);
        reservation.setReservationType(type);
        System.out.println("FILL RESERVATION: OK");
        return true;
    }

    private Customer chooseCustomer(Long selectedId) {

        List<Customer> customers = customerDAO.findAll();

        if (customers.isEmpty()) {
            showMessage("Δεν υπάρχουν καταχωρημένοι πελάτες.");
            return null;
        }

        List<String> options = customers.stream()
                .map(c -> c.getCustomerId() + " - "
                        + c.getFirstName() + " " + c.getLastName())
                .toList();

        String initial = customers.stream()
                .filter(c -> selectedId != null
                        && c.getCustomerId().equals(selectedId))
                .map(c -> c.getCustomerId() + " - "
                        + c.getFirstName() + " " + c.getLastName())
                .findFirst()
                .orElse(options.get(0));

        ChoiceDialog<String> dialog = new ChoiceDialog<>(initial, options);
        dialog.setTitle("Επιλογή πελάτη");
        dialog.setHeaderText(null);
        dialog.setContentText("Πελάτης:");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty()) return null;

        return customers.stream()
                .filter(c -> result.get().startsWith(c.getCustomerId() + " -"))
                .findFirst()
                .orElse(null);
    }

    private DiningTable chooseTable(Long selectedId) {

        List<DiningTable> tables = diningTableDAO.findAll();

        if (tables.isEmpty()) {
            showMessage("Δεν υπάρχουν καταχωρημένα τραπέζια.");
            return null;
        }

        List<String> options = tables.stream()
                .map(t -> "Τραπέζι " + t.getTableNumber()
                        + " - Χωρητικότητα " + t.getCapacity())
                .toList();

        String initial = tables.stream()
                .filter(t -> selectedId != null
                        && t.getTableId().equals(selectedId))
                .map(t -> "Τραπέζι " + t.getTableNumber()
                        + " - Χωρητικότητα " + t.getCapacity())
                .findFirst()
                .orElse(options.get(0));

        ChoiceDialog<String> dialog = new ChoiceDialog<>(initial, options);
        dialog.setTitle("Επιλογή τραπεζιού");
        dialog.setHeaderText(null);
        dialog.setContentText("Τραπέζι:");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty()) return null;

        return tables.stream()
                .filter(t -> result.get().startsWith(
                        "Τραπέζι " + t.getTableNumber() + " -"))
                .findFirst()
                .orElse(null);
    }

    private String chooseType(String initialType) {

        List<String> types = List.of("ADVANCE", "WALK_IN");

        ChoiceDialog<String> dialog =
                new ChoiceDialog<>(initialType, types);

        dialog.setTitle("Τύπος κράτησης");
        dialog.setHeaderText(null);
        dialog.setContentText("Τύπος:");

        return dialog.showAndWait().orElse(null);
    }

    @FXML
    private void markSeated() {
        changeReservationStatus("SEATED");
    }

    @FXML
    private void markCompleted() {
        changeReservationStatus("COMPLETED");
    }

    @FXML
    private void markNoShow() {
        changeReservationStatus("NO_SHOW");
    }
    @FXML
    private void cancelReservation() {

        Reservation selected =
                reservationsTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Επίλεξε πρώτα μία κράτηση.");
            return;
        }

        if ("SEATED".equalsIgnoreCase(selected.getStatus())
                || "COMPLETED".equalsIgnoreCase(selected.getStatus())) {
            showMessage("Δεν μπορείς να ακυρώσεις κράτηση που έχει ήδη ξεκινήσει ή ολοκληρωθεί.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Ακύρωση κράτησης");
        alert.setHeaderText("Ακύρωση κράτησης #" + selected.getReservationId());
        alert.setContentText("Θέλεις σίγουρα να ακυρώσεις αυτή την κράτηση;");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            selected.setStatus("CANCELLED");
            reservationDAO.update(selected);
            loadReservations();
            showMessage("Η κράτηση ακυρώθηκε.");
        }
    }

    @FXML
    private void deleteReservation() {

        Reservation selected =
                reservationsTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Επίλεξε πρώτα μία κράτηση.");
            return;
        }

        if (reservationDAO.hasOrders(selected.getReservationId())) {
            showMessage(
                    "Η κράτηση δεν μπορεί να διαγραφεί, επειδή συνδέεται " +
                            "με παραγγελία. Μπορείς να την ακυρώσεις αντί να τη διαγράψεις."
            );
            return;
        }

        if ("SEATED".equalsIgnoreCase(selected.getStatus())) {
            showMessage(
                    "Δεν μπορείς να διαγράψεις κράτηση με πελάτες που έχουν καθίσει."
            );
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Διαγραφή κράτησης");
        alert.setHeaderText(
                "Διαγραφή κράτησης #" + selected.getReservationId()
        );
        alert.setContentText("Θέλεις σίγουρα να διαγράψεις αυτή την κράτηση;");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            reservationDAO.delete(selected.getReservationId());
            loadReservations();
            showMessage("Η κράτηση διαγράφηκε επιτυχώς.");
        }
    }

    private String askText(String title, String prompt, String initialValue) {

        TextInputDialog dialog = new TextInputDialog(initialValue);
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(prompt);

        return dialog.showAndWait().orElse(null);
    }

    private String translateStatus(String status) {

        if (status == null) return "-";

        return switch (status.toUpperCase()) {
            case "CONFIRMED" -> "Επιβεβαιωμένη";
            case "PENDING" -> "Σε αναμονή";
            case "SEATED" -> "Σε εξέλιξη";
            case "CANCELLED" -> "Ακυρωμένη";
            case "NO_SHOW" -> "Δεν εμφανίστηκε";
            case "COMPLETED" -> "Ολοκληρωμένη";
            default -> status;
        };
    }

    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Restaurant Manager");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void searchReservations() {
        String name = customerSearchField.getText();

        if (name == null || name.trim().isEmpty()) {
            loadReservations();
            return;
        }

        reservationsTable.setItems(
                FXCollections.observableArrayList(
                        reservationDAO.searchByCustomerName(name)
                )
        );
    }

    @FXML
    private void clearReservationSearch() {
        customerSearchField.clear();
        loadReservations();
    }

    @FXML
    private void searchAvailableTables() {

        try {
            LocalDate date = availabilityDateField.getValue();

            if (date == null) {
                showMessage("Επίλεξε ημερομηνία.");
                return;
            }

            LocalTime startTime =
                    LocalTime.parse(availabilityStartField.getText().trim());

            LocalTime endTime =
                    LocalTime.parse(availabilityEndField.getText().trim());

            LocalDateTime start = LocalDateTime.of(date, startTime);
            LocalDateTime end = LocalDateTime.of(date, endTime);

            if (!end.isAfter(start)) {
                showMessage("Η ώρα λήξης πρέπει να είναι μετά την ώρα έναρξης.");
                return;
            }

            List<DiningTable> available =
                    reservationDAO.findAvailableTables(start, end);

            if (available.isEmpty()) {
                showMessage("Δεν υπάρχουν διαθέσιμα τραπέζια για αυτό το διάστημα.");
                return;
            }

            String result = available.stream()
                    .map(t -> "Τραπέζι " + t.getTableNumber()
                            + " (Χωρητικότητα: " + t.getCapacity() + ")")
                    .collect(java.util.stream.Collectors.joining("\n"));

            showMessage("Διαθέσιμα τραπέζια:\n" + result);

        } catch (Exception e) {
            showMessage("Έλεγξε την ημερομηνία και τις ώρες. "
                    + "Χρησιμοποίησε μορφή HH:mm.");
        }
    }

    private void changeReservationStatus(String newStatus) {

        Reservation selected =
                reservationsTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Επίλεξε πρώτα μία κράτηση.");
            return;
        }

        String currentStatus = selected.getStatus();

        if ("CANCELLED".equalsIgnoreCase(currentStatus)
                || "COMPLETED".equalsIgnoreCase(currentStatus)
                || "NO_SHOW".equalsIgnoreCase(currentStatus)) {
            showMessage("Η κράτηση έχει ήδη τερματιστεί και δεν μπορεί να αλλάξει κατάσταση.");
            return;
        }

        if ("SEATED".equalsIgnoreCase(newStatus)
                && !"CONFIRMED".equalsIgnoreCase(currentStatus)
                && !"PENDING".equalsIgnoreCase(currentStatus)) {
            showMessage("Μόνο επιβεβαιωμένες κρατήσεις μπορούν να γίνουν SEATED.");
            return;
        }

        if ("COMPLETED".equalsIgnoreCase(newStatus)
                && !"SEATED".equalsIgnoreCase(currentStatus)) {
            showMessage("Μόνο κρατήσεις σε εξέλιξη μπορούν να ολοκληρωθούν.");
            return;
        }

        selected.setStatus(newStatus);

        try {
            reservationDAO.update(selected);
            loadReservations();
            showMessage("Η κατάσταση της κράτησης άλλαξε επιτυχώς.");
        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Παρουσιάστηκε σφάλμα κατά την αλλαγή κατάστασης.");
        }
    }


}
