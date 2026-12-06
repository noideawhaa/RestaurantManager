

package com.example.restaurantmanager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MenuController {

    @FXML private TableView<MenuItem> menuTable;

    @FXML private TableColumn<MenuItem, Long> idColumn;
    @FXML private TableColumn<MenuItem, String> nameColumn;
    @FXML private TableColumn<MenuItem, String> categoryColumn;
    @FXML private TableColumn<MenuItem, String> descriptionColumn;
    @FXML private TableColumn<MenuItem, BigDecimal> priceColumn;
    @FXML private TableColumn<MenuItem, String> availabilityColumn;

    @FXML private ComboBox<String> categorySearchCombo;
   // @FXML private Label searchResultLabel;

    private final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @FXML
    public void initialize() {

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("itemId"));

        nameColumn.setCellValueFactory(
                new PropertyValueFactory<>("itemName"));

        categoryColumn.setCellValueFactory(cell -> {
            Category category = cell.getValue().getCategory();

            return new SimpleStringProperty(
                    category != null
                            ? category.getCategoryName()
                            : ""
            );
        });

        descriptionColumn.setCellValueFactory(
                new PropertyValueFactory<>("description"));

        priceColumn.setCellValueFactory(
                new PropertyValueFactory<>("price"));

        availabilityColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        Boolean.TRUE.equals(
                                cell.getValue().getAvailable())
                                ? "Διαθέσιμο"
                                : "Μη διαθέσιμο"
                ));

        // Αρχικοποίηση αναζήτησης κατηγορίας
        List<String> categoryOptions = new ArrayList<>();
        categoryOptions.add("ALL");

        categoryDAO.findAll().stream()
                .map(Category::getCategoryName)
                .forEach(categoryOptions::add);

        categorySearchCombo.setItems(
                FXCollections.observableArrayList(categoryOptions)
        );

        categorySearchCombo.setValue("ALL");

        //searchResultLabel.setText(
           //     "Εμφανίζονται όλα τα προϊόντα."
       // );

        loadMenu();
    }

    // Φόρτωση προϊόντων
    private void loadMenu() {

        List<MenuItem> items = menuItemDAO.findAll();

        menuTable.setItems(
                FXCollections.observableArrayList(items)
        );
    }

    // Προσθήκη προϊόντος
    @FXML
    private void addMenuItem() {

        MenuItem item = new MenuItem();

        String name = askText(
                "Νέο προϊόν",
                "Όνομα προϊόντος:",
                ""
        );

        if (name == null || name.isBlank()) return;

        String description = askText(
                "Νέο προϊόν",
                "Περιγραφή:",
                ""
        );

        if (description == null) return;

        String priceText = askText(
                "Νέο προϊόν",
                "Τιμή (€):",
                ""
        );

        if (priceText == null) return;

        BigDecimal price;

        try {
            price = new BigDecimal(
                    priceText.trim().replace(",", ".")
            );

            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                showMessage(
                        "Η τιμή πρέπει να είναι μεγαλύτερη από μηδέν."
                );
                return;
            }

        } catch (NumberFormatException e) {
            showMessage("Μη έγκυρη τιμή.");
            return;
        }

        Category category = chooseCategory(null);

        if (category == null) return;

        Boolean available = chooseAvailability(true);

        if (available == null) return;

        item.setItemName(name.trim());
        item.setDescription(description.trim());
        item.setPrice(price);
        item.setCategory(category);
        item.setAvailable(available);

        menuItemDAO.save(item);

        loadMenu();

        showMessage("Το προϊόν προστέθηκε.");
    }

    // Επεξεργασία προϊόντος
    @FXML
    private void editMenuItem() {

        MenuItem selected = menuTable
                .getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showMessage(
                    "Επίλεξε πρώτα ένα προϊόν από τον πίνακα."
            );
            return;
        }

        String name = askText(
                "Επεξεργασία προϊόντος",
                "Όνομα προϊόντος:",
                selected.getItemName()
        );

        if (name == null || name.isBlank()) return;

        String description = askText(
                "Επεξεργασία προϊόντος",
                "Περιγραφή:",
                selected.getDescription() == null
                        ? ""
                        : selected.getDescription()
        );

        if (description == null) return;

        String priceText = askText(
                "Επεξεργασία προϊόντος",
                "Τιμή (€):",
                selected.getPrice().toString()
        );

        if (priceText == null) return;

        BigDecimal price;

        try {
            price = new BigDecimal(
                    priceText.trim().replace(",", ".")
            );

            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                showMessage(
                        "Η τιμή πρέπει να είναι μεγαλύτερη από μηδέν."
                );
                return;
            }

        } catch (NumberFormatException e) {
            showMessage("Μη έγκυρη τιμή.");
            return;
        }

        Category currentCategory = selected.getCategory();

        Category category = chooseCategory(
                currentCategory != null
                        ? currentCategory.getCategoryName()
                        : null
        );

        if (category == null) return;

        Boolean available = chooseAvailability(
                Boolean.TRUE.equals(selected.getAvailable())
        );

        if (available == null) return;

        selected.setItemName(name.trim());
        selected.setDescription(description.trim());
        selected.setPrice(price);
        selected.setCategory(category);
        selected.setAvailable(available);

        menuItemDAO.update(selected);

        loadMenu();

        showMessage("Το προϊόν ενημερώθηκε.");
    }

    // Διαγραφή προϊόντος
    @FXML
    private void deleteMenuItem() {

        MenuItem selected = menuTable
                .getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showMessage(
                    "Επίλεξε πρώτα ένα προϊόν από τον πίνακα."
            );
            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alert.setTitle("Διαγραφή προϊόντος");

        alert.setHeaderText(
                "Διαγραφή: " + selected.getItemName()
        );

        alert.setContentText(
                "Θέλεις σίγουρα να διαγράψεις αυτό το προϊόν;"
        );

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            menuItemDAO.delete(selected.getItemId());

            loadMenu();

            showMessage("Το προϊόν διαγράφηκε.");
        }
    }

    // Εισαγωγή κειμένου
    private String askText(
            String title,
            String prompt,
            String initialValue) {

        TextInputDialog dialog =
                new TextInputDialog(initialValue);

        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(prompt);

        return dialog.showAndWait().orElse(null);
    }

    // Επιλογή κατηγορίας
    private Category chooseCategory(String initialCategory) {

        List<Category> categories = categoryDAO.findAll();

        if (categories.isEmpty()) {
            showMessage(
                    "Δεν υπάρχουν καταχωρημένες κατηγορίες."
            );
            return null;
        }

        List<String> names = categories.stream()
                .map(Category::getCategoryName)
                .toList();

        String defaultName =
                initialCategory != null
                        && names.contains(initialCategory)
                        ? initialCategory
                        : names.get(0);

        ChoiceDialog<String> dialog =
                new ChoiceDialog<>(defaultName, names);

        dialog.setTitle("Κατηγορία προϊόντος");
        dialog.setHeaderText(null);
        dialog.setContentText("Επίλεξε κατηγορία:");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty()) return null;

        return categories.stream()
                .filter(c -> c.getCategoryName()
                        .equals(result.get()))
                .findFirst()
                .orElse(null);
    }

    // Επιλογή διαθεσιμότητας
    private Boolean chooseAvailability(boolean initialValue) {

        List<String> options = List.of(
                "Διαθέσιμο",
                "Μη διαθέσιμο"
        );

        String initial = initialValue
                ? "Διαθέσιμο"
                : "Μη διαθέσιμο";

        ChoiceDialog<String> dialog =
                new ChoiceDialog<>(initial, options);

        dialog.setTitle("Διαθεσιμότητα");
        dialog.setHeaderText(null);
        dialog.setContentText("Επίλεξε διαθεσιμότητα:");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty()) return null;

        return result.get().equals("Διαθέσιμο");
    }

    // Εμφάνιση μηνύματος
    private void showMessage(String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle("Restaurant Manager");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    // Αναζήτηση προϊόντων ανά κατηγορία
    @FXML
    private void searchByCategory() {

        String category = categorySearchCombo.getValue();

        if (category == null) {
            showMessage("Επίλεξε κατηγορία.");
            return;
        }

        List<MenuItem> results;

        if (category.equals("ALL")) {
            results = menuItemDAO.findAll();
        } else {
            results = menuItemDAO.findByCategory(category);
        }

        menuTable.setItems(
                FXCollections.observableArrayList(results)
        );

        //searchResultLabel.setText(
          //      "Βρέθηκαν " + results.size() + " προϊόντα."
       // );
    }

    // Καθαρισμός αναζήτησης
    @FXML
    private void clearCategorySearch() {

        categorySearchCombo.setValue("ALL");

        loadMenu();

        //searchResultLabel.setText(
          //      "Εμφανίζονται όλα τα προϊόντα."
       // );
    }
}
