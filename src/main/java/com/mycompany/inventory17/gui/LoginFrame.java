package com.mycompany.inventory17.gui;

import com.mycompany.inventory17.enums.UserRole;
import com.mycompany.inventory17.fileio.FileHandler;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<UserRole> roleCombo;
    private JLabel forgotPasswordLabel;
    
    public LoginFrame() {
        setTitle("Login");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setupUI();
    }
    
    private void setupUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel titlePanel = new JPanel();
        JLabel title = new JLabel("Production System");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(title);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1;
        usernameField = new JTextField(15);
        formPanel.add(usernameField, gbc);
        
        gbc.gridy = 1; gbc.gridx = 0;
        formPanel.add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 1;
        passwordField = new JPasswordField(15);
        formPanel.add(passwordField, gbc);
        
        gbc.gridy = 2; gbc.gridx = 0;
        formPanel.add(new JLabel("Role:"), gbc);
        
        gbc.gridx = 1;
        roleCombo = new JComboBox<>(UserRole.values());
        formPanel.add(roleCombo, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        
        JButton loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(100, 35));
        loginButton.setBackground(UIManager.getColor("Button.default.background"));
        loginButton.setForeground(UIManager.getColor("Button.default.foreground"));
        
        buttonPanel.add(loginButton);
        
        JPanel forgotPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        forgotPasswordLabel = new JLabel("<html><u>Forgot password?</u></html>");
        forgotPasswordLabel.setForeground(UIManager.getColor("Component.linkColor"));
        forgotPasswordLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPanel.add(forgotPasswordLabel);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            UserRole selectedRole = (UserRole) roleCombo.getSelectedItem();
            
            if (authenticate(username, password, selectedRole)) {
                dispose();
                openMainFrame(selectedRole);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid login");
            }
        });
        
        forgotPasswordLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                JOptionPane.showMessageDialog(LoginFrame.this, "me too");
            }
        });
        
        add(mainPanel);
        add(forgotPanel, BorderLayout.SOUTH);
    }
    
    private boolean authenticate(String username, String password, UserRole role) {
        try {
            ArrayList<String[]> users = FileHandler.readUsers();
            for (String[] user : users) {
                if (user[0].equals(username) && user[1].equals(password) && 
                    UserRole.valueOf(user[2]) == role) {
                    return true;
                }
            }
        } catch (Exception e) {
            FileHandler.logError("Login error: " + e.getMessage());
        }
        return false;
    }
    
    private void openMainFrame(UserRole role) {
        if (role == UserRole.MANAGER) {
            new ManagerFrame().setVisible(true);
        } else {
            new SupervisorFrame().setVisible(true);
        }
    }
}