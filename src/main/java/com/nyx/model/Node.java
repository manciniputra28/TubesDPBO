package com.nyx.model;

public class Node {
    private int id;
    private String nodeName;
    private int totalRamMb;
    private int totalCpuCores;
    private int usedRamMb;
    private int usedCpuCores;

    public Node(int id, String nodeName, int totalRamMb, int totalCpuCores) {
        this.id = id;
        this.nodeName = nodeName;
        this.totalRamMb = totalRamMb;
        this.totalCpuCores = totalCpuCores;
        this.usedRamMb = 0;
        this.usedCpuCores = 0;
    }

    public Node(int id, String nodeName, int totalRamMb, int totalCpuCores, int usedRamMb, int usedCpuCores) {
        this.id = id;
        this.nodeName = nodeName;
        this.totalRamMb = totalRamMb;
        this.totalCpuCores = totalCpuCores;
        this.usedRamMb = usedRamMb;
        this.usedCpuCores = usedCpuCores;
    }

    public boolean checkCapacity(int ram, int cpu) {
        return (this.usedRamMb + ram <= this.totalRamMb) && (this.usedCpuCores + cpu <= this.totalCpuCores);
    }

    public boolean allocateResource(int ram, int cpu) {
        if (checkCapacity(ram, cpu)) {
            this.usedRamMb += ram;
            this.usedCpuCores += cpu;
            return true;
        }
        return false;
    }

    public void releaseResource(int ram, int cpu) {
        this.usedRamMb = Math.max(0, this.usedRamMb - ram);
        this.usedCpuCores = Math.max(0, this.usedCpuCores - cpu);
    }

    public int getFreeRamMb() {
        return this.totalRamMb - this.usedRamMb;
    }

    public int getFreeCpuCores() {
        return this.totalCpuCores - this.usedCpuCores;
    }

    // Getters and Setters for strict encapsulation
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public int getTotalRamMb() {
        return totalRamMb;
    }

    public void setTotalRamMb(int totalRamMb) {
        this.totalRamMb = totalRamMb;
    }

    public int getTotalCpuCores() {
        return totalCpuCores;
    }

    public void setTotalCpuCores(int totalCpuCores) {
        this.totalCpuCores = totalCpuCores;
    }

    public int getUsedRamMb() {
        return usedRamMb;
    }

    public void setUsedRamMb(int usedRamMb) {
        this.usedRamMb = usedRamMb;
    }

    public int getUsedCpuCores() {
        return usedCpuCores;
    }

    public void setUsedCpuCores(int usedCpuCores) {
        this.usedCpuCores = usedCpuCores;
    }

    @Override
    public String toString() {
        return nodeName + " (Free: " + getFreeRamMb() + " MB RAM, " + getFreeCpuCores() + " Cores)";
    }
}
