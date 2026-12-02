package com.mycompany.inventory17.model;

import com.mycompany.inventory17.enums.LineStatus;
import com.mycompany.inventory17.enums.TaskStatus;
import java.util.ArrayList;

public class ProductLine {
    private final int id;
    private String name;
    private LineStatus status;
    private ArrayList<Task> tasks;
    private int totalTasks;
    private int completedTasks;
    private double efficiency;
    
    public ProductLine(int id, String name, int totalTasks, int completedTasks, double efficiency) {
        this.id = id;
        this.name = name;
        this.status = LineStatus.ACTIVE;
        this.tasks = new ArrayList<>();
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.efficiency = efficiency;
    }
    
    public ProductLine(int id, String name) {
        this.id = id;
        this.name = name;
        this.status = LineStatus.ACTIVE;
        this.tasks = new ArrayList<>();
        this.totalTasks = 0;
        this.completedTasks = 0;
        this.efficiency = 0.0;
    }
    
    public int getId() {return id;}
    public String getName() {return name;}
    public LineStatus getStatus() {return status;}
    public ArrayList<Task> getTasks() {return new ArrayList<>(tasks);}
    public int getTotalTasks() {return totalTasks;}
    public int getCompletedTasks() {return completedTasks;}
    public double getEfficiency() {return efficiency;}
    
    public void setName(String name) {this.name = name;}
    public void setStatus(LineStatus status) {this.status = status;}
    public void setTotalTasks(int totalTasks) {this.totalTasks = totalTasks;}
    public void setCompletedTasks(int completedTasks) {this.completedTasks = completedTasks;}
    public void setEfficiency(double efficiency) {this.efficiency = efficiency;}
    
    public synchronized boolean assignTask(Task task) {
        if (status != LineStatus.ACTIVE) {
            return false;
        }
        task.setAssignedLineName(name);
        tasks.add(task);
        totalTasks++;
        updateEfficiency();
        new Thread(task).start();
        return true;
    }
    
    // Re-attaches a task loaded from file without counting it again or starting it
    public synchronized void addLoadedTask(Task task) {
        tasks.add(task);
    }
    
    public synchronized boolean cancelTask(int taskId) {
        for (Task task : tasks) {
            if (task.getId() == taskId) {
                task.cancel();
                tasks.remove(task);
                updateEfficiency();
                return true;
            }
        }
        return false;
    }
    
    public ArrayList<Task> getTasksByStatus(TaskStatus t) {
        ArrayList<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getStatus() == t) {
                result.add(task);
            }
        }
        return result;
    }
    
    public void updateEfficiency() {
    if (totalTasks==0) {
        efficiency=0.0;
        return;
    }
    efficiency=(completedTasks*100.0)/totalTasks;
    }
    
    public void stopAllTasks() {
        for (Task t : tasks) {
            if (t.getStatus()==TaskStatus.RUNNING || t.getStatus()==TaskStatus.PREPARING) {
                t.cancel();
            }
        }
        updateEfficiency();
    }
    
    public void taskCompleted() {
        completedTasks++;
        updateEfficiency();
    }
}