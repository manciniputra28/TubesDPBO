package com.nyx;

import com.formdev.flatlaf.FlatDarkLaf;
import com.nyx.db.DatabaseManager;
import com.nyx.gui.MainFrame;
import com.nyx.model.Node;
import com.nyx.model.ServerInstance;
import com.nyx.model.User;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // 1. Initialize the database connection and tables
        DatabaseManager.initializeDatabase();

        // 2. Pre-populate database with default demo data if empty
        seedDemoDataIfEmpty();

        // 3. Setup Look and Feel (FlatLaf Dark Theme)
        try {
            FlatDarkLaf.setup();
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf theme. Falling back to system theme.");
        }

        // 4. Launch GUI on EDT
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }

    private static void seedDemoDataIfEmpty() {
        // Check if data already exists to prevent duplication
        if (DatabaseManager.getAllUsers().isEmpty() && DatabaseManager.getAllNodes().isEmpty()) {
            System.out.println("[Database] Database is empty. Seeding initial demo data...");

            // Create users
            User admin = new User(0, "Mancini Admin", "admin@nyx.net", "admin");
            User customer1 = new User(0, "Mancini Putra", "mancini@nyx.net", "customer");
            User customer2 = new User(0, "Paulus Tristan", "tristan@nyx.net", "customer");

            DatabaseManager.saveUser(admin);
            DatabaseManager.saveUser(customer1);
            DatabaseManager.saveUser(customer2);

            // Create physical node
            Node sbyNode01 = new Node(0, "ID-SBY-NODE01", 32768, 16); // 32GB RAM, 16 Cores
            DatabaseManager.saveNode(sbyNode01);

            // Pre-deploy SKU-01 Instance: Prod-Webserver for customer1 (Mancini Putra)
            int ramReq1 = 8192;
            int cpuReq1 = 4;
            if (sbyNode01.allocateResource(ramReq1, cpuReq1)) {
                DatabaseManager.updateNode(sbyNode01);
                ServerInstance inst1 = new ServerInstance(0, "Prod-Webserver", ramReq1, cpuReq1, customer1, sbyNode01);
                DatabaseManager.saveInstance(inst1);
            }

            // Pre-deploy SKU-03 Instance: Staging-API-Box for customer2 (Paulus Tristan)
            int ramReq2 = 4096;
            int cpuReq2 = 2;
            if (sbyNode01.allocateResource(ramReq2, cpuReq2)) {
                DatabaseManager.updateNode(sbyNode01);
                ServerInstance inst2 = new ServerInstance(0, "Staging-API-Box", ramReq2, cpuReq2, customer2, sbyNode01);
                DatabaseManager.saveInstance(inst2);
            }

            System.out.println("[Database] Demo data seeded successfully.");
        }
    }
}
