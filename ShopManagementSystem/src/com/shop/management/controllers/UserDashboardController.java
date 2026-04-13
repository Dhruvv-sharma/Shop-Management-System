package com.shop.management.controllers;

import com.shop.management.database.DBHelper;
import com.shop.management.models.CartItem;
import com.shop.management.models.Product;
import com.shop.management.utils.BillGenerator;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.File;
import java.util.*;

public class UserDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label totalLabel;
    @FXML private Label messageLabel;

    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, Integer> colId;
    @FXML private TableColumn<Product, String> colName;
    @FXML private TableColumn<Product, String> colCategory;
    @FXML private TableColumn<Product, Double> colPrice;
    @FXML private TableColumn<Product, Integer> colQty;

    @FXML private TextField searchField;
    @FXML private TextField customerNameField;

    @FXML private ComboBox<String> categoryFilter;

    @FXML private ListView<String> cartList;

    private ObservableList<Product> products = FXCollections.observableArrayList();
    private List<CartItem> cart = new ArrayList<>();

    // ✔ Will store the path of last generated PDF
    private String lastGeneratedBillPath = null;

    @FXML
    public void initialize() {

        colId.setCellValueFactory(c -> c.getValue().productIdProperty().asObject());
        colName.setCellValueFactory(c -> c.getValue().nameProperty());
        colCategory.setCellValueFactory(c -> c.getValue().categoryProperty());
        colPrice.setCellValueFactory(c -> c.getValue().priceProperty().asObject());
        colQty.setCellValueFactory(c -> c.getValue().quantityProperty().asObject());

        productTable.setItems(products);
        customerNameField.setText("");

        loadProducts();
        populateCategoryFilter();

        totalLabel.setText("₹0.00");
    }

    public void setUsername(String user) {
        welcomeLabel.setText("Welcome, " + user);
    }

    private void loadProducts() {
        products.setAll(DBHelper.getAllProducts());
    }

    private void populateCategoryFilter() {
        categoryFilter.getItems().clear();
        DBHelper.getAllProducts().stream()
                .map(Product::getCategory)
                .distinct()
                .forEach(categoryFilter.getItems()::add);
    }

    // ==========================================================
    @FXML
    private void handleSearch() {
        String q = searchField.getText().toLowerCase();
        String category = categoryFilter.getValue();

        List<Product> filtered = DBHelper.getAllProducts().stream()
                .filter(p -> p.getName().toLowerCase().contains(q))
                .filter(p -> category == null || p.getCategory().equals(category))
                .toList();

        products.setAll(filtered);
    }

    @FXML
    private void handleRefresh() {
        searchField.clear();
        categoryFilter.setValue(null);
        loadProducts();
    }

    // ==========================================================
    // ✔ ADD TO CART
    // ==========================================================
   @FXML
private void handleAddToCart() {
    Product selected = productTable.getSelectionModel().getSelectedItem();
    if (selected == null) {
        showAlert("No Product Selected", "Please select a product first.");
        return;
    }

    int available = selected.getQuantity(); // quantity in shop

    // 🔍 Check if already in cart
    for (CartItem item : cart) {
        if (item.getProduct().getProductId() == selected.getProductId()) {

            if (item.getQuantity() >= available) {
                showAlert("Out of Stock",
                        "Only " + available + " items are available in stock.");
                return;
            }

            item.setQuantity(item.getQuantity() + 1);
            refreshCartView();
            return;
        }
    }

    // If adding first time
    if (available <= 0) {
        showAlert("Out of Stock", "This product is not available.");
        return;
    }

    cart.add(new CartItem(selected, 1));
    refreshCartView();
}

    // ==========================================================
    // ✔ REMOVE FROM CART
    // ==========================================================
    @FXML
    private void handleRemoveFromCart() {
        String selectedLine = cartList.getSelectionModel().getSelectedItem();
        if (selectedLine == null) return;

        CartItem toRemove = null;

        for (CartItem item : cart) {
            if (selectedLine.contains(item.getProduct().getName())) {
                toRemove = item;
                break;
            }
        }

        if (toRemove != null) {
            cart.remove(toRemove);
            refreshCartView();
        }
    }

    // ==========================================================
    // ✔ GENERATE BILL — DB SAVE + PDF + Store Path
    // ==========================================================
   
    @FXML
private void handleGenerateBill() {

    // ⭐ FIXED: Read name properly
    String customerName = customerNameField.getText();
    
    if (customerName == null || customerName.trim().isEmpty()) {
        showAlert("Missing Name", "Please enter customer name.");
        return;   // ⛔ Bill will NOT generate without name
    }

    if (cart.isEmpty()) {
        showAlert("Cart Empty", "Add at least 1 item before generating bill.");
        return;
    }

    double total = cart.stream().mapToDouble(CartItem::getTotal).sum();

    int saleId = DBHelper.insertSale(total, customerNameField.getText());




    for (CartItem item : cart) {
        DBHelper.insertSaleItem(
                saleId,
                item.getProduct().getProductId(),
                item.getQuantity(),
                item.getProduct().getPrice()
        );
       // Validate stock again before reducing
if (item.getQuantity() > item.getProduct().getQuantity()) {
    showAlert("Stock Error", 
        "Not enough stock for " + item.getProduct().getName());
    return;
}

DBHelper.reduceStock(item.getProduct().getProductId(), item.getQuantity());
 
    }

    // ⭐ Pass customer name to PDF
    lastGeneratedBillPath = BillGenerator.generateInvoicePDF(
            saleId,
            convertCartToMap(),
            total,
            customerName
    );

    showAlert("Success", "Bill generated!\nSaved at:\n" + lastGeneratedBillPath);

    // ⭐ Clear after bill
    cart.clear();
    cartList.getItems().clear();
    customerNameField.clear();  // <- THIS will remove name after generating bill
    loadProducts();
    refreshCartView();
}


    private Map<Product, Integer> convertCartToMap() {
        Map<Product, Integer> map = new LinkedHashMap<>();
        for (CartItem item : cart) {
            map.put(item.getProduct(), item.getQuantity());
        }
        return map;
    }
    // ==========================================================
// REFRESH CART VIEW
// ==========================================================
private void refreshCartView() {
    cartList.getItems().clear();

    double total = 0;

    for (CartItem item : cart) {
        cartList.getItems().add(
            item.getProduct().getName() +
            " x " + item.getQuantity() +
            " = Rs. " + item.getTotal()

        );

        total += item.getTotal();
    }

    totalLabel.setText("₹" + total);
}


    // ==========================================================
    // ❤️ NEW: OPEN LAST GENERATED BILL
    // ==========================================================
    @FXML
    private void handleOpenBill() {

        if (lastGeneratedBillPath == null) {
            showAlert("Error", "You have not generated any bill yet!");
            return;
        }

        try {
            File f = new File(lastGeneratedBillPath);

            if (!f.exists()) {
                showAlert("Error", "Bill file not found!");
                return;
            }

            java.awt.Desktop.getDesktop().open(f);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Unable to open the bill!");
        }
    }

    // ==========================================================
    // ✔ LOGOUT
    // ==========================================================
    @FXML
    private void handleLogout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/login.fxml"));
            Stage stage = (Stage) productTable.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.show();
    }
}
