# TubesDPBO - Nyx Networks Hosting Panel

Aplikasi Desktop berbasis **Java OOP** (Object-Oriented Programming) yang dirancang untuk mengelola siklus hidup *Virtual Server Instances* (kontainer/virtual machine) dengan alokasi sumber daya (*resource allocation*) dinamis secara aman, mencegah overcommit kapasitas perangkat keras, dan mengintegrasikan status penagihan (*billing*) secara otomatis menggunakan database relasional local **SQLite**.

Aplikasi ini dilengkapi dengan antarmuka grafis (**GUI**) modern yang bersih menggunakan **FlatLaf (Flat Dark Look and Feel)**.

---

## 👥 Anggota Tim
*   **Mancini Putra Rachmadhandy** - NIM: `103082400045`
*   **Paulus Tristan Wiratama** - NIM: `103082400007`

---

## 🛠️ Fitur Utama
1.  **Dashboard Overview**: Memantau statistik global klaster seperti jumlah *physical nodes*, total penggunaan RAM, total alokasi CPU Cores, dan jumlah *server instances* (Active/Suspended).
2.  **Hardware Nodes Management**: Pengelolaan *server fisik* (nodes) dengan pemantauan kapasitas RAM & CPU secara real-time.
3.  **User Accounts Management**: Pendaftaran akun *customer* dan *administrator*.
4.  **Virtual Server Deployment (Dynamic Resource Allocation)**: Provisi VM secara dinamis dengan mitigasi **Overcommit Prevention** di level runtime Java.
5.  **Billing Automation**: Fitur untuk melakukan *suspension* instans secara otomatis apabila tagihan melewati jatuh tempo (*overdue*), serta reaktivasi instans secara langsung setelah pelunasan invoice terkonfirmasi.
6.  **Local Persistence**: Menggunakan SQLite (`nyx_hosting.db`) melalui standard JDBC driver untuk menyimpan seluruh status dan entitas.

---

## 📂 Struktur Project (Maven)
```text
TubesDPBO/
├── pom.xml                      # Maven project configuration & dependencies
├── README.md                    # Dokumentasi project
├── nyx_hosting.db               # Local database file (auto-generated)
└── src/
    └── main/
        └── java/
            └── com/
                └── nyx/
                    ├── App.java                   # Main entry point & seeding data
                    ├── db/
                    │   └── DatabaseManager.java   # Koneksi & kueri SQLite CRUD
                    ├── gui/
                    │   └── MainFrame.java         # Swing GUI Layout & event handling
                    └── model/
                        ├── User.java              # Blueprint kelas User
                        ├── Node.java              # Blueprint kelas Node
                        └── ServerInstance.java    # Blueprint kelas ServerInstance
```

---

## 🚀 Cara Menjalankan Aplikasi

### Prasyarat
*   Java Development Kit (JDK) 17 atau versi terbaru.
*   Apache Maven 3.x.

### Langkah-Langkah:
1.  Buka terminal di direktori root project.
2.  Kompilasi source code:
    ```bash
    mvn clean compile
    ```
3.  Jalankan aplikasi GUI:
    ```bash
    mvn exec:java
    ```

---

## 🧪 Skenario Pengujian (Test Cases / SKU)
*   **SKU-01 (Provisi Valid)**: Pengujian alokasi instans baru `Prod-Webserver` (8GB RAM, 4 Cores) untuk pengguna *Mancini Putra* pada node `ID-SBY-NODE01`. Hasil: **Sukses**, kapasitas node berkurang secara akurat.
*   **SKU-02 (Proteksi Overcommit)**: Mencoba membuat instans baru dengan spesifikasi melebihi sisa kapasitas hardware node. Hasil: **Ditolak oleh sistem** dengan dialog error pencegahan overcommit.
*   **SKU-03 (Automated Suspension)**: Mengubah status instans milik *Paulus Tristan* menjadi `suspended` akibat invoice overdue. Hasil: **Status berubah menjadi suspended** seketika.
*   **SKU-04 (Reaktivasi Instans)**: Memulihkan kembali instans yang ditangguhkan menjadi `active` setelah konfirmasi pembayaran lunas. Hasil: **Status kembali menjadi active**.
