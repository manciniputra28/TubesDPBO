package com.nyx.gui;

import com.nyx.db.DatabaseManager;
import com.nyx.model.Node;
import com.nyx.model.ServerInstance;
import com.nyx.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;

    // Dashboard Panel Components
    private JLabel totalNodesLabel;
    private JLabel totalRamLabel;
    private JLabel totalCpuLabel;
    private JLabel totalInstancesLabel;

    // Nodes Tab Components
    private JTable nodesTable;
    private DefaultTableModel nodesTableModel;
    private JTextField nodeNameField;
    private JTextField totalRamField;
    private JTextField totalCpuField;

    // Users Tab Components
    private JTable usersTable;
    private DefaultTableModel usersTableModel;
    private JTextField userNameField;
    private JTextField userEmailField;
    private JComboBox<String> userRoleCombo;

    // Instances Tab Components
    private JTable instancesTable;
    private DefaultTableModel instancesTableModel;
    private JTextField instanceNameField;
    private JTextField instanceRamField;
    private JTextField instanceCpuField;
    private JComboBox<User> instanceOwnerCombo;
    private JComboBox<Node> instanceNodeCombo;

    public MainFrame() {
        setTitle("Nyx Networks Hosting Panel - Administrator Dashboard");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        layoutComponents();
        refreshAllData();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();

        // 1. Dashboard Tab Components
        totalNodesLabel = new JLabel("Total Nodes: 0", JLabel.CENTER);
        totalRamLabel = new JLabel("Total Memory: 0 / 0 MB", JLabel.CENTER);
        totalCpuLabel = new JLabel("Total CPU Cores: 0 / 0", JLabel.CENTER);
        totalInstancesLabel = new JLabel("Total Instances: 0 (0 Active / 0 Suspended)", JLabel.CENTER);

        // Customize font size for dashboard metrics
        Font metricFont = new Font("Segoe UI", Font.BOLD, 18);
        totalNodesLabel.setFont(metricFont);
        totalRamLabel.setFont(metricFont);
        totalCpuLabel.setFont(metricFont);
        totalInstancesLabel.setFont(metricFont);

        // 2. Nodes Tab Table & Models
        nodesTableModel = new DefaultTableModel(
                new Object[]{"ID", "Node Name", "Total RAM (MB)", "Used RAM (MB)", "Free RAM (MB)", "Total CPU Cores", "Used CPU Cores", "Free CPU Cores"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        nodesTable = new JTable(nodesTableModel);
        nodesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        nodeNameField = new JTextField(15);
        totalRamField = new JTextField(10);
        totalCpuField = new JTextField(10);

        // 3. Users Tab Table & Models
        usersTableModel = new DefaultTableModel(
                new Object[]{"ID", "Name", "Email", "Role"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        usersTable = new JTable(usersTableModel);
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userNameField = new JTextField(15);
        userEmailField = new JTextField(15);
        userRoleCombo = new JComboBox<>(new String[]{"customer", "admin"});

        // 4. Instances Tab Table & Models
        instancesTableModel = new DefaultTableModel(
                new Object[]{"ID", "Instance Name", "Allocated RAM (MB)", "Allocated CPU Cores", "Status", "Owner", "Hosting Node"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        instancesTable = new JTable(instancesTableModel);
        instancesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        instanceNameField = new JTextField(15);
        instanceRamField = new JTextField(10);
        instanceCpuField = new JTextField(10);
        instanceOwnerCombo = new JComboBox<>();
        instanceNodeCombo = new JComboBox<>();
    }

    private void layoutComponents() {
        setLayout(new BorderLayout());

        // Header Panel (Aesthetic Header Title)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 27, 34));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("NYX NETWORKS CLOUD PANEL");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(88, 166, 255));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel subtitleLabel = new JLabel("Java OOP & SQLite Engine");
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        subtitleLabel.setForeground(Color.GRAY);
        headerPanel.add(subtitleLabel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Add Tabs
        setupDashboardTab();
        setupNodesTab();
        setupUsersTab();
        setupInstancesTab();

        add(tabbedPane, BorderLayout.CENTER);

        // Footer / Team Info Panel
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 8));
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.DARK_GRAY));
        footerPanel.setBackground(new Color(25, 27, 34));

        JLabel author1 = new JLabel("Mancini Putra Rachmadhandy (103082400045)");
        author1.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        author1.setForeground(Color.LIGHT_GRAY);

        JLabel author2 = new JLabel("Paulus Tristan Wiratama (103082400007)");
        author2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        author2.setForeground(Color.LIGHT_GRAY);

        footerPanel.add(author1);
        footerPanel.add(author2);
        add(footerPanel, BorderLayout.SOUTH);
    }

    // --- TAB SETUP METHODS ---

    private void setupDashboardTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        // Custom Panels for Cards
        JPanel cardNodes = createMetricCard("Hardware Nodes", totalNodesLabel, new Color(41, 98, 255));
        JPanel cardRam = createMetricCard("RAM Distribution", totalRamLabel, new Color(0, 200, 83));
        JPanel cardCpu = createMetricCard("CPU Allocation", totalCpuLabel, new Color(255, 109, 0));
        JPanel cardInstances = createMetricCard("Virtual Instances", totalInstancesLabel, new Color(213, 0, 0));

        gbc.gridx = 0; gbc.gridy = 0; panel.add(cardNodes, gbc);
        gbc.gridx = 1; gbc.gridy = 0; panel.add(cardRam, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(cardCpu, gbc);
        gbc.gridx = 1; gbc.gridy = 1; panel.add(cardInstances, gbc);

        tabbedPane.addTab("Dashboard Overview", panel);
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.DARK_GRAY, 1, true),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title, JLabel.LEFT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(accentColor);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void setupNodesTab() {
        JPanel panel = new JPanel(new BorderLayout());

        // Left Panel (Table)
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Registered Nodes"));
        leftPanel.add(new JScrollPane(nodesTable), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton deleteBtn = new JButton("Delete Node");
        deleteBtn.addActionListener(e -> deleteSelectedNode());
        actionPanel.add(deleteBtn);
        leftPanel.add(actionPanel, BorderLayout.SOUTH);

        // Right Panel (Form)
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Add New Physical Node"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        rightPanel.add(new JLabel("Node Name:"), gbc);
        gbc.gridx = 1;
        rightPanel.add(nodeNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        rightPanel.add(new JLabel("Total RAM (MB):"), gbc);
        gbc.gridx = 1;
        rightPanel.add(totalRamField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        rightPanel.add(new JLabel("Total CPU Cores:"), gbc);
        gbc.gridx = 1;
        rightPanel.add(totalCpuField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton addBtn = new JButton("Add Node");
        addBtn.addActionListener(e -> addNode());
        rightPanel.add(addBtn, gbc);

        // Add to main tab split
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(650);
        panel.add(splitPane, BorderLayout.CENTER);

        tabbedPane.addTab("Hardware Nodes", panel);
    }

    private void setupUsersTab() {
        JPanel panel = new JPanel(new BorderLayout());

        // Left Panel (Table)
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("System Users"));
        leftPanel.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton deleteBtn = new JButton("Delete User");
        deleteBtn.addActionListener(e -> deleteSelectedUser());
        actionPanel.add(deleteBtn);
        leftPanel.add(actionPanel, BorderLayout.SOUTH);

        // Right Panel (Form)
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Register Account"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        rightPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        rightPanel.add(userNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        rightPanel.add(new JLabel("Email Address:"), gbc);
        gbc.gridx = 1;
        rightPanel.add(userEmailField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        rightPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        rightPanel.add(userRoleCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton addBtn = new JButton("Register User");
        addBtn.addActionListener(e -> addUser());
        rightPanel.add(addBtn, gbc);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(650);
        panel.add(splitPane, BorderLayout.CENTER);

        tabbedPane.addTab("User Accounts", panel);
    }

    private void setupInstancesTab() {
        JPanel panel = new JPanel(new BorderLayout());

        // Left Panel (Table)
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Virtual Server Instances"));
        leftPanel.add(new JScrollPane(instancesTable), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        JButton suspendBtn = new JButton("Suspend (Overdue)");
        suspendBtn.addActionListener(e -> setInstanceStatus(true));
        JButton reactivateBtn = new JButton("Reactivate (Paid)");
        reactivateBtn.addActionListener(e -> setInstanceStatus(false));
        JButton terminateBtn = new JButton("Terminate Instance");
        terminateBtn.addActionListener(e -> terminateSelectedInstance());

        actionPanel.add(suspendBtn);
        actionPanel.add(reactivateBtn);
        actionPanel.add(terminateBtn);
        leftPanel.add(actionPanel, BorderLayout.SOUTH);

        // Right Panel (Form)
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Deploy Virtual Machine"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        rightPanel.add(new JLabel("Instance Name:"), gbc);
        gbc.gridx = 1;
        rightPanel.add(instanceNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        rightPanel.add(new JLabel("RAM (MB):"), gbc);
        gbc.gridx = 1;
        rightPanel.add(instanceRamField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        rightPanel.add(new JLabel("CPU Cores:"), gbc);
        gbc.gridx = 1;
        rightPanel.add(instanceCpuField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        rightPanel.add(new JLabel("Owner Account:"), gbc);
        gbc.gridx = 1;
        rightPanel.add(instanceOwnerCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        rightPanel.add(new JLabel("Hosting Node:"), gbc);
        gbc.gridx = 1;
        rightPanel.add(instanceNodeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        JButton deployBtn = new JButton("Deploy Instance");
        deployBtn.addActionListener(e -> deployInstance());
        rightPanel.add(deployBtn, gbc);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(620);
        panel.add(splitPane, BorderLayout.CENTER);

        tabbedPane.addTab("Server Instances", panel);
    }

    // --- REFRESH OPERATIONS ---

    private void refreshAllData() {
        refreshDashboard();
        refreshNodesTable();
        refreshUsersTable();
        refreshInstancesTable();
        refreshDropdowns();
    }

    private void refreshDashboard() {
        List<Node> nodes = DatabaseManager.getAllNodes();
        List<ServerInstance> instances = DatabaseManager.getAllInstances();

        int totalNodes = nodes.size();
        int totalInstances = instances.size();
        int activeInstances = 0;
        int suspendedInstances = 0;

        int totalRam = 0;
        int usedRam = 0;
        int totalCpu = 0;
        int usedCpu = 0;

        for (Node n : nodes) {
            totalRam += n.getTotalRamMb();
            usedRam += n.getUsedRamMb();
            totalCpu += n.getTotalCpuCores();
            usedCpu += n.getUsedCpuCores();
        }

        for (ServerInstance si : instances) {
            if ("active".equalsIgnoreCase(si.getStatus())) {
                activeInstances++;
            } else if ("suspended".equalsIgnoreCase(si.getStatus())) {
                suspendedInstances++;
            }
        }

        totalNodesLabel.setText("Total Nodes: " + totalNodes);
        totalRamLabel.setText("Memory: " + usedRam + " / " + totalRam + " MB used");
        totalCpuLabel.setText("CPU Cores: " + usedCpu + " / " + totalCpu + " allocated");
        totalInstancesLabel.setText("Instances: " + totalInstances + " (" + activeInstances + " Active / " + suspendedInstances + " Suspended)");
    }

    private void refreshNodesTable() {
        nodesTableModel.setRowCount(0);
        List<Node> nodes = DatabaseManager.getAllNodes();
        for (Node n : nodes) {
            nodesTableModel.addRow(new Object[]{
                    n.getId(),
                    n.getNodeName(),
                    n.getTotalRamMb(),
                    n.getUsedRamMb(),
                    n.getFreeRamMb(),
                    n.getTotalCpuCores(),
                    n.getUsedCpuCores(),
                    n.getFreeCpuCores()
            });
        }
    }

    private void refreshUsersTable() {
        usersTableModel.setRowCount(0);
        List<User> users = DatabaseManager.getAllUsers();
        for (User u : users) {
            usersTableModel.addRow(new Object[]{
                    u.getId(),
                    u.getName(),
                    u.getEmail(),
                    u.getRole()
            });
        }
    }

    private void refreshInstancesTable() {
        instancesTableModel.setRowCount(0);
        List<ServerInstance> instances = DatabaseManager.getAllInstances();
        for (ServerInstance si : instances) {
            instancesTableModel.addRow(new Object[]{
                    si.getId(),
                    si.getInstanceName(),
                    si.getRamAllocatedMb(),
                    si.getCpuAllocatedCores(),
                    si.getStatus(),
                    si.getOwner().getName(),
                    si.getHostingNode().getNodeName()
            });
        }
    }

    private void refreshDropdowns() {
        instanceOwnerCombo.removeAllItems();
        List<User> users = DatabaseManager.getAllUsers();
        for (User u : users) {
            instanceOwnerCombo.addItem(u);
        }

        instanceNodeCombo.removeAllItems();
        List<Node> nodes = DatabaseManager.getAllNodes();
        for (Node n : nodes) {
            instanceNodeCombo.addItem(n);
        }
    }

    // --- FORM ACTIONS ---

    private void addNode() {
        String name = nodeNameField.getText().trim();
        String ramStr = totalRamField.getText().trim();
        String cpuStr = totalCpuField.getText().trim();

        if (name.isEmpty() || ramStr.isEmpty() || cpuStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int ram = Integer.parseInt(ramStr);
            int cpu = Integer.parseInt(cpuStr);

            if (ram <= 0 || cpu <= 0) {
                JOptionPane.showMessageDialog(this, "RAM and CPU must be positive integers!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Node node = new Node(0, name, ram, cpu);
            DatabaseManager.saveNode(node);

            // Clean fields
            nodeNameField.setText("");
            totalRamField.setText("");
            totalCpuField.setText("");

            refreshAllData();
            JOptionPane.showMessageDialog(this, "Node added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid integers for RAM and CPU!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedNode() {
        int selectedRow = nodesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a node from the table first!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int nodeId = (int) nodesTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this Node? All virtual instances hosted on it will also be deleted.", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            DatabaseManager.deleteNode(nodeId);
            refreshAllData();
        }
    }

    private void addUser() {
        String name = userNameField.getText().trim();
        String email = userEmailField.getText().trim();
        String role = (String) userRoleCombo.getSelectedItem();

        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = new User(0, name, email, role);
        DatabaseManager.saveUser(user);

        userNameField.setText("");
        userEmailField.setText("");

        refreshAllData();
        JOptionPane.showMessageDialog(this, "User registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a user from the table first!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (int) usersTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this User? Any virtual instances they own will also be terminated.", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            DatabaseManager.deleteUser(userId);
            refreshAllData();
        }
    }

    private void deployInstance() {
        String name = instanceNameField.getText().trim();
        String ramStr = instanceRamField.getText().trim();
        String cpuStr = instanceCpuField.getText().trim();
        User owner = (User) instanceOwnerCombo.getSelectedItem();
        Node node = (Node) instanceNodeCombo.getSelectedItem();

        if (name.isEmpty() || ramStr.isEmpty() || cpuStr.isEmpty() || owner == null || node == null) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int ram = Integer.parseInt(ramStr);
            int cpu = Integer.parseInt(cpuStr);

            if (ram <= 0 || cpu <= 0) {
                JOptionPane.showMessageDialog(this, "RAM and CPU must be positive integers!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // CAPACITY CHECK (Overcommit Prevention Logic)
            if (!node.checkCapacity(ram, cpu)) {
                JOptionPane.showMessageDialog(this,
                        "Overcommit Prevention Error:\n" +
                        "The selected node (" + node.getNodeName() + ") does not have enough capacity.\n" +
                        "Requested: " + ram + " MB RAM, " + cpu + " CPU Cores.\n" +
                        "Available: " + node.getFreeRamMb() + " MB RAM, " + node.getFreeCpuCores() + " CPU Cores.",
                        "Overcommit Prevented", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Allocate resources locally and update node in database
            node.allocateResource(ram, cpu);
            DatabaseManager.updateNode(node);

            // Save new server instance to database
            ServerInstance inst = new ServerInstance(0, name, ram, cpu, owner, node);
            DatabaseManager.saveInstance(inst);

            // Clean fields
            instanceNameField.setText("");
            instanceRamField.setText("");
            instanceCpuField.setText("");

            refreshAllData();
            JOptionPane.showMessageDialog(this, "Virtual Server instance deployed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid integers for RAM and CPU!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setInstanceStatus(boolean suspend) {
        int selectedRow = instancesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a server instance from the table first!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int instId = (int) instancesTableModel.getValueAt(selectedRow, 0);
        String newStatus = suspend ? "suspended" : "active";

        DatabaseManager.updateInstanceStatus(instId, newStatus);
        refreshAllData();

        String msg = suspend ? "Instance has been suspended." : "Instance has been reactivated.";
        JOptionPane.showMessageDialog(this, msg, "Status Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    private void terminateSelectedInstance() {
        int selectedRow = instancesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a server instance from the table first!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int instId = (int) instancesTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to terminate this instance? Its resources will be released back to the node.", "Confirm Termination", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            // Find the instance object to know how much resource to release and from which node
            List<ServerInstance> instances = DatabaseManager.getAllInstances();
            ServerInstance targetInst = null;
            for (ServerInstance si : instances) {
                if (si.getId() == instId) {
                    targetInst = si;
                    break;
                }
            }

            if (targetInst != null) {
                Node node = targetInst.getHostingNode();
                node.releaseResource(targetInst.getRamAllocatedMb(), targetInst.getCpuAllocatedCores());
                DatabaseManager.updateNode(node);
            }

            DatabaseManager.deleteInstance(instId);
            refreshAllData();
            JOptionPane.showMessageDialog(this, "Instance terminated and resources released successfully.", "Terminated", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
