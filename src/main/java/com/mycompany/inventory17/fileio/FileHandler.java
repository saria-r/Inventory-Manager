package com.mycompany.inventory17.fileio;

import com.mycompany.inventory17.model.*;
import com.mycompany.inventory17.enums.*;
import com.mycompany.inventory17.exceptions.InventoryException;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class FileHandler {
    
    public static ArrayList<Item> readItems() throws InventoryException {
        ArrayList<Item> items = new ArrayList<>();
        File file = new File("data/items.csv");
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;
                String[] parts = line.split(",");
                try {
                    if (parts.length < 5) {
                        throw new InventoryException("expected 5 fields but found " + parts.length);
                    }
                    String name = parts[0].trim();
                    String category = parts[1].trim();
                    double price = Double.parseDouble(parts[2].trim());
                    int quantity = Integer.parseInt(parts[3].trim());
                    int minQuantity = Integer.parseInt(parts[4].trim());
                    
                    if (price < 0) throw new InventoryException("negative price for item: " + name);
                    if (quantity < 0) throw new InventoryException("negative quantity for item: " + name);
                    if (minQuantity < 0) throw new InventoryException("negative min quantity for item: " + name);
                    
                    items.add(new Item(name, category, price, quantity, minQuantity));
                } catch (Exception e) {
                    // Skip only the bad row so one typo doesn't wipe out the whole inventory
                    logError("Skipped items.csv line " + lineNumber + " (" + line.trim() + "): " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new InventoryException("Error reading items: " + e.getMessage(), e);
        }
        return items;
    }
    
    public static void writeItems(ArrayList<Item> items) throws InventoryException {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdir();
            }
            
            PrintWriter writer = new PrintWriter(new FileWriter("data/items.csv"));
            for (Item item : items) {
                writer.println(item.getName() + "," + item.getCategory() + "," + 
                             item.getPrice() + "," + item.getTotalQuantity() + "," + 
                             item.getMinQuantity());
            }
            writer.close();
        } catch (Exception e) {
            throw new InventoryException("Error writing items", e);
        }
    }
    
    public static ArrayList<Product> readProducts(ArrayList<Item> allItems) throws InventoryException {
        ArrayList<Product> products = new ArrayList<>();
        try {
            File file = new File("data/products.csv");
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String name = parts[0];
                    Product product = new Product(name);
                    if (!parts[1].isEmpty()) {
                        String[] itemPairs = parts[1].split(";");
                        for (String pair : itemPairs) {
                            String[] itemData = pair.split(":");
                            if (itemData.length == 2) {
                                String itemName = itemData[0];
                                int quantity = Integer.parseInt(itemData[1]);
                                if (quantity <= 0) throw new InventoryException("Invalid quantity for product material");
                                
                                boolean found = false;
                                for (Item item : allItems) {
                                    if (item.getName().equals(itemName)) {
                                        product.addRequiredItem(item, quantity);
                                        found = true;
                                        break;
                                    }
                                }
                                if (!found) throw new InventoryException("Item not found for product: " + itemName);
                            }
                        }
                    }
                    if (!parts[2].isEmpty()) {
                        int quantity = Integer.parseInt(parts[2]);
                        if (quantity < 0) throw new InventoryException("Negative quantity for product: " + name);
                        product.addQuantity(quantity);
                    }
                    products.add(product);
                }
            }
            reader.close();
        } catch (Exception e) {
            throw new InventoryException("Error reading products", e);
        }
        return products;
    }
    
    public static void writeProducts(ArrayList<Product> products) throws InventoryException {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdir();
            }
            
            PrintWriter writer = new PrintWriter(new FileWriter("data/products.csv"));
            for (Product product : products) {
                StringBuilder sb = new StringBuilder();
                sb.append(product.getName()).append(",");
                for (Item item : product.getRequiredItems().keySet()) {
                    sb.append(item.getName()).append(":").append(product.getRequiredItems().get(item)).append(";");
                }
                if (sb.charAt(sb.length() - 1) == ';') {
                    sb.deleteCharAt(sb.length() - 1);
                }
                sb.append(",").append(product.getQuantity());
                writer.println(sb.toString());
            }
            writer.close();
        } catch (Exception e) {
            throw new InventoryException("Error writing products", e);
        }
    }
    
    public static ArrayList<ProductLine> readLines() throws InventoryException {
        ArrayList<ProductLine> lines = new ArrayList<>();
        try {
            File file = new File("data/lines.csv");
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    String name = parts[0];
                    LineStatus status = LineStatus.valueOf(parts[1]);
                    int id = Integer.parseInt(parts[2]);
                    int totalTasks = Integer.parseInt(parts[3]);
                    int completedTasks = Integer.parseInt(parts[4]);
                    double efficiency = Double.parseDouble(parts[5]);
                    ProductLine pl = new ProductLine(id, name, totalTasks, completedTasks, efficiency);
                    pl.setStatus(status);
                    lines.add(pl);
                }
            }
            reader.close();
        } catch (Exception e) {
            throw new InventoryException("Error reading lines", e);
        }
        return lines;
    }
    
    public static void writeLines(ArrayList<ProductLine> lines) throws InventoryException {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdir();
            }
            
            PrintWriter writer = new PrintWriter(new FileWriter("data/lines.csv"));
            for (ProductLine line : lines) {
                writer.println(line.getName() + "," + line.getStatus() + "," + line.getId() + "," + 
                             line.getTotalTasks() + "," + line.getCompletedTasks() + "," + 
                             String.format("%.1f", line.getEfficiency()));
            }
            writer.close();
        } catch (Exception e) {
            throw new InventoryException("Error writing lines", e);
        }
    }
    
    public static ArrayList<Task> readTasks(ArrayList<Product> products, ArrayList<ProductLine> lines) throws InventoryException {
        ArrayList<Task> tasks = new ArrayList<>();
        try {
            File file = new File("data/tasks.csv");
            if (!file.exists()) return tasks;
            
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 8) {
                    int id = Integer.parseInt(parts[0]);
                    String productName = parts[1];
                    int quantity = Integer.parseInt(parts[2]);
                    String customer = parts[3];
                    TaskStatus status = TaskStatus.valueOf(parts[4]);
                    LocalDate endDate = LocalDate.parse(parts[5]);
                    String lineName = parts[6];
                    double completionPercentage = Double.parseDouble(parts[7]);
                    
                    Product product = null;
                    for (Product p : products) {
                        if (p.getName().equals(productName)) {
                            product = p;
                            break;
                        }
                    }
                    
                    if (product != null) {
                        Task task = new Task(id, product, quantity, customer, endDate, status, completionPercentage, lineName);
                        
                        if (status == TaskStatus.RUNNING || status == TaskStatus.PREPARING) {
                            status = TaskStatus.PENDING;
                        }
                        
                        if (status == TaskStatus.WAITING || status == TaskStatus.DELAYED) {
                            task.setStatus(status);
                          
                        } else if (status == TaskStatus.COMPLETED) {
                            task.setStatus(TaskStatus.COMPLETED);
                            task.setCompletionPercentage(100.0);
                        } else if (status == TaskStatus.PENDING) {
                            task.setStatus(TaskStatus.PENDING);
                        }
                        
                        tasks.add(task);
                        Task.setNextId(Math.max(Task.getNextId(), id + 1));
                    }
                }
            }
            reader.close();
        } catch (Exception e) {
            throw new InventoryException("Error reading tasks", e);
        }
        return tasks;
    }
    
    public static void writeTasks(ArrayList<Task> tasks) throws InventoryException {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdir();
            }
            
            PrintWriter writer = new PrintWriter(new FileWriter("data/tasks.csv"));
            for (Task task : tasks) {
                writer.println(task.getId() + "," + task.getProduct().getName() + "," + 
                             task.getQuantity() + "," + task.getCustomer() + "," + 
                             task.getStatus() + "," + task.getEndDate() + "," + 
                             task.getAssignedLineName() + "," + String.format("%.1f", task.getCompletionPercentage()));
            }
            writer.close();
        } catch (Exception e) {
            throw new InventoryException("Error writing tasks", e);
        }
    }
    
    public static void saveNotes(String notes) throws InventoryException {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdir();
            }
            
            PrintWriter writer = new PrintWriter(new FileWriter("data/notes.txt", true));
            writer.println(java.time.LocalDateTime.now() + ": " + notes);
            writer.close();
        } catch (Exception e) {
            throw new InventoryException("Error saving notes", e);
        }
    }
    
    public static String readNotes() throws InventoryException {
        StringBuilder notes = new StringBuilder();
        try {
            File file = new File("data/notes.txt");
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line;
                while ((line = reader.readLine()) != null) {
                    notes.append(line).append("\n");
                }
                reader.close();
            }
        } catch (Exception e) {
            throw new InventoryException("Error reading notes", e);
        }
        return notes.toString();
    }
    
    public static ArrayList<String[]> readUsers() throws InventoryException {
        ArrayList<String[]> users = new ArrayList<>();
        try {
            File file = new File("data/users.csv");
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    users.add(parts);
                }
            }
            reader.close();
        } catch (Exception e) {
            throw new InventoryException("Error reading users", e);
        }
        return users;
    }
    
    public static void logError(String errorMessage) {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdir();
            }
            
            PrintWriter writer = new PrintWriter(new FileWriter("data/error.txt", true));
            writer.println(java.time.LocalDateTime.now() + ": " + errorMessage);
            writer.close();
        } catch (Exception e) {
            System.err.println("Failed to write to error log: " + e.getMessage());
        }
    }
    
    public static void generateReport(String filename, String content) throws InventoryException {
        try {
            File reportsDir = new File("data/reports");
            if (!reportsDir.exists()) {
                reportsDir.mkdir();
            }
            
            PrintWriter writer = new PrintWriter(new FileWriter("data/reports/" + filename));
            writer.println(content);
            writer.close();
        } catch (Exception e) {
            throw new InventoryException("Error generating report", e);
        }
    }
}