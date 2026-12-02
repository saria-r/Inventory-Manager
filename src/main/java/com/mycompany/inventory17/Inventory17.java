package com.mycompany.inventory17;

import com.formdev.flatlaf.FlatDarkLaf;
import com.mycompany.inventory17.gui.LoginFrame;
import javax.swing.SwingUtilities;

public class Inventory17 {
    public static void main(String[] args) {
        FlatDarkLaf.setup();
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}
