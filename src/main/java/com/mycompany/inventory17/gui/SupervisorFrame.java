package com.mycompany.inventory17.gui;

import com.mycompany.inventory17.enums.TaskStatus;
import com.mycompany.inventory17.manager.InventoryManager;
import com.mycompany.inventory17.manager.ProductionManager;
import com.mycompany.inventory17.model.*;
import com.mycompany.inventory17.exceptions.InventoryException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import javax.swing.Timer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.util.ArrayList;

public class SupervisorFrame extends JFrame {
    private InventoryManager inventoryManager;
    private ProductionManager productionManager;
    
    private DefaultTableModel itemsTableModel;
    private DefaultTableModel productsTableModel;
    private DefaultTableModel tasksTableModel;
    private DefaultTableModel linesTableModel;
    
    private JTable itemsTable;
    private JTable productsTable;
    private JTable tasksTable;
    private JTable linesTable;
    
    private JComboBox<String> searchFilterCombo;
    private JTextField searchField;
    private JTextArea notesArea;
    private Timer refreshTimer;
    private JTabbedPane tabbedPane;
    
    public SupervisorFrame() {
        this.inventoryManager = new InventoryManager();
        this.productionManager = new ProductionManager(inventoryManager);
        
        setTitle("Supervisor Dashboard");
        setSize(1200, 800);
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
        
        JPanel inventoryPanel = createInventoryPanel();
        tabbedPane.addTab("Inventory", inventoryPanel);
        
        JPanel tasksPanel = createTasksPanel();
        tabbedPane.addTab("Tasks", tasksPanel);
        
        JPanel productionPanel = createProductionPanel();
        tabbedPane.addTab("Production", productionPanel);
        
        JPanel reportsPanel = createReportsPanel();
        tabbedPane.addTab("Reports", reportsPanel);
        
        JPanel notesPanel = createNotesPanel();
        tabbedPane.addTab("Manager Notes", notesPanel);
        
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
    
    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        
        JPanel crudPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        
        JButton addItemBtn = new JButton("Add Item");
        JButton editItemBtn = new JButton("Edit Item");
        JButton deleteItemBtn = new JButton("Delete Item");
        JButton addProductBtn = new JButton("Add Product");
        JButton editProductBtn = new JButton("Edit Product");
        JButton deleteProductBtn = new JButton("Delete Product");
        JButton refreshBtn = new JButton("Refresh");
        
        crudPanel.add(addItemBtn);
        crudPanel.add(editItemBtn);
        crudPanel.add(deleteItemBtn);
        crudPanel.add(addProductBtn);
        crudPanel.add(editProductBtn);
        crudPanel.add(deleteProductBtn);
        crudPanel.add(refreshBtn);
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
        
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(15);
        searchPanel.add(searchField);
        
        searchPanel.add(new JLabel("Filter:"));
        searchFilterCombo = new JComboBox<>(new String[]{"All", "Name", "Category", "Low Stock", "Out of Stock"});
        searchPanel.add(searchFilterCombo);
        
        JButton searchBtn = new JButton("Search");
        searchPanel.add(searchBtn);
        
        topPanel.add(crudPanel, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);
        
        JTabbedPane inventoryTabs = new JTabbedPane();
        
        String[] itemColumns = {"Name", "Category", "Price", "Available", "Min", "Status"};
        itemsTableModel = new DefaultTableModel(itemColumns, 0);
        itemsTable = new JTable(itemsTableModel);
        itemsTable.setRowHeight(25);
        itemsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTabs.addTab("Raw Materials", new JScrollPane(itemsTable));
        
        String[] productColumns = {"Name", "Quantity", "Cost per Unit"};
        productsTableModel = new DefaultTableModel(productColumns, 0);
        productsTable = new JTable(productsTableModel);
        productsTable.setRowHeight(25);
        productsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTabs.addTab("Products", new JScrollPane(productsTable));
        
        addItemBtn.addActionListener(e -> {
            showAddItemDialog();
            loadData();
        });
        editItemBtn.addActionListener(e -> {
            showEditItemDialog();
            loadData();
        });
        deleteItemBtn.addActionListener(e -> {
            deleteSelectedItem();
            loadData();
        });
        addProductBtn.addActionListener(e -> {
            showAddProductDialog();
            loadData();
        });
        editProductBtn.addActionListener(e -> {
            showEditProductDialog();
            loadData();
        });
        deleteProductBtn.addActionListener(e -> {
            deleteSelectedProduct();
            loadData();
        });
        refreshBtn.addActionListener(e -> loadData());
        searchBtn.addActionListener(e -> searchItems());
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(inventoryTabs, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        JButton createTaskBtn = new JButton("Create Task");
        JButton cancelTaskBtn = new JButton("Cancel Task");
        JButton refreshBtn = new JButton("Refresh");
        
        topPanel.add(createTaskBtn);
        topPanel.add(cancelTaskBtn);
        topPanel.add(refreshBtn);
        
        String[] taskColumns = {"ID", "Product", "Quantity", "Customer", "Status", "% Done", "Line"};
        tasksTableModel = new DefaultTableModel(taskColumns, 0);
        
        tasksTable = new JTable(tasksTableModel);
        tasksTable.setRowHeight(25);
        tasksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tasksScroll = new JScrollPane(tasksTable);
        
        createTaskBtn.addActionListener(e -> {
            showCreateTaskDialog();
            loadData();
        });
        cancelTaskBtn.addActionListener(e -> {
            cancelSelectedTask();
            loadData();
        });
        refreshBtn.addActionListener(e -> loadData());
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tasksScroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createProductionPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        JButton viewLineTasksBtn = new JButton("Line Tasks");
        JButton viewProductTasksBtn = new JButton("Product Tasks");
        JButton viewLineProductsBtn = new JButton("Line Products");
        JButton viewAllProductsBtn = new JButton("All Products");
        JButton refreshBtn = new JButton("Refresh");
        
        topPanel.add(viewLineTasksBtn);
        topPanel.add(viewProductTasksBtn);
        topPanel.add(viewLineProductsBtn);
        topPanel.add(viewAllProductsBtn);
        topPanel.add(refreshBtn);
        
        String[] lineColumns = {"Name", "Status", "Tasks", "Active", "Efficiency"};
        linesTableModel = new DefaultTableModel(lineColumns, 0);
        
        linesTable = new JTable(linesTableModel);
        linesTable.setRowHeight(25);
        linesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane linesScroll = new JScrollPane(linesTable);
        
        JTextArea detailsArea = new JTextArea(10, 60);
        detailsArea.setEditable(false);
        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        
        viewLineTasksBtn.addActionListener(e -> showLineTasks(detailsArea));
        viewProductTasksBtn.addActionListener(e -> showProductTasks(detailsArea));
        viewLineProductsBtn.addActionListener(e -> showLineProducts(detailsArea));
        viewAllProductsBtn.addActionListener(e -> showAllProducts(detailsArea));
        refreshBtn.addActionListener(e -> loadData());
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(linesScroll, BorderLayout.CENTER);
        panel.add(detailsScroll, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        
        JButton inventoryReportBtn = new JButton("Inventory Report");
        JButton productionReportBtn = new JButton("Production Report");
        JButton materialUsageBtn = new JButton("Material Usage");
        JButton mostRequestedBtn = new JButton("Most Requested Product");
        
        optionsPanel.add(inventoryReportBtn);
        optionsPanel.add(productionReportBtn);
        optionsPanel.add(materialUsageBtn);
        optionsPanel.add(mostRequestedBtn);
        
        JTextArea reportArea = new JTextArea(20, 60);
        reportArea.setEditable(false);
        JScrollPane reportScroll = new JScrollPane(reportArea);
        
        inventoryReportBtn.addActionListener(e -> generateInventoryReport(reportArea));
        productionReportBtn.addActionListener(e -> generateProductionReport(reportArea));
        materialUsageBtn.addActionListener(e -> showMaterialUsage(reportArea));
        mostRequestedBtn.addActionListener(e -> showMostRequestedProduct(reportArea));
        
        panel.add(optionsPanel, BorderLayout.WEST);
        panel.add(reportScroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createNotesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        notesArea = new JTextArea(20, 70);
        notesArea.setEditable(false);
        notesArea.setText(productionManager.loadNotes());
        JScrollPane notesScroll = new JScrollPane(notesArea);
        
        JButton refreshBtn = new JButton("Refresh Notes");
        refreshBtn.addActionListener(e -> notesArea.setText(productionManager.loadNotes()));
        
        panel.add(notesScroll, BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);
        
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
        refreshItemsTable();
        refreshProductsTable();
        refreshTasksTable();
        refreshLinesTable();
    }
    
    private void refreshItemsTable() {
        int selectedRow = itemsTable.getSelectedRow();
        String selectedName = selectedRow >= 0 ? (String) itemsTableModel.getValueAt(selectedRow, 0) : null;
        
        itemsTableModel.setRowCount(0);
        for (Item item : inventoryManager.getAllItems()) {
            String status = item.isOutOfStock() ? "OUT" : item.isLowStock() ? "LOW" : "OK";
            Object[] row = {
                item.getName(),
                item.getCategory(),
                String.format("$%.2f", item.getPrice()),
                item.getAvailableQuantity(),
                item.getMinQuantity(),
                status
            };
            itemsTableModel.addRow(row);
        }
        
        if (selectedName != null) {
            for (int i = 0; i < itemsTableModel.getRowCount(); i++) {
                if (itemsTableModel.getValueAt(i, 0).equals(selectedName)) {
                    itemsTable.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
    }
    
    private void refreshProductsTable() {
        int selectedRow = productsTable.getSelectedRow();
        String selectedName = selectedRow >= 0 ? (String) productsTableModel.getValueAt(selectedRow, 0) : null;
        
        productsTableModel.setRowCount(0);
        for (Product product : inventoryManager.getAllProducts()) {
            Object[] row = {
                product.getName(),
                product.getQuantity(),
                String.format("$%.2f", product.calculateCost(1))
            };
            productsTableModel.addRow(row);
        }
        
        if (selectedName != null) {
            for (int i = 0; i < productsTableModel.getRowCount(); i++) {
                if (productsTableModel.getValueAt(i, 0).equals(selectedName)) {
                    productsTable.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
    }
    
    private void refreshTasksTable() {
        int selectedRow = tasksTable.getSelectedRow();
        Integer selectedId = selectedRow >= 0 ? (int) tasksTableModel.getValueAt(selectedRow, 0) : null;
        
        tasksTableModel.setRowCount(0);
        for (Task task : productionManager.getAllTasks()) {
            Object[] row = {
                task.getId(),
                task.getProduct().getName(),
                task.getQuantity(),
                task.getCustomer(),
                task.getStatus(),
                String.format("%.1f", task.getCompletionPercentage()),
                task.getAssignedLineName()
            };
            tasksTableModel.addRow(row);
        }
        
        if (selectedId != null) {
            for (int i = 0; i < tasksTableModel.getRowCount(); i++) {
                if (tasksTableModel.getValueAt(i, 0).equals(selectedId)) {
                    tasksTable.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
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
    
    private void showAddItemDialog() {
        JDialog dialog = new JDialog(this, "Add Item", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField minQuantityField = new JTextField();
        
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);
        panel.add(new JLabel("Min Quantity:"));
        panel.add(minQuantityField);
        
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        panel.add(saveBtn);
        panel.add(cancelBtn);
        
        saveBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String category = categoryField.getText().trim();
                double price = Double.parseDouble(priceField.getText());
                int quantity = Integer.parseInt(quantityField.getText());
                int minQuantity = Integer.parseInt(minQuantityField.getText());
                
                Item newItem = new Item(name, category, price, quantity, minQuantity);
                inventoryManager.addItem(newItem);
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Item added");
                
            } catch (InventoryException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input");
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showEditItemDialog() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an item");
            return;
        }
        
        String oldName = (String) itemsTableModel.getValueAt(selectedRow, 0);
        Item item = inventoryManager.getItem(oldName);
        
        if (item == null) return;
        
        JDialog dialog = new JDialog(this, "Edit Item", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField nameField = new JTextField(item.getName());
        JTextField categoryField = new JTextField(item.getCategory());
        JTextField priceField = new JTextField(String.valueOf(item.getPrice()));
        JTextField quantityField = new JTextField(String.valueOf(item.getTotalQuantity()));
        JTextField minQuantityField = new JTextField(String.valueOf(item.getMinQuantity()));
        
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);
        panel.add(new JLabel("Min Quantity:"));
        panel.add(minQuantityField);
        
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        panel.add(saveBtn);
        panel.add(cancelBtn);
        
        saveBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String category = categoryField.getText().trim();
                double price = Double.parseDouble(priceField.getText());
                int quantity = Integer.parseInt(quantityField.getText());
                int minQuantity = Integer.parseInt(minQuantityField.getText());
                
                Item updatedItem = new Item(name, category, price, quantity, minQuantity);
                inventoryManager.updateItem(oldName, updatedItem);
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Item updated");
                
            } catch (InventoryException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input");
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void deleteSelectedItem() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an item");
            return;
        }
        
        String itemName = (String) itemsTableModel.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Delete " + itemName + "?",
            "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (inventoryManager.removeItem(itemName)) {
                JOptionPane.showMessageDialog(this, "Item deleted");
            }
        }
    }
    
    private void showAddProductDialog() {
        JDialog dialog = new JDialog(this, "Add Product", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        
        JTextField nameField = new JTextField();
        JTextField quantityField = new JTextField("0");
        JTextField materialsField = new JTextField();
        materialsField.setToolTipText("Example: Steel Plate:2;Copper Wire:5");
        
        formPanel.add(new JLabel("Product Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Initial Quantity:"));
        formPanel.add(quantityField);
        formPanel.add(new JLabel("Required Materials:"));
        formPanel.add(materialsField);
        formPanel.add(new JLabel("Format:"));
        formPanel.add(new JLabel("item1:qty1;item2:qty2"));
        formPanel.add(new JLabel("Example:"));
        formPanel.add(new JLabel("Steel Plate:2;Copper Wire:5"));
        
        JButton saveBtn = new JButton("Save Product");
        JButton cancelBtn = new JButton("Cancel");
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        saveBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                int quantity = Integer.parseInt(quantityField.getText());
                String materialsText = materialsField.getText().trim();
                
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Enter product name");
                    return;
                }
                if (quantity < 0) {
                    JOptionPane.showMessageDialog(dialog, "Quantity cannot be negative");
                    return;
                }
                if (materialsText.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Enter required materials");
                    return;
                }
                
                Product product = new Product(name);
                product.addQuantity(quantity);
                
                String[] materialPairs = materialsText.split(";");
                for (String pair : materialPairs) {
                    String[] parts = pair.split(":");
                    if (parts.length == 2) {
                        String itemName = parts[0].trim();
                        int itemQty = Integer.parseInt(parts[1].trim());
                        
                        if (itemQty <= 0) {
                            throw new InventoryException("Quantity must be positive for " + itemName);
                        }
                        
                        Item item = inventoryManager.getItem(itemName);
                        if (item == null) {
                            throw new InventoryException("Item not found: " + itemName);
                        }
                        
                        product.addRequiredItem(item, itemQty);
                    }
                }
                
                inventoryManager.addProduct(product);
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Product added");
                
            } catch (InventoryException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid format. Use: item1:qty1;item2:qty2");
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void showEditProductDialog() {
        int selectedRow = productsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a product");
            return;
        }
        
        String oldName = (String) productsTableModel.getValueAt(selectedRow, 0);
        Product product = inventoryManager.getProduct(oldName);
        
        if (product == null) return;
        
        JDialog dialog = new JDialog(this, "Edit Product", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        
        JTextField nameField = new JTextField(product.getName());
        JTextField quantityField = new JTextField(String.valueOf(product.getQuantity()));
        
        StringBuilder materialsText = new StringBuilder();
        for (Item item : product.getRequiredItems().keySet()) {
            materialsText.append(item.getName()).append(":").append(product.getRequiredItems().get(item)).append(";");
        }
        if (materialsText.length() > 0) {
            materialsText.deleteCharAt(materialsText.length() - 1);
        }
        
        JTextField materialsField = new JTextField(materialsText.toString());
        materialsField.setToolTipText("Example: Steel Plate:2;Copper Wire:5");
        
        formPanel.add(new JLabel("Product Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Quantity:"));
        formPanel.add(quantityField);
        formPanel.add(new JLabel("Required Materials:"));
        formPanel.add(materialsField);
        formPanel.add(new JLabel("Format:"));
        formPanel.add(new JLabel("item1:qty1;item2:qty2"));
        formPanel.add(new JLabel("Example:"));
        formPanel.add(new JLabel("Steel Plate:2;Copper Wire:5"));
        
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        saveBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                int quantity = Integer.parseInt(quantityField.getText());
                String materialsTextNew = materialsField.getText().trim();
                
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Enter product name");
                    return;
                }
                if (quantity < 0) {
                    JOptionPane.showMessageDialog(dialog, "Quantity cannot be negative");
                    return;
                }
                if (materialsTextNew.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Enter required materials");
                    return;
                }
                
                Product updatedProduct = new Product(name);
                updatedProduct.addQuantity(quantity);
                
                String[] materialPairs = materialsTextNew.split(";");
                for (String pair : materialPairs) {
                    String[] parts = pair.split(":");
                    if (parts.length == 2) {
                        String itemName = parts[0].trim();
                        int itemQty = Integer.parseInt(parts[1].trim());
                        
                        if (itemQty <= 0) {
                            throw new InventoryException("Quantity must be positive for " + itemName);
                        }
                        
                        Item item = inventoryManager.getItem(itemName);
                        if (item == null) {
                            throw new InventoryException("Item not found: " + itemName);
                        }
                        
                        updatedProduct.addRequiredItem(item, itemQty);
                    }
                }
                
                inventoryManager.updateProduct(oldName, updatedProduct);
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Product updated");
                
            } catch (InventoryException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid format. Use: item1:qty1;item2:qty2");
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void deleteSelectedProduct() {
        int selectedRow = productsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a product");
            return;
        }
        
        String productName = (String) productsTableModel.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Delete " + productName + "?",
            "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (inventoryManager.removeProduct(productName)) {
                JOptionPane.showMessageDialog(this, "Product deleted");
            }
        }
    }
    
    private void searchItems() {
        String keyword = searchField.getText().trim();
        String filterType = (String) searchFilterCombo.getSelectedItem();
        
        if (keyword.isEmpty() && filterType.equals("All")) {
            refreshItemsTable();
            return;
        }
        
        ArrayList<Item> results = new ArrayList<>();
        
        if (filterType.equals("Name")) {
            results = inventoryManager.searchItems(keyword);
        } 
        else if (filterType.equals("Category")) {
            for (Item item : inventoryManager.getAllItems()) {
                if (item.getCategory().equalsIgnoreCase(keyword)) {
                    results.add(item);
                }
            }
        }
        else if (filterType.equals("Low Stock")) {
            results = inventoryManager.getLowStockItems();
        }
        else if (filterType.equals("Out of Stock")) {
            results = inventoryManager.getOutOfStockItems();
        }
        
        itemsTableModel.setRowCount(0);
        for (Item item : results) {
            String status = item.isOutOfStock() ? "OUT" : item.isLowStock() ? "LOW" : "OK";
            Object[] row = {
                item.getName(),
                item.getCategory(),
                String.format("$%.2f", item.getPrice()),
                item.getAvailableQuantity(),
                item.getMinQuantity(),
                status
            };
            itemsTableModel.addRow(row);
        }
    }
    
    private void showCreateTaskDialog() {
        JDialog dialog = new JDialog(this, "Create Task", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField productField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField customerField = new JTextField();
        JTextField endDateField = new JTextField(LocalDate.now().plusDays(7).toString());
        
        JComboBox<String> lineCombo = new JComboBox<>();
        lineCombo.addItem("Auto-assign");
        for (ProductLine line : productionManager.getAllLines()) {
            if (line.getStatus() == com.mycompany.inventory17.enums.LineStatus.ACTIVE) {
                lineCombo.addItem(line.getName());
            }
        }
        
        panel.add(new JLabel("Product Name:"));
        panel.add(productField);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);
        panel.add(new JLabel("Customer:"));
        panel.add(customerField);
        panel.add(new JLabel("End Date (YYYY-MM-DD):"));
        panel.add(endDateField);
        panel.add(new JLabel("Production Line:"));
        panel.add(lineCombo);
        
        JButton createBtn = new JButton("Create");
        JButton cancelBtn = new JButton("Cancel");
        
        panel.add(createBtn);
        panel.add(cancelBtn);
        
        createBtn.addActionListener(e -> {
            try {
                String productName = productField.getText().trim();
                int quantity = Integer.parseInt(quantityField.getText());
                String customer = customerField.getText().trim();
                LocalDate endDate = LocalDate.parse(endDateField.getText());
                
                if (quantity <= 0) {
                    throw new InventoryException("Quantity must be positive");
                }
                if (customer.isEmpty()) {
                    throw new InventoryException("Customer name is required");
                }
                
                String lineName = null;
                String selectedLine = (String) lineCombo.getSelectedItem();
                if (!selectedLine.equals("Auto-assign")) {
                    lineName = selectedLine;
                }
                
                Task task = productionManager.createTask(productName, quantity, customer, endDate, lineName);
                
                if (task != null) {
                    if (task.getStatus() == TaskStatus.WAITING) {
                        Object[] options = {"Delay until materials available", "Cancel task"};
                        int choice = JOptionPane.showOptionDialog(dialog,
                            "Not enough materials for this task!\nWhat do you want to do?",
                            "Materials Shortage",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            options,
                            options[0]);
                        
                        if (choice == 0) {
                           // task.delay();
                            JOptionPane.showMessageDialog(dialog, "Task delayed until materials are available");
                        } else {
                            task.cancel();
                            productionManager.cancelTask(task.getId());
                            JOptionPane.showMessageDialog(dialog, "Task cancelled");
                        }
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Task created: " + task.getId());
                    }
                    dialog.dispose();
                }
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void cancelSelectedTask() {
        int selectedRow = tasksTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a task");
            return;
        }
        
        int taskId = (int) tasksTableModel.getValueAt(selectedRow, 0);
        TaskStatus status = TaskStatus.valueOf(tasksTableModel.getValueAt(selectedRow, 4).toString());
        
        if (status == TaskStatus.COMPLETED || status == TaskStatus.RUNNING) {
            JOptionPane.showMessageDialog(this, "Cannot cancel " + status + " task");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Cancel task " + taskId + "?",
            "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            productionManager.cancelTask(taskId);
            JOptionPane.showMessageDialog(this, "Task cancelled");
        }
    }
    
    private void showLineTasks(JTextArea detailsArea) {
        int selectedRow = linesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a line");
            return;
        }
        
        String lineName = (String) linesTableModel.getValueAt(selectedRow, 0);
        
        StringBuilder sb = new StringBuilder();
        sb.append("Tasks for ").append(lineName).append(":\n\n");
        
        for (ProductLine line : productionManager.getAllLines()) {
            if (line.getName().equals(lineName)) {
                for (Task task : line.getTasks()) {
                    sb.append("Task ").append(task.getId()).append(": ").append(task.getProduct().getName())
                      .append(" - ").append(task.getStatus()).append(" (").append(String.format("%.1f", task.getCompletionPercentage())).append("%)\n");
                }
                break;
            }
        }
        
        detailsArea.setText(sb.toString());
    }
    
    private void showProductTasks(JTextArea detailsArea) {
        String productName = JOptionPane.showInputDialog(this, "Product name:");
        if (productName != null && !productName.trim().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("Tasks for ").append(productName).append(":\n\n");
            
            for (Task task : productionManager.getTasksByProduct(productName)) {
                sb.append("Task ").append(task.getId()).append(": ").append(task.getQuantity())
                  .append(" units - ").append(task.getStatus()).append(" (").append(String.format("%.1f", task.getCompletionPercentage())).append("%)\n");
            }
            
            detailsArea.setText(sb.toString());
        }
    }
    
    private void showLineProducts(JTextArea detailsArea) {
        int selectedRow = linesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a line");
            return;
        }
        
        String lineName = (String) linesTableModel.getValueAt(selectedRow, 0);
        
        StringBuilder sb = new StringBuilder();
        sb.append("Products manufactured by ").append(lineName).append(":\n\n");
        
        java.util.HashSet<String> products = new java.util.HashSet<>();
        for (ProductLine line : productionManager.getAllLines()) {
            if (line.getName().equals(lineName)) {
                for (Task task : line.getTasks()) {
                    products.add(task.getProduct().getName());
                }
                break;
            }
        }
        
        for (String product : products) {
            sb.append("- ").append(product).append("\n");
        }
        
        detailsArea.setText(sb.toString());
    }
    
    private void showAllProducts(JTextArea detailsArea) {
        StringBuilder sb = new StringBuilder();
        sb.append("All Products:\n\n");
        
        for (Product product : inventoryManager.getAllProducts()) {
            sb.append(product.getName()).append(": ").append(product.getQuantity()).append(" units\n");
            sb.append("  Required materials:\n");
            for (Item item : product.getRequiredItems().keySet()) {
                sb.append("    - ").append(item.getName()).append(": ").append(product.getRequiredItems().get(item)).append(" units\n");
            }
            sb.append("\n");
        }
        
        detailsArea.setText(sb.toString());
    }
    
    private void generateInventoryReport(JTextArea reportArea) {
        inventoryManager.generateInventoryReport();
        reportArea.setText("Inventory report generated in data/reports folder");
    }
    
    private void generateProductionReport(JTextArea reportArea) {
        StringBuilder report = new StringBuilder();
        report.append("=== PRODUCTION REPORT ===\n\n");
        
        int totalTasks = 0;
        int completedTasks = 0;
        int runningTasks = 0;
        
        for (ProductLine line : productionManager.getAllLines()) {
            totalTasks += line.getTotalTasks();
            completedTasks += line.getCompletedTasks();
            runningTasks += line.getTasksByStatus(TaskStatus.RUNNING).size();
        }
        
        report.append("Total Tasks: ").append(totalTasks).append("\n");
        report.append("Completed Tasks: ").append(completedTasks).append("\n");
        report.append("Running Tasks: ").append(runningTasks).append("\n");
        report.append("Completion Rate: ").append(totalTasks > 0 ? (completedTasks * 100 / totalTasks) : 0).append("%\n\n");
        
        try {
            String filename = "production_report_" + java.time.LocalDate.now() + ".txt";
            com.mycompany.inventory17.fileio.FileHandler.generateReport(filename, report.toString());
            reportArea.setText("Production report generated in data/reports folder");
        } catch (Exception e) {
            reportArea.setText("Error generating report");
        }
    }
    
    private void showMaterialUsage(JTextArea reportArea) {
        StringBuilder report = new StringBuilder();
        report.append("=== MATERIAL USAGE ===\n\n");
        
        for (Item item : inventoryManager.getAllItems()) {
            report.append(item.getName()).append(": ").append(item.getAvailableQuantity())
                  .append(" available, ").append(item.getReservedQuantity())
                  .append(" reserved, ").append(item.getMinQuantity()).append(" minimum\n");
        }
        
        try {
            String filename = "material_usage_" + java.time.LocalDate.now() + ".txt";
            com.mycompany.inventory17.fileio.FileHandler.generateReport(filename, report.toString());
            reportArea.setText("Material usage report generated in data/reports folder");
        } catch (Exception e) {
            reportArea.setText("Error generating report");
        }
    }
    
    private void showMostRequestedProduct(JTextArea reportArea) {
        JPanel datePanel = new JPanel(new GridLayout(2, 2, 5, 5));
        datePanel.add(new JLabel("From Date (YYYY-MM-DD):"));
        JTextField fromField = new JTextField(LocalDate.now().minusMonths(1).toString());
        datePanel.add(fromField);
        datePanel.add(new JLabel("To Date (YYYY-MM-DD):"));
        JTextField toField = new JTextField(LocalDate.now().toString());
        datePanel.add(toField);
        
        int result = JOptionPane.showConfirmDialog(this, datePanel, 
            "Select Date Range", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                LocalDate fromDate = LocalDate.parse(fromField.getText());
                LocalDate toDate = LocalDate.parse(toField.getText());
                
                Product mostRequested = productionManager.getMostRequestedProduct(fromDate, toDate);
                
                StringBuilder sb = new StringBuilder();
                sb.append("=== MOST REQUESTED PRODUCT ===\n\n");
                sb.append("Date Range: ").append(fromDate).append(" to ").append(toDate).append("\n\n");
                
                if (mostRequested != null) {
                    sb.append("Most Requested: ").append(mostRequested.getName()).append("\n");
                    sb.append("Total Quantity Requested: ").append(mostRequested.getQuantity()).append("\n");
                } else {
                    sb.append("No data for this period.\n");
                }
                
                try {
                    String filename = "most_requested_" + java.time.LocalDate.now() + ".txt";
                    com.mycompany.inventory17.fileio.FileHandler.generateReport(filename, sb.toString());
                    reportArea.setText("Most requested product report generated in data/reports folder");
                } catch (Exception e) {
                    reportArea.setText("Error generating report");
                }
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid date!");
            }
        }
    }
    
    private void startRefreshTimer() {
        refreshTimer = new Timer(2000, e -> {
            if (tabbedPane.getSelectedIndex() == 1) {
                refreshTasksTable();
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