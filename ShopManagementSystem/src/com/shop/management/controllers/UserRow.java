package com.shop.management.controllers;

import javafx.beans.property.*;

public class UserRow {

    private IntegerProperty id = new SimpleIntegerProperty();
    private StringProperty username = new SimpleStringProperty();
    private StringProperty role = new SimpleStringProperty();

    public UserRow(int id, String username, String role) {
        this.id.set(id);
        this.username.set(username);
        this.role.set(role);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getUsername() { return username.get(); }
    public StringProperty usernameProperty() { return username; }

    public String getRole() { return role.get(); }
    public StringProperty roleProperty() { return role; }
}
