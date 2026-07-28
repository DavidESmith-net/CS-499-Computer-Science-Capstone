package com.example.cs360_projecttwo_davidsmith_inventoryapp;

public class InventoryItem {
    private int id;
    private String name;
    private int quantity;

    // Constructor
    public InventoryItem(int id, String name, int quantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
}
