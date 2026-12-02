package com.mycompany.inventory17.model;

import com.mycompany.inventory17.enums.TaskStatus;
import java.time.LocalDate;

public class Task implements Runnable {
    private static int nextId = 1;
    private final int id;
    private final Product product;
    private final int quantity;
    private final String customer;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private TaskStatus status;
    private String assignedLineName;
    private double completionPercentage;
    private volatile boolean cancelled = false;

    public Task(int id, Product product, int quantity, String customer,
                LocalDate endDate, TaskStatus status, double completionPercentage,
                String lineName) {
        if (id >= nextId) {
            nextId = id + 1;
        }
        this.id = id;
        this.product = product;
        this.quantity = quantity;
        this.customer = customer;
        this.startDate = LocalDate.now();
        this.endDate = endDate;
        this.status = status;
        this.completionPercentage = completionPercentage;
        if (lineName != null) {
            this.assignedLineName = lineName;
        } else {
            this.assignedLineName = "Not assigned";
        }
    }

    public Task(Product product, int quantity, String customer, LocalDate endDate) {
        this.id = nextId++;
        this.product = product;
        this.quantity = quantity;
        this.customer = customer;
        this.startDate = LocalDate.now();
        this.endDate = endDate;
        this.status = TaskStatus.PENDING;
        this.completionPercentage = 0;
        this.assignedLineName = "Not assigned";
    }

    public static int getNextId() { return nextId; }
    public int getId() { return id; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public String getCustomer() { return customer; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public TaskStatus getStatus() { return status; }
    public double getCompletionPercentage() { return completionPercentage; }
    public String getAssignedLineName() { return assignedLineName; }
    
    public static void setNextId(int nextId) { Task.nextId = nextId; }
    public void setAssignedLineName(String lineName) { this.assignedLineName = lineName; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public void setCompletionPercentage(double percentage) { this.completionPercentage = percentage; }

    public void cancel() {
        if (status == TaskStatus.PENDING || status == TaskStatus.WAITING || 
            status == TaskStatus.DELAYED) {
            cancelled = true;
            status = TaskStatus.CANCELLED;
            product.releaseMaterials(quantity);
        }
    }

    @Override
    public void run() {
        if (cancelled) return;
        
        int produced = 0;
        int batchSize = Math.max(1, quantity / 10);
        
        try {
            status = TaskStatus.PREPARING;
            status = TaskStatus.RUNNING;
            
            while (produced < quantity && !cancelled && !Thread.currentThread().isInterrupted()) {
                int currentBatch = Math.min(batchSize, quantity - produced);
                
                status = TaskStatus.WAITING;
                product.consumeMaterials(currentBatch);
                status = TaskStatus.RUNNING;
                produced += currentBatch;
                completionPercentage = (produced * 100.0) / quantity;
                Thread.sleep(3000);
            }
            
            
            if (!cancelled && !Thread.currentThread().isInterrupted()) {
                status = TaskStatus.COMPLETED;
                completionPercentage = 100.0;
                product.addQuantity(quantity);
            }
            
        } catch (InterruptedException e) {
            status = TaskStatus.CANCELLED;
            Thread.currentThread().interrupt();
        }
    }
}