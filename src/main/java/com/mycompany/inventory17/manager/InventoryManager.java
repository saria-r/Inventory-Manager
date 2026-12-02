package com.mycompany.inventory17.manager;

import com.mycompany.inventory17.model.*;
import com.mycompany.inventory17.exceptions.InventoryException;
import com.mycompany.inventory17.fileio.FileHandler;
import java.util.ArrayList;
import java.util.HashMap;

public class InventoryManager {
    private ArrayList<Item> items;
    private ArrayList<Product> products;
    private HashMap<String, Item> itemMap;
    private HashMap<String, Product> productMap;
    private boolean dataChanged;
    
    public InventoryManager() {
        this.items = new ArrayList<>();
        this.products = new ArrayList<>();
        this.itemMap = new HashMap<>();
        this.productMap = new HashMap<>();
        this.dataChanged = false;
        loadFromFiles();
    }
    
    public void addItem(Item item) throws InventoryException {
        if (item == null) {
            throw new InventoryException("Cannot add null item");
        }
        if (item.getPrice() < 0) {
            throw new InventoryException("Price cannot be negative");
        }
        if (item.getTotalQuantity() < 0) {
            throw new InventoryException("Quantity cannot be negative");
        }
        if (item.getMinQuantity() < 0) {
            throw new InventoryException("Minimum quantity cannot be negative");
        }
        if (itemMap.containsKey(item.getName().toLowerCase())) {
            throw new InventoryException("Item with this name already exists");
        }
        
        items.add(item);
        itemMap.put(item.getName().toLowerCase(), item);
        dataChanged = true;
        saveAllData();
    }
    
   public void updateItem(String oldName, Item updatedItem) throws InventoryException {
        if (updatedItem == null) {
            throw new InventoryException("Cannot update null item");
        }
        if (updatedItem.getPrice() < 0) {
            throw new InventoryException("Price cannot be negative");
        }
        if (updatedItem.getTotalQuantity() < 0) {
            throw new InventoryException("Quantity cannot be negative");
        }
        if (updatedItem.getMinQuantity() < 0) {
            throw new InventoryException("Minimum quantity cannot be negative");
        }
        
    Item existingItem = itemMap.get(oldName.toLowerCase());
    if (existingItem == null) throw new InventoryException("Item not found");

    synchronized(existingItem) {
        try {
            existingItem.setTotalQuantity(updatedItem.getTotalQuantity());
        } catch (IllegalArgumentException e) {
            throw new InventoryException(e.getMessage());
        }
        existingItem.setPrice(updatedItem.getPrice());
        existingItem.setMinQuantity(updatedItem.getMinQuantity());
    }

    if (!oldName.equalsIgnoreCase(updatedItem.getName())) {
        itemMap.remove(oldName.toLowerCase());
        itemMap.put(updatedItem.getName().toLowerCase(), existingItem);
    }

    dataChanged = true;
    saveAllData();
}

    public boolean removeItem(String itemName) {
        Item item = itemMap.get(itemName.toLowerCase());
        if (item != null) {
            items.remove(item);
            itemMap.remove(itemName.toLowerCase());
            dataChanged = true;
            saveAllData();
            return true;
        }
        return false;
    }
    
    public Item getItem(String name) {
        return itemMap.get(name.toLowerCase());
    }
    
    public ArrayList<Item> getAllItems() {
        return new ArrayList<>(items);
    }
    
    public ArrayList<Item> getLowStockItems() {
        ArrayList<Item> lowStock = new ArrayList<>();
        for (Item item : items) {
            if (item.isLowStock()) {
                lowStock.add(item);
            }
        }
        return lowStock;
    }
    
    public ArrayList<Item> getOutOfStockItems() {
        ArrayList<Item> outOfStock = new ArrayList<>();
        for (Item item : items) {
            if (item.isOutOfStock()) {
                outOfStock.add(item);
            }
        }
        return outOfStock;
    }
    
    public ArrayList<Item> searchItems(String keyword) {
        ArrayList<Item> results = new ArrayList<>();
        keyword = keyword.toLowerCase();
        for (Item item : items) {
            if (item.getName().toLowerCase().contains(keyword) ||
                item.getCategory().toLowerCase().contains(keyword)) {
                results.add(item);
            }
        }
        return results;
    }
    
    public void addProduct(Product product) throws InventoryException {
        if (product == null) {
            throw new InventoryException("Cannot add null product");
        }
        if (product.getQuantity() < 0) {
            throw new InventoryException("Product quantity cannot be negative");
        }
        if (productMap.containsKey(product.getName().toLowerCase())) {
            throw new InventoryException("Product with this name already exists");
        }
        if (product.getRequiredItems().isEmpty()) {
            throw new InventoryException("Product must have at least one required material");
        }
        
        products.add(product);
        productMap.put(product.getName().toLowerCase(), product);
        dataChanged = true;
        saveAllData();
    }
    
    public void updateProduct(String oldName, Product product) throws InventoryException {
        if (product == null) {
            throw new InventoryException("Cannot update null product");
        }
        if (product.getQuantity() < 0) {
            throw new InventoryException("Product quantity cannot be negative");
        }
        if (product.getRequiredItems().isEmpty()) {
            throw new InventoryException("Product must have at least one required material");
        }
        
        Product oldProduct = productMap.get(oldName.toLowerCase());
        if (oldProduct != null) {
            products.remove(oldProduct);
            productMap.remove(oldName.toLowerCase());
        }
        
        if (!product.getName().equalsIgnoreCase(oldName) && productMap.containsKey(product.getName().toLowerCase())) {
            throw new InventoryException("Product with this name already exists");
        }
        
        products.add(product);
        productMap.put(product.getName().toLowerCase(), product);
        dataChanged = true;
        saveAllData();
    }
    
    public boolean removeProduct(String productName) {
        Product product = productMap.get(productName.toLowerCase());
        if (product != null) {
            products.remove(product);
            productMap.remove(productName.toLowerCase());
            dataChanged = true;
            saveAllData();
            return true;
        }
        return false;
    }
    
    public Product getProduct(String name) {
        return productMap.get(name.toLowerCase());
    }
    
    public ArrayList<Product> getAllProducts() {
        return new ArrayList<>(products);
    }
    
    private void loadFromFiles() {
        try {
            ArrayList<Item> loadedItems = FileHandler.readItems();
            items.addAll(loadedItems);
            for (Item item : loadedItems) {
                itemMap.put(item.getName().toLowerCase(), item);
            }
            ArrayList<Product> loadedProducts = FileHandler.readProducts(items);
            products.addAll(loadedProducts);
            for (Product product : loadedProducts) {
                productMap.put(product.getName().toLowerCase(), product);
            }
        } catch (Exception e) {
            FileHandler.logError("Error loading from files: " + e.getMessage());
        }
    }
    
    public void saveAllData() {
        try {
            FileHandler.writeItems(items);
            FileHandler.writeProducts(products);
            dataChanged = false;
        } catch (Exception e) {
            FileHandler.logError("Error saving data: " + e.getMessage());
        }
    }
    
    public void generateInventoryReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== INVENTORY REPORT ===\n\n");
        report.append("Date: ").append(java.time.LocalDate.now()).append("\n");
        report.append("Total Items: ").append(items.size()).append("\n");
        report.append("Total Products: ").append(products.size()).append("\n\n");
        
        report.append("Low Stock Items:\n");
        for (Item item : getLowStockItems()) {
            report.append("  ").append(item.getName()).append(": ").append(item.getAvailableQuantity())
                  .append(" left (Min: ").append(item.getMinQuantity()).append(")\n");
        }
        
        report.append("\nOut of Stock Items:\n");
        for (Item item : getOutOfStockItems()) {
            report.append("  ").append(item.getName()).append("\n");
        }
        
        report.append("\nAll Items:\n");
        for (Item item : items) {
            report.append("  ").append(item.getName()).append(": ").append(item.getAvailableQuantity())
                  .append(" available, $").append(item.getPrice()).append("\n");
        }
        
        try {
            String filename = "inventory_report_" + java.time.LocalDate.now() + ".txt";
            FileHandler.generateReport(filename, report.toString());
        } catch (Exception e) {
            FileHandler.logError("Error generating report: " + e.getMessage());
        }
    }
    
    public boolean isDataChanged() {
        return dataChanged;
    }
}