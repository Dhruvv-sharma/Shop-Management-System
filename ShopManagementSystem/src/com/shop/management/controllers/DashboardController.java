package com.shop.management.controllers;

import com.shop.management.database.DBHelper;
import com.shop.management.models.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class DashboardController {

    @FXML private TableView<Product> table;
    @FXML private TableColumn<Product, Integer> colId;
    @FXML private TableColumn<Product, String> colName;
    @FXML private TableColumn<Product, Double> colPrice;
    @FXML private TableColumn<Product, Integer> colQty;

    @FXML private TextField nameField, priceField, qtyField;
    @FXML private Button addButton;
    @FXML private Label messageLabel;

    private ObservableList<Product> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colId.setCellValueFactory(cell -> cell.getValue().productIdProperty().asObject());
        colName.setCellValueFactory(cell -> cell.getValue().nameProperty());
        colPrice.setCellValueFactory(cell -> cell.getValue().priceProperty().asObject());
        colQty.setCellValueFactory(cell -> cell.getValue().quantityProperty().asObject());

        loadProducts();

        // ============================
        // Enter key field navigation
        // ============================

        // Press Enter in "name" → go to price
        nameField.setOnAction(e -> priceField.requestFocus());

        // Press Enter in "price" → go to quantity
        priceField.setOnAction(e -> qtyField.requestFocus());

        // Press Enter in "quantity" → click Add button
        qtyField.setOnAction(e -> addButton.fire());
    }

    private void loadProducts() {
        data.clear();
        List<Product> list = DBHelper.getAllProducts();
        data.addAll(list);
        table.setItems(data);
    }

    @FXML
    private void handleAdd() {
        try {
            String name = nameField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());

            Product p = new Product(0, name, "General", price, qty, 5);

            DBHelper.insertProduct(p);
            messageLabel.setText("Product added.");

            nameField.clear();
            priceField.clear();
            qtyField.clear();

            nameField.requestFocus();
            loadProducts();

        } catch (Exception e) {
            messageLabel.setText("Invalid input.");
        }
    }
}
