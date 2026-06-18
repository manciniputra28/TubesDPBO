public class App {
    public static void main(String[] args) {
        System.out.println("=============================================");
        System.out.println("   SIMULASI EKOSISTEM NYX NETWORKS JAVA OOP  ");
        System.out.println("   Tugas Besar Dasar Pemrograman Berorientasi Objek");
        System.out.println("   ");
        System.out.println("   Disusun Oleh:");
        System.out.println("   - Mancini Putra Rachmadhandy (NIM: 103082400045)");
        System.out.println("   - Paulus Tristan Wiratama (NIM: 103082400007)");
        System.out.println("=============================================");
          
        User admin = new User(1, "Mancini Admin", "admin@nyx.net", "admin");  
        User customer1 = new User(2, "Mancini Putra", "mancini@nyx.net", "customer");  
        User customer2 = new User(3, "Paulus Tristan", "tristan@nyx.net", "customer");  
          
        Node sbyNode01 = new Node(1, "ID-SBY-NODE01", 32768, 16); // 32GB RAM, 16 Cores  
        System.out.println("[Infrastruktur] Node " + sbyNode01.getNodeName() + " Aktif.");  
        System.out.println("[Kapasitas Awal] RAM: " + sbyNode01.getFreeRamMb() + " MB | CPU: " + sbyNode01.getFreeCpuCores() + " Cores");

        // SKU-01: Provisi Berhasil  
        System.out.println("\n--- SKU-01: Provisi Valid ---");  
        int ramReq1 = 8192; int cpuReq1 = 4;  
        if (sbyNode01.allocateResource(ramReq1, cpuReq1)) {  
            ServerInstance inst1 = new ServerInstance(1, "Prod-Webserver", ramReq1, cpuReq1, customer1, sbyNode01);  
            System.out.println("Instans '" + inst1.getInstanceName() + "' Berhasil Dibuat.");  
            System.out.println("Status Operasional: " + inst1.getStatus());  
        }  
        System.out.println("[Sisa Node] RAM: " + sbyNode01.getFreeRamMb() + " MB | CPU: " + sbyNode01.getFreeCpuCores() + " Cores");

        // SKU-02: Proteksi Overcommit Melebihi Batas  
        System.out.println("\n--- SKU-02: Proteksi Overcommit Hardware ---");  
        int ramReq2 = 32768; int cpuReq2 = 8;  
        System.out.println("Mencoba meminta resource sebesar " + ramReq2 + " MB RAM...");  
        if (!sbyNode01.checkCapacity(ramReq2, cpuReq2)) {  
            System.out.println("Hasil: Alokasi Ditolak! Proteksi Overcommit Berjalan Sempurna.");  
        }

        // SKU-03: Otomasi Penangguhan Tagihan Jatuh Tempo  
        System.out.println("\n--- SKU-03: Otomasi Penangguhan Billing ---");  
        ServerInstance inst2 = new ServerInstance(2, "Staging-API-Box", 4096, 2, customer2, sbyNode01);  
        System.out.println("Instans: " + inst2.getInstanceName() + " | Status Awal: " + inst2.getStatus());  
        System.out.println("[Billing] Invoice ID #929 Terdeteksi OVERDUE!");  
        inst2.suspendIfOverdue(true);  
        System.out.println("Instans: " + inst2.getInstanceName() + " | Status Terbaru: " + inst2.getStatus());

        // SKU-04: Reaktivasi Instans Pasca Pelunasan  
        System.out.println("\n--- SKU-04: Reaktivasi Instans ---");  
        System.out.println("[Billing] Pembayaran Invoice ID #929 Dikonfirmasi Lunas!");  
        inst2.reactivate();  
        System.out.println("Instans: " + inst2.getInstanceName() + " | Status Pasca Reaktivasi: " + inst2.getStatus());  
        System.out.println("=============================================");  
    }  
}
