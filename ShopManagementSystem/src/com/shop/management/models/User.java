package com.shop.management.models;

import javafx.beans.property.*;

public class User {

    private IntegerProperty id;
    private StringProperty username;
    private StringProperty role;

    public User(int id, String username, String role) {
        this.id = new SimpleIntegerProperty(id);
        this.username = new SimpleStringProperty(username);
        this.role = new SimpleStringProperty(role);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getUsername() { return username.get(); }
    public StringProperty usernameProperty() { return username; }

    public String getRole() { return role.get(); }
    public StringProperty roleProperty() { return role; }
}
