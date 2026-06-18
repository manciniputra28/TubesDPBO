package com.nyx.db;

import com.nyx.model.User;
import com.nyx.model.Node;
import com.nyx.model.ServerInstance;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:nyx_hosting.db";

    static {
        try {
            // Force load SQLite JDBC Driver
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found!");
            e.printStackTrace();
        }
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "email TEXT NOT NULL, "
                + "role TEXT NOT NULL"
                + ");";

        String createNodesTable = "CREATE TABLE IF NOT EXISTS nodes ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "node_name TEXT NOT NULL, "
                + "total_ram_mb INTEGER NOT NULL, "
                + "total_cpu_cores INTEGER NOT NULL, "
                + "used_ram_mb INTEGER DEFAULT 0, "
                + "used_cpu_cores INTEGER DEFAULT 0"
                + ");";

        String createInstancesTable = "CREATE TABLE IF NOT EXISTS server_instances ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "instance_name TEXT NOT NULL, "
                + "ram_allocated_mb INTEGER NOT NULL, "
                + "cpu_allocated_cores INTEGER NOT NULL, "
                + "status TEXT NOT NULL, "
                + "owner_id INTEGER, "
                + "node_id INTEGER, "
                + "FOREIGN KEY(owner_id) REFERENCES users(id) ON DELETE CASCADE, "
                + "FOREIGN KEY(node_id) REFERENCES nodes(id) ON DELETE CASCADE"
                + ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(createUsersTable);
            stmt.execute(createNodesTable);
            stmt.execute(createInstancesTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- USER CRUD ---
    public static List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                users.add(new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("role")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public static void saveUser(User user) {
        String sql = "INSERT INTO users(name, email, role) VALUES(?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getRole());
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- NODE CRUD ---
    public static List<Node> getAllNodes() {
        List<Node> nodes = new ArrayList<>();
        String sql = "SELECT * FROM nodes";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                nodes.add(new Node(
                        rs.getInt("id"),
                        rs.getString("node_name"),
                        rs.getInt("total_ram_mb"),
                        rs.getInt("total_cpu_cores"),
                        rs.getInt("used_ram_mb"),
                        rs.getInt("used_cpu_cores")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return nodes;
    }

    public static void saveNode(Node node) {
        String sql = "INSERT INTO nodes(node_name, total_ram_mb, total_cpu_cores, used_ram_mb, used_cpu_cores) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, node.getNodeName());
            pstmt.setInt(2, node.getTotalRamMb());
            pstmt.setInt(3, node.getTotalCpuCores());
            pstmt.setInt(4, node.getUsedRamMb());
            pstmt.setInt(5, node.getUsedCpuCores());
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    node.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateNode(Node node) {
        String sql = "UPDATE nodes SET node_name = ?, total_ram_mb = ?, total_cpu_cores = ?, used_ram_mb = ?, used_cpu_cores = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, node.getNodeName());
            pstmt.setInt(2, node.getTotalRamMb());
            pstmt.setInt(3, node.getTotalCpuCores());
            pstmt.setInt(4, node.getUsedRamMb());
            pstmt.setInt(5, node.getUsedCpuCores());
            pstmt.setInt(6, node.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteNode(int id) {
        String sql = "DELETE FROM nodes WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- SERVER INSTANCE CRUD ---
    public static List<ServerInstance> getAllInstances() {
        List<ServerInstance> instances = new ArrayList<>();
        String sql = "SELECT si.*, u.name AS u_name, u.email AS u_email, u.role AS u_role, "
                + "n.node_name AS n_name, n.total_ram_mb AS n_tram, n.total_cpu_cores AS n_tcpu, "
                + "n.used_ram_mb AS n_uram, n.used_cpu_cores AS n_ucpu "
                + "FROM server_instances si "
                + "JOIN users u ON si.owner_id = u.id "
                + "JOIN nodes n ON si.node_id = n.id";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                User owner = new User(
                        rs.getInt("owner_id"),
                        rs.getString("u_name"),
                        rs.getString("u_email"),
                        rs.getString("u_role")
                );
                Node node = new Node(
                        rs.getInt("node_id"),
                        rs.getString("n_name"),
                        rs.getInt("n_tram"),
                        rs.getInt("n_tcpu"),
                        rs.getInt("n_uram"),
                        rs.getInt("n_ucpu")
                );
                instances.add(new ServerInstance(
                        rs.getInt("id"),
                        rs.getString("instance_name"),
                        rs.getInt("ram_allocated_mb"),
                        rs.getInt("cpu_allocated_cores"),
                        rs.getString("status"),
                        owner,
                        node
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return instances;
    }

    public static void saveInstance(ServerInstance inst) {
        String sql = "INSERT INTO server_instances(instance_name, ram_allocated_mb, cpu_allocated_cores, status, owner_id, node_id) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, inst.getInstanceName());
            pstmt.setInt(2, inst.getRamAllocatedMb());
            pstmt.setInt(3, inst.getCpuAllocatedCores());
            pstmt.setString(4, inst.getStatus());
            pstmt.setInt(5, inst.getOwner().getId());
            pstmt.setInt(6, inst.getHostingNode().getId());
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    inst.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateInstanceStatus(int id, String status) {
        String sql = "UPDATE server_instances SET status = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteInstance(int id) {
        String sql = "DELETE FROM server_instances WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
