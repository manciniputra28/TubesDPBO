package com.nyx.model;

public class ServerInstance {
    private int id;
    private String instanceName;
    private int ramAllocatedMb;
    private int cpuAllocatedCores;
    private String status;
    private User owner;
    private Node hostingNode;

    public ServerInstance(int id, String instanceName, int ramAllocatedMb, int cpuAllocatedCores, User owner, Node hostingNode) {
        this.id = id;
        this.instanceName = instanceName;
        this.ramAllocatedMb = ramAllocatedMb;
        this.cpuAllocatedCores = cpuAllocatedCores;
        this.owner = owner;
        this.hostingNode = hostingNode;
        this.status = "active";
    }

    public ServerInstance(int id, String instanceName, int ramAllocatedMb, int cpuAllocatedCores, String status, User owner, Node hostingNode) {
        this.id = id;
        this.instanceName = instanceName;
        this.ramAllocatedMb = ramAllocatedMb;
        this.cpuAllocatedCores = cpuAllocatedCores;
        this.status = status;
        this.owner = owner;
        this.hostingNode = hostingNode;
    }

    public void suspendIfOverdue(boolean isOverdue) {
        if (isOverdue) {
            this.status = "suspended";
        }
    }

    public void reactivate() {
        this.status = "active";
    }

    // Getters and Setters for strict encapsulation
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getInstanceName() {
        return instanceName;
    }

    public void setInstanceName(String instanceName) {
        this.instanceName = instanceName;
    }

    public int getRamAllocatedMb() {
        return ramAllocatedMb;
    }

    public void setRamAllocatedMb(int ramAllocatedMb) {
        this.ramAllocatedMb = ramAllocatedMb;
    }

    public int getCpuAllocatedCores() {
        return cpuAllocatedCores;
    }

    public void setCpuAllocatedCores(int cpuAllocatedCores) {
        this.cpuAllocatedCores = cpuAllocatedCores;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public Node getHostingNode() {
        return hostingNode;
    }

    public void setHostingNode(Node hostingNode) {
        this.hostingNode = hostingNode;
    }
}
