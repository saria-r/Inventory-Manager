package com.mycompany.inventory17.manager;

import com.mycompany.inventory17.model.*;
import com.mycompany.inventory17.enums.*;
import com.mycompany.inventory17.fileio.FileHandler;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

public class ProductionManager {
    private InventoryManager inventoryManager;
    private ArrayList<ProductLine> productionLines;
    private ArrayList<Task> allTasks;
    private HashMap<String, ProductLine> lineMap;
    private boolean running;
    private Thread waitingTasksChecker;
    private boolean dataChanged;
    
    public ProductionManager(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;
        this.productionLines = new ArrayList<>();
        this.allTasks = new ArrayList<>();
        this.lineMap = new HashMap<>();
        this.running = true;
        this.dataChanged = false;
        loadFromFiles();
    }
    
    public void addProductionLine(String name) throws Exception {
        if (lineMap.containsKey(name)) {
            throw new Exception("Production line with this name already exists");
        }
        
        int maxId = 0;
        for (ProductLine line : productionLines) {
            if (line.getId() > maxId) {
                maxId = line.getId();
            }
        }
        
        ProductLine line = new ProductLine(maxId + 1, name);
        productionLines.add(line);
        lineMap.put(name, line);
        dataChanged = true;
        saveAllData();
    }
    
    public boolean removeProductionLine(String lineName) {
        ProductLine line = lineMap.get(lineName);
        if (line != null) {
            line.stopAllTasks();
            productionLines.remove(line);
            lineMap.remove(lineName);
            dataChanged = true;
            saveAllData();
            return true;
        }
        return false;
    }
    
    public void updateLineStatus(String lineName, LineStatus status) {
        ProductLine line = lineMap.get(lineName);
        if (line != null) {
            line.setStatus(status);
            if (status != LineStatus.ACTIVE) {
                line.stopAllTasks();
            }
            dataChanged = true;
            saveAllData();
        }
    }
    
    public ArrayList<ProductLine> getAllLines() {
        return new ArrayList<>(productionLines);
    }
    
    public Task createTask(String productName, int quantity, String customer, LocalDate endDate, String lineName) throws Exception {
        Product product = inventoryManager.getProduct(productName);
        if (product == null) {
            throw new Exception("Product does not exist");
        }
        
        Task task = new Task(product, quantity, customer, endDate);
        allTasks.add(task);
        
        if (lineName != null && !lineName.isEmpty() && !lineName.equals("Auto-assign")) {
            ProductLine line = lineMap.get(lineName);
            if (line != null && line.getStatus() == LineStatus.ACTIVE) {
                if (line.assignTask(task)) {
                    dataChanged = true;
                    saveAllData();
                    return task;
                }
            }
        }
        
        for (ProductLine line : productionLines) {
            if (line.getStatus() == LineStatus.ACTIVE) {
                if (line.assignTask(task)) {
                    dataChanged = true;
                    saveAllData();
                    return task;
                }
            }
        }
        
        dataChanged = true;
        saveAllData();
        return task;
    }
    
    public void cancelTask(int taskId) {
        for (ProductLine line : productionLines) {
            if (line.cancelTask(taskId)) {
                allTasks.removeIf(t -> t.getId() == taskId);
                dataChanged = true;
                saveAllData();
                return;
            }
        }
        for (Task task : allTasks) {
            if (task.getId() == taskId) {
                if (task.getStatus() == TaskStatus.PENDING || 
                    task.getStatus() == TaskStatus.WAITING || 
                    task.getStatus() == TaskStatus.DELAYED) {
                    task.cancel();
                    allTasks.remove(task);
                    dataChanged = true;
                    saveAllData();
                }
                return;
            }
        }
    }
    
    public ArrayList<Task> getTasksByProduct(String productName) {
        ArrayList<Task> result = new ArrayList<>();
        for (Task task : allTasks) {
            if (task.getProduct().getName().equalsIgnoreCase(productName)) {
                result.add(task);
            }
        }
        return result;
    }
    
    public ArrayList<Task> getTasksByStatus(TaskStatus status) {
        ArrayList<Task> result = new ArrayList<>();
        for (Task task : allTasks) {
            if (task.getStatus() == status) {
                result.add(task);
            }
        }
        return result;
    }
    
    public ArrayList<Task> getAllTasks() {
        return new ArrayList<>(allTasks);
    }
    
    public Product getMostRequestedProduct(LocalDate from, LocalDate to) {
        HashMap<Product, Integer> productCount = new HashMap<>();
        for (Task task : allTasks) {
            if (!task.getStartDate().isBefore(from) && !task.getEndDate().isAfter(to)) {
                Product product = task.getProduct();
                int current = productCount.getOrDefault(product, 0);
                productCount.put(product, current + task.getQuantity());
            }
        }
        Product mostRequested = null;
        int maxCount = 0;
        for (Product product : productCount.keySet()) {
            int count = productCount.get(product);
            if (count > maxCount) {
                maxCount = count;
                mostRequested = product;
            }
        }
        return mostRequested;
    }
    
    private void loadFromFiles() {
        try {
            ArrayList<ProductLine> loadedLines = FileHandler.readLines();
            productionLines.addAll(loadedLines);
            for (ProductLine line : loadedLines) {
                lineMap.put(line.getName(), line);
            }
            
            ArrayList<Product> products = inventoryManager.getAllProducts();
            ArrayList<Task> loadedTasks = FileHandler.readTasks(products, productionLines);
            allTasks.addAll(loadedTasks);
            
            for (Task task : loadedTasks) {
                if (task.getAssignedLineName() != null && !task.getAssignedLineName().equals("Not assigned")) {
                    ProductLine line = lineMap.get(task.getAssignedLineName());
                    if (line != null) {
                        line.addLoadedTask(task);
                    }
                }
            }
            
        } catch (Exception e) {
            FileHandler.logError("Error loading from files: " + e.getMessage());
        }
    }
    
    public void saveAllData() {
        try {
            for (ProductLine line : productionLines) {
                line.updateEfficiency();
            }
            FileHandler.writeLines(productionLines);
            FileHandler.writeTasks(allTasks);
            dataChanged = false;
        } catch (Exception e) {
            FileHandler.logError("Error saving data: " + e.getMessage());
        }
    }
    
    /*private void startWaitingTasksChecker() {
        waitingTasksChecker = new Thread(() -> {
            while (running) {
                try {
                    Thread.sleep(2000);
                    checkWaitingTasks();
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        waitingTasksChecker.start();
    }*/
    
    /*private void checkWaitingTasks() {
        for (Task task : allTasks) {
            if (task.getStatus() == TaskStatus.WAITING || task.getStatus() == TaskStatus.DELAYED) {
                task.checkMaterialsAndResume();
            }
        }
    }*/
    
    public void saveNotes(String notes) {
        try {
            FileHandler.saveNotes(notes);
        } catch (Exception e) {
            FileHandler.logError("Error saving notes: " + e.getMessage());
        }
    }
    
    public String loadNotes() {
        try {
            return FileHandler.readNotes();
        } catch (Exception e) {
            FileHandler.logError("Error reading notes: " + e.getMessage());
            return "";
        }
    }
    
    public void stop() {
        running = false;
        if (waitingTasksChecker != null) {
            waitingTasksChecker.interrupt();
        }
        for (ProductLine line : productionLines) {
            line.stopAllTasks();
        }
    }
    
    public int getRunningTasksCount() {
        int count = 0;
        for (Task task : allTasks) {
            if (task.getStatus() == TaskStatus.RUNNING) {
                count++;
            }
        }
        return count;
    }
    
    public boolean isDataChanged() {
        return dataChanged;
    }
}