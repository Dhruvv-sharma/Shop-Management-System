package com.shop.management.controllers;

import com.shop.management.database.DBHelper;
import com.shop.management.models.Product;
import com.shop.management.utils.DailySalesReport;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AdminController {

    @FXML
    private TableView<Product> productTable;
    @FXML
    private TableColumn<Product, Integer> colId;
    @FXML
    private TableColumn<Product, String> colName;
    @FXML
    private TableColumn<Product, String> colCategory;
    @FXML
    private TableColumn<Product, Double> colPrice;
    @FXML
    private TableColumn<Product, Integer> colQty;
    @FXML
    private TableColumn<Product, Integer> colReorder;

    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> categoryFilter;

    @FXML
    private TextField nameField, categoryField, priceField, qtyField, reorderField;
    @FXML
    private Button addButton, updateButton, deleteButton;
    @FXML
    private Label messageLabel;

    private ObservableList<Product> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colId.setCellValueFactory(cell -> cell.getValue().productIdProperty().asObject());
        colName.setCellValueFactory(cell -> cell.getValue().nameProperty());
        colCategory.setCellValueFactory(cell -> cell.getValue().categoryProperty());
        colPrice.setCellValueFactory(cell -> cell.getValue().priceProperty().asObject());
        colQty.setCellValueFactory(cell -> cell.getValue().quantityProperty().asObject());
        colReorder.setCellValueFactory(cell -> cell.getValue().reorderLevelProperty().asObject());

        productTable.setItems(data);

        loadProducts();
        populateCategoryFilter();

        productTable.setOnMouseClicked((MouseEvent event) -> {
            Product p = productTable.getSelectionModel().getSelectedItem();
            if (p != null) {
                nameField.setText(p.getName());
                categoryField.setText(p.getCategory());
                priceField.setText(String.valueOf(p.getPrice()));
                qtyField.setText(String.valueOf(p.getQuantity()));
                reorderField.setText(String.valueOf(p.getReorderLevel()));
            }
        });

        // low stock highlighting
        productTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else {
                    if (item.getQuantity() <= item.getReorderLevel()) {
                        setStyle("-fx-background-color: rgba(255,150,150,0.5);");
                    } else {
                        setStyle("");
                    }
                }
            }
        });
    }

    private void populateCategoryFilter() {
        List<String> cats = DBHelper.getAllProducts().stream()
                .map(Product::getCategory)
                .distinct()
                .collect(Collectors.toList());
        categoryFilter.getItems().setAll(cats);
    }

    private void loadProducts() {
        data.setAll(DBHelper.getAllProducts());
    }

    @FXML
    private void handleSearch() {
        String q = searchField.getText().trim().toLowerCase();
        String cat = categoryFilter.getValue();
        List<Product> all = DBHelper.getAllProducts();
        List<Product> filtered = all.stream()
                .filter(p -> (q.isEmpty() || p.getName().toLowerCase().contains(q)) &&
                        (cat == null || cat.isEmpty() || p.getCategory().equals(cat)))
                .collect(Collectors.toList());
        data.setAll(filtered);
    }

    @FXML
    private void handleRefresh() {
        searchField.clear();
        categoryFilter.setValue(null);
        loadProducts();
    }

    @FXML
    private void handleAdd() {
        try {
            String name = nameField.getText().trim();
            String category = categoryField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());
            int reorder = Integer.parseInt(reorderField.getText().trim());

            Product p = new Product(0, name, category, price, qty, reorder);
            DBHelper.insertProduct(p);

            messageLabel.setText("Product added successfully!");
            clearForm();
            loadProducts();
            populateCategoryFilter();
        } catch (Exception e) {
            messageLabel.setText("Invalid input!");
        }
    }

    @FXML
    private void handleLogout() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/login.fxml"));
            javafx.scene.Parent root = loader.load();

            // get current window
            javafx.stage.Stage stage = (javafx.stage.Stage) productTable.getScene().getWindow();

            // load login page
            stage.setScene(new javafx.scene.Scene(root));

            stage.setTitle("Shop Login");

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error during logout!");
        }
    }
    @FXML
private void handleManageUsers() {
    try {
        Parent root = FXMLLoader.load(getClass().getResource("/manage_users.fxml"));
        Stage stage = (Stage) productTable.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("Manage Users");
    } catch (Exception e) {
        e.printStackTrace();
        messageLabel.setText("Failed to load Manage Users!");
    }
}


    @FXML
    private void handleUpdate() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Select a product to update.");
            return;
        }

        try {
            selected.setName(nameField.getText().trim());
            selected.setCategory(categoryField.getText().trim());
            selected.setPrice(Double.parseDouble(priceField.getText().trim()));
            selected.setQuantity(Integer.parseInt(qtyField.getText().trim()));
            selected.setReorderLevel(Integer.parseInt(reorderField.getText().trim()));

            DBHelper.updateProduct(selected);

            messageLabel.setText("Product updated.");
            clearForm();
            loadProducts();
        } catch (Exception e) {
            messageLabel.setText("Invalid input.");
        }
    }

    @FXML
    private void handleDelete() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Select a product to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete selected product?", ButtonType.YES, ButtonType.NO);

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {

                DBHelper.deleteProduct(selected.getProductId());
                DBHelper.fixProductIds(); // <-- 🔥 MAIN FIX FOR ID AUTO-RESET

                messageLabel.setText("Product deleted & IDs fixed.");
                clearForm();
                loadProducts();
                populateCategoryFilter();
            }
        });
    }
    private void showAlert(String title, String message) {
    Alert a = new Alert(Alert.AlertType.INFORMATION);
    a.setTitle(title);
    a.setHeaderText(null);
    a.setContentText(message);
    a.show();
}


@FXML
private void handleViewSales() {

    String today = new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());

    List<Map<String, Object>> data = DBHelper.getDailySales(today);

    if (data.isEmpty()) {
        showAlert("No Sales", "No sales found for today.");
        return;
    }

    String path = DailySalesReport.generateDailyReport(today, data);

    showAlert("Report Generated", "Daily Report saved at:\n" + path);
}





    private void clearForm() {
        nameField.clear();
        categoryField.clear();
        priceField.clear();
        qtyField.clear();
        reorderField.clear();
    }
}
