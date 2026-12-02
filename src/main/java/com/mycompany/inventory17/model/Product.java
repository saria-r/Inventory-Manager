package com.mycompany.inventory17.model;

import java.util.HashMap;

public class Product {
    private String name;
    private HashMap<Item, Integer> requiredItems;
    private int quantity;
    
    public Product(String name) {
        this.name = name;
        this.requiredItems = new HashMap<>();
        this.quantity = 0;
    }
    
    public String getName() { return name; }
    public HashMap<Item, Integer> getRequiredItems() { 
        return new HashMap<>(requiredItems); 
    }
    public int getQuantity() { return quantity; }
    
    public void setName(String name) { this.name = name; }
    
    public void addRequiredItem(Item item, int quantity) {
        if (item != null && quantity > 0) {
            requiredItems.put(item, quantity);
        }
    }
    
    public void removeRequiredItem(Item item) {
        requiredItems.remove(item);
    }
    
    public void addQuantity(int amount) {
        if (amount > 0) {
            quantity += amount;
        }
    }
    
    public void reduceQuantity(int amount) {
        if (amount > 0 && amount <= quantity) {
            quantity -= amount;
        }
    }
    
    public boolean checkMaterials(int quantity) {
        for (Item item : requiredItems.keySet()) {
            int needed = requiredItems.get(item) * quantity;
            if (!item.hasEnough(needed)) {
                return false;
            }
        }
        return true;
    }
    
    public boolean reserveMaterials(int quantity) {
        if (!checkMaterials(quantity)) {
            return false;
        }
        
        HashMap<Item, Integer> reserved = new HashMap<>();
        for (Item item : requiredItems.keySet()) {
            int needed = requiredItems.get(item) * quantity;
            if (item.reserve(needed)) {
                reserved.put(item, needed);
            } else {
                for (Item reservedItem : reserved.keySet()) {
                    reservedItem.releaseReservation(reserved.get(reservedItem));
                }
                return false;
            }
        }
        return true;
    }
    
    public boolean consumeMaterials(int quantity) throws InterruptedException {
        for (Item item : requiredItems.keySet()) {
            int needed = requiredItems.get(item) * quantity;
            if (!item.consume(needed)) {
                return false;
            }
        }
        return true;
    }
    
    public void releaseMaterials(int quantity) {
        for (Item item : requiredItems.keySet()) {
            int needed = requiredItems.get(item) * quantity;
            item.releaseReservation(needed);
        }
    }
    
    public double calculateCost(int quantity) {
        double total = 0;
        for (Item item : requiredItems.keySet()) {
            total += item.getPrice()*requiredItems.get(item)*quantity;
        }
        return total;
    }
}