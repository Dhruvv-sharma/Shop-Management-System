package com.shop.management.models;

import javafx.beans.property.*;

public class Product {

    private IntegerProperty productId;
    private StringProperty name;
    private StringProperty category;
    private DoubleProperty price;
    private IntegerProperty quantity;
    private IntegerProperty reorderLevel;

    public Product(int productId, String name, String category, double price, int quantity, int reorderLevel) {
        this.productId = new SimpleIntegerProperty(productId);
        this.name = new SimpleStringProperty(name);
        this.category = new SimpleStringProperty(category);
        this.price = new SimpleDoubleProperty(price);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.reorderLevel = new SimpleIntegerProperty(reorderLevel);
    }

    // Getters
    public int getProductId() { return productId.get(); }
    public String getName() { return name.get(); }
    public String getCategory() { return category.get(); }
    public double getPrice() { return price.get(); }
    public int getQuantity() { return quantity.get(); }
    public int getReorderLevel() { return reorderLevel.get(); }

    // Setters
    public void setProductId(int id) { productId.set(id); }
    public void setName(String n) { name.set(n); }
    public void setCategory(String c) { category.set(c); }
    public void setPrice(double p) { price.set(p); }
    public void setQuantity(int q) { quantity.set(q); }
    public void setReorderLevel(int r) { reorderLevel.set(r); }

    // Properties for JavaFX TableView
    public IntegerProperty productIdProperty() { return productId; }
    public StringProperty nameProperty() { return name; }
    public StringProperty categoryProperty() { return category; }
    public DoubleProperty priceProperty() { return price; }
    public IntegerProperty quantityProperty() { return quantity; }
    public IntegerProperty reorderLevelProperty() { return reorderLevel; }
}
