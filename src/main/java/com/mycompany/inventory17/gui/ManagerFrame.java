package com.mycompany.inventory17.gui;

import com.mycompany.inventory17.enums.LineStatus;
import com.mycompany.inventory17.manager.InventoryManager;
import com.mycompany.inventory17.manager.ProductionManager;
import com.mycompany.inventory17.model.ProductLine;
import com.mycompany.inventory17.enums.TaskStatus;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.Timer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class ManagerFrame extends JFrame {
    private InventoryManager inventoryManager;
    private ProductionManager productionManager;
    private DefaultTableModel linesTableModel;
    private JTable linesTable;
    private JTextArea notesArea;
    private Timer refreshTimer;
    private JTabbedPane tabbedPane;
    
    public ManagerFrame() {
        this.inventoryManager = new InventoryManager();
        this.productionManager = new ProductionManager(inventoryManager);
        
        setTitle("Manager Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setupUI();
        loadData();
        startRefreshTimer();
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                confirmExit();
            }
        });
    }
    
    private void setupUI() {
        tabbedPane = new JTabbedPane();
        
        JPanel linesPanel = createLinesPanel();
        tabbedPane.addTab("Production Lines", linesPanel);
        
        JPanel reportsPanel = createReportsPanel();
        tabbedPane.addTab("Reports", reportsPanel);
        
        JPanel logoutPanel = createLogoutPanel();
        tabbedPane.addTab("Logout", logoutPanel);
        
        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                loadData();
            }
        });
        
        add(tabbedPane);
    }
    
    private JPanel createLinesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        JButton addLineBtn = new JButton("Add Line");
        JButton updateStatusBtn = new JButton("Update Status");
        JButton deleteLineBtn = new JButton("Delete Line");
        JButton refreshBtn = new JButton("Refresh");
        
        topPanel.add(addLineBtn);
        topPanel.add(updateStatusBtn);
        topPanel.add(deleteLineBtn);
        topPanel.add(refreshBtn);
        
        String[] columns = {"Name", "Status", "Tasks", "Active", "Efficiency"};
        linesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        linesTable = new JTable(linesTableModel);
        linesTable.setRowHeight(25);
        linesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScroll = new JScrollPane(linesTable);
        
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Notes"));
        
        notesArea = new JTextArea(4, 50);
        notesArea.setText(productionManager.loadNotes());
        JScrollPane notesScroll = new JScrollPane(notesArea);
        
        JButton saveNotesBtn = new JButton("Save Notes");
        
        bottomPanel.add(notesScroll, BorderLayout.CENTER);
        bottomPanel.add(saveNotesBtn, BorderLayout.EAST);
        
        addLineBtn.addActionListener(e -> {
            addProductionLine();
            loadData();
        });
        updateStatusBtn.addActionListener(e -> {
            updateLineStatus();
            loadData();
        });
        deleteLineBtn.addActionListener(e -> {
            deleteProductionLine();
            loadData();
        });
        refreshBtn.addActionListener(e -> loadData());
        saveNotesBtn.addActionListener(e -> saveNotes());
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        
        JButton dailyReportBtn = new JButton("Daily Inventory Report");
        JButton weeklyReportBtn = new JButton("Weekly Production Report");
        JButton efficiencyReportBtn = new JButton("Efficiency Report");
        JButton performanceReportBtn = new JButton("Performance Report");
        
        optionsPanel.add(dailyReportBtn);
        optionsPanel.add(weeklyReportBtn);
        optionsPanel.add(efficiencyReportBtn);
        optionsPanel.add(performanceReportBtn);
        
        JTextArea reportArea = new JTextArea(20, 60);
        reportArea.setEditable(false);
        JScrollPane reportScroll = new JScrollPane(reportArea);
        
        dailyReportBtn.addActionListener(e -> {
            inventoryManager.generateInventoryReport();
            reportArea.setText("Daily report generated in data/reports folder");
        });
        
        weeklyReportBtn.addActionListener(e -> generateWeeklyReport(reportArea));
        efficiencyReportBtn.addActionListener(e -> generateEfficiencyReport(reportArea));
        performanceReportBtn.addActionListener(e -> generatePerformanceReport(reportArea));
        
        panel.add(optionsPanel, BorderLayout.WEST);
        panel.add(reportScroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createLogoutPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setPreferredSize(new Dimension(200, 50));
        
        logoutBtn.addActionListener(e -> {
            confirmLogout();
        });
        
        panel.add(logoutBtn);
        
        return panel;
    }
    
    private void loadData() {
        refreshLinesTable();
    }
    
    private void refreshLinesTable() {
        int selectedRow = linesTable.getSelectedRow();
        String selectedName = selectedRow >= 0 ? (String) linesTableModel.getValueAt(selectedRow, 0) : null;
        
        linesTableModel.setRowCount(0);
        for (ProductLine line : productionManager.getAllLines()) {
            Object[] row = {
                line.getName(),
                line.getStatus(),
                line.getTotalTasks(),
                line.getTasksByStatus(TaskStatus.RUNNING).size(),
                String.format("%.1f", line.getEfficiency())
            };
            linesTableModel.addRow(row);
        }
        
        if (selectedName != null) {
            for (int i = 0; i < linesTableModel.getRowCount(); i++) {
                if (linesTableModel.getValueAt(i, 0).equals(selectedName)) {
                    linesTable.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
    }
    
    private void addProductionLine() {
        String name = JOptionPane.showInputDialog(this, "Line name:");
        if (name != null && !name.trim().isEmpty()) {
            try {
                productionManager.addProductionLine(name.trim());
                JOptionPane.showMessageDialog(this, "Line added");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }
    }
    
    private void updateLineStatus() {
        int selectedRow = linesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a line");
            return;
        }
        
        String lineName = (String) linesTableModel.getValueAt(selectedRow, 0);
        
        JPanel statusPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        statusPanel.add(new JLabel("New status:"));
        
        JComboBox<LineStatus> statusCombo = new JComboBox<>(LineStatus.values());
        statusPanel.add(statusCombo);
        
        int result = JOptionPane.showConfirmDialog(this, statusPanel, 
                "Update Status", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            LineStatus newStatus = (LineStatus) statusCombo.getSelectedItem();
            productionManager.updateLineStatus(lineName, newStatus);
            JOptionPane.showMessageDialog(this, "Status updated");
        }
    }
    
    private void deleteProductionLine() {
        int selectedRow = linesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a line");
            return;
        }
        
        String lineName = (String) linesTableModel.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Delete line " + lineName + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (productionManager.removeProductionLine(lineName)) {
                JOptionPane.showMessageDialog(this, "Line deleted");
            }
        }
    }
    
    private void saveNotes() {
        String notes = notesArea.getText();
        if (!notes.trim().isEmpty()) {
            productionManager.saveNotes(notes);
            JOptionPane.showMessageDialog(this, "Notes saved");
        }
    }
    
    private void generateWeeklyReport(JTextArea reportArea) {
        StringBuilder report = new StringBuilder();
        report.append("=== WEEKLY PRODUCTION REPORT ===\n\n");
        
        int totalTasks = 0;
        int completedTasks = 0;
        for (ProductLine line : productionManager.getAllLines()) {
            totalTasks += line.getTotalTasks();
            completedTasks += line.getCompletedTasks();
        }
        
        report.append("Total Tasks: ").append(totalTasks).append("\n");
        report.append("Completed: ").append(completedTasks).append("\n");
        report.append("Completion Rate: ").append(totalTasks > 0 ? (completedTasks * 100 / totalTasks) : 0).append("%\n");
        
        try {
            String filename = "weekly_report_" + java.time.LocalDate.now() + ".txt";
            com.mycompany.inventory17.fileio.FileHandler.generateReport(filename, report.toString());
            reportArea.setText("Weekly report generated in data/reports folder");
        } catch (Exception e) {
            reportArea.setText("Error generating report");
        }
    }
    
    private void generateEfficiencyReport(JTextArea reportArea) {
        StringBuilder report = new StringBuilder();
        report.append("=== EFFICIENCY REPORT ===\n\n");
        
        for (ProductLine line : productionManager.getAllLines()) {
            report.append("Line ").append(line.getName()).append(" - ")
                  .append(String.format("%.1f", line.getEfficiency())).append("%\n");
        }
        
        try {
            String filename = "efficiency_report_" + java.time.LocalDate.now() + ".txt";
            com.mycompany.inventory17.fileio.FileHandler.generateReport(filename, report.toString());
            reportArea.setText("Efficiency report generated in data/reports folder");
        } catch (Exception e) {
            reportArea.setText("Error generating report");
        }
    }
    
    private void generatePerformanceReport(JTextArea reportArea) {
        StringBuilder report = new StringBuilder();
        report.append("=== PERFORMANCE REPORT ===\n\n");
        
        for (ProductLine line : productionManager.getAllLines()) {
            report.append("Line ").append(line.getName()).append("\n");
            report.append("  Status: ").append(line.getStatus()).append("\n");
            report.append("  Efficiency: ").append(String.format("%.1f", line.getEfficiency())).append("%\n");
            report.append("  Total Tasks: ").append(line.getTotalTasks()).append("\n");
            report.append("  Active Tasks: ").append(line.getTasksByStatus(TaskStatus.RUNNING).size()).append("\n\n");
        }
        
        try {
            String filename = "performance_report_" + java.time.LocalDate.now() + ".txt";
            com.mycompany.inventory17.fileio.FileHandler.generateReport(filename, report.toString());
            reportArea.setText("Performance report generated in data/reports folder");
        } catch (Exception e) {
            reportArea.setText("Error generating report");
        }
    }
    
    private void startRefreshTimer() {
        refreshTimer = new Timer(3000, e -> {
            if (tabbedPane.getSelectedIndex() == 0) {
                refreshLinesTable();
            }
        });
        refreshTimer.start();
    }
    
    private void confirmExit() {
        int runningTasks = productionManager.getRunningTasksCount();
        String message = "Do you want to save changes?";
        if (runningTasks > 0) {
            message += " (Running tasks will be cancelled.)";
        }
        
        int option = JOptionPane.showConfirmDialog(this, message, "Confirm Exit", JOptionPane.YES_NO_CANCEL_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            if (runningTasks > 0) {
                productionManager.stop();
            }
            productionManager.saveAllData();
            inventoryManager.saveAllData();
            productionManager.stop();
            if (refreshTimer != null) refreshTimer.stop();
            System.exit(0);
        } else if (option == JOptionPane.NO_OPTION) {
            productionManager.stop();
            if (refreshTimer != null) refreshTimer.stop();
            System.exit(0);
        }
    }
    
    private void confirmLogout() {
        int runningTasks = productionManager.getRunningTasksCount();
        String message = "Do you want to save changes?";
        if (runningTasks > 0) {
            message += " (Running tasks will be cancelled.)";
        }
        
        int option = JOptionPane.showConfirmDialog(this, message, "Confirm Logout", JOptionPane.YES_NO_CANCEL_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            if (runningTasks > 0) {
                productionManager.stop();
            }
            productionManager.saveAllData();
            inventoryManager.saveAllData();
            productionManager.stop();
            if (refreshTimer != null) refreshTimer.stop();
            dispose();
            new LoginFrame().setVisible(true);
        } else if (option == JOptionPane.NO_OPTION) {
            productionManager.stop();
            if (refreshTimer != null) refreshTimer.stop();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}