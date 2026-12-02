package com.mycompany.inventory17.model;

public class Item {
    private String name;
    private String category;
    private double price;
    private int availableQuantity;
    private int minQuantity;
    private int reservedQuantity;
    
    public Item(String name, String category, double price, int availableQuantity, int minQuantity) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.availableQuantity = availableQuantity;
        this.minQuantity = minQuantity;
        this.reservedQuantity = 0;
    }
    
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getAvailableQuantity() { return availableQuantity - reservedQuantity; }
    public int getTotalQuantity() { return availableQuantity; }
    public int getMinQuantity() { return minQuantity; }
    public int getReservedQuantity() { return reservedQuantity; }
    
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price) { 
        if (price >= 0) this.price = price; 
    }
    
    public void setMinQuantity(int min) { 
        if (min >= 0) this.minQuantity = min; 
    }
    
    public synchronized boolean reserve(int amount) {
        if (amount <= 0) return false;
        if (getAvailableQuantity() >= amount) {
            reservedQuantity += amount;
            return true;
        }
        return false;
    }
    
    public synchronized boolean releaseReservation(int amount) {
        if (amount <= 0) return false;
        if (reservedQuantity >= amount) {
            reservedQuantity -= amount;
            return true;
        }
        return false;
    }
    
    public synchronized boolean consume(int amount) throws InterruptedException {
        boolean done=false;
        while (availableQuantity < amount) {
            wait();
        }
        availableQuantity -= amount;
        done=true;
        return done;
    }
    
    public synchronized boolean reduceQuantity(int amount) {
        if (amount <= 0) return false;
        if (availableQuantity >= amount) {
            availableQuantity -= amount;
            return true;
        }
        return false;
    }
    
    public synchronized void setTotalQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        if (quantity < reservedQuantity) {
            throw new IllegalArgumentException("Quantity cannot be lower than the "
                    + reservedQuantity + " units reserved by tasks");
        }
        availableQuantity = quantity;
        notifyAll();
    }
    
    public synchronized void addQuantity(int amount) {
        if (amount > 0) {
            availableQuantity += amount;
            notifyAll();
        }
    }
    
    public boolean isLowStock() {
        return getAvailableQuantity() <= minQuantity;
    }
    
    public boolean isOutOfStock() {
        return availableQuantity == 0;
    }
    
    public boolean hasEnough(int amount) {
        return getAvailableQuantity() >= amount;
    }
}