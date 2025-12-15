package booku.ui.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*; 
import javafx.stage.Stage;
import java.io.IOException;
import javafx.stage.Modality;

import booku.model.Book;
import booku.util.DatabaseConnection;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

public class AktivitasBukuController2 implements Initializable {

    @FXML private Button btnBukuSayaPinjam;
    @FXML private Button btnTambahBuku;

    @FXML private TableView<Book> tabelMenunggu, tabelDipinjam, tabelTersedia;

    @FXML private TableColumn<Book, String> colJudulMenunggu, colPeminjamMenunggu, colAksiMenunggu;
    @FXML private TableColumn<Book, String> colJudulDipinjam, colPeminjamDipinjam, colAksiDipinjam;
    @FXML private TableColumn<Book, String> colJudulTersedia, colAksiTersedia;

    private ObservableList<Book> listMenunggu = FXCollections.observableArrayList();
    private ObservableList<Book> listDipinjam = FXCollections.observableArrayList();
    private ObservableList<Book> listTersedia = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Navigasi Kembali ke Scene 1
        btnBukuSayaPinjam.setOnAction(event -> {
            try {
                Parent root = FXMLLoader.load(getClass().getResource("/booku/ui/views/AktivitasBuku1.fxml"));
                btnBukuSayaPinjam.getScene().setRoot(root);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // Tombol Tambah Buku Baru
        btnTambahBuku.setOnAction(event -> {
            bukaPopupTambahAtauEdit(null); 
        });

        hubungkanKolom();
        muatDataTawaranSaya();
        
        // Inisialisasi semua tombol aksi untuk ketiga tabel
        setupTombolAksiMenunggu(); // Tabel 1
        setupTombolAksiDipinjam(); // Tabel 2
        setupTombolAksiTersedia(); // Tabel 3
    }

    private void hubungkanKolom() {
        colJudulMenunggu.setCellValueFactory(new PropertyValueFactory<>("judulBuku"));
        colPeminjamMenunggu.setCellValueFactory(new PropertyValueFactory<>("penulis"));

        colJudulDipinjam.setCellValueFactory(new PropertyValueFactory<>("judulBuku"));
        colPeminjamDipinjam.setCellValueFactory(new PropertyValueFactory<>("penulis"));

        colJudulTersedia.setCellValueFactory(new PropertyValueFactory<>("judulBuku"));
    }

    // --- LOGIKA TABEL 1: TERIMA | TOLAK PERMINTAAN ---
    private void setupTombolAksiMenunggu() {
        colAksiMenunggu.setCellFactory(param -> new TableCell<Book, String>() {
            private final Button btnTerima = new Button("Terima");
            private final Button btnTolak = new Button("Tolak");
            private final HBox container = new HBox(5, btnTerima, btnTolak);

            {
                btnTerima.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-cursor: hand;");
                btnTolak.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-cursor: hand;");
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Book buku = getTableView().getItems().get(getIndex());
                    btnTerima.setOnAction(e -> handleUpdateStatus(buku, "Dipinjam", "Terima permintaan pinjam buku ini?"));
                    btnTolak.setOnAction(e -> handleUpdateStatus(buku, "Tersedia", "Tolak permintaan pinjam ini?"));
                    setGraphic(container);
                }
            }
        });
    }

    // --- LOGIKA TABEL 2: INFO | SELESAI (PENGEMBALIAN) ---
    private void setupTombolAksiDipinjam() {
        colAksiDipinjam.setCellFactory(param -> new TableCell<Book, String>() {
            private final Button btnInfo = new Button("Info");
            private final Button btnSelesai = new Button("Selesai");
            private final HBox container = new HBox(5, btnInfo, btnSelesai);

            {
                btnInfo.setStyle("-fx-background-color: #ff9800; -fx-text-fill: white; -fx-cursor: hand;");
                btnSelesai.setStyle("-fx-background-color: #2196f3; -fx-text-fill: white; -fx-cursor: hand;");
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Book buku = getTableView().getItems().get(getIndex());
                    btnInfo.setOnAction(e -> {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Detail Peminjam");
                        alert.setHeaderText("Buku: " + buku.getJudulBuku());
                        alert.setContentText("Peminjam: " + buku.getPenulis() + "\nStatus: Sedang Dipinjam");
                        alert.show();
                    });
                    btnSelesai.setOnAction(e -> handleUpdateStatus(buku, "Tersedia", "Konfirmasi bahwa buku telah dikembalikan?"));
                    setGraphic(container);
                }
            }
        });
    }

    // --- LOGIKA TABEL 3: EDIT | HAPUS ---
    private void setupTombolAksiTersedia() {
        colAksiTersedia.setCellFactory(param -> new TableCell<Book, String>() {
            private final Button btnEdit = new Button("Edit");
            private final Button btnHapus = new Button("Hapus");
            private final HBox container = new HBox(10, btnEdit, btnHapus);

            {
                btnEdit.setStyle("-fx-background-color: #3f51b5; -fx-text-fill: white; -fx-cursor: hand;");
                btnHapus.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-cursor: hand;");
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Book buku = getTableView().getItems().get(getIndex());
                    btnEdit.setOnAction(event -> bukaPopupTambahAtauEdit(buku));
                    btnHapus.setOnAction(event -> handleHapusBuku(buku));
                    setGraphic(container);
                }
            }
        });
    }

    // --- FUNGSI UPDATE STATUS DB UNTUK SEMUA AKSI ---
    private void handleUpdateStatus(Book buku, String statusTarget, String pesanKonfirmasi) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, pesanKonfirmasi, ButtonType.YES, ButtonType.NO);
        if (alert.showAndWait().get() == ButtonType.YES) {
            try (Connection conn = DatabaseConnection.connect()) {
                conn.setAutoCommit(false); // Transaksi
                
                // 1. Update status di tabel buku
                String sqlBuku = "UPDATE buku SET status_penawaran = ? WHERE id_buku = ?";
                PreparedStatement psB = conn.prepareStatement(sqlBuku);
                psB.setString(1, statusTarget);
                psB.setInt(2, buku.getIdBuku());
                psB.executeUpdate();

                // 2. Update status di tabel pinjaman
                // Jika statusTarget 'Tersedia', artinya transaksi selesai atau ditolak
                String statusPinjam = statusTarget.equals("Tersedia") ? "Selesai" : "Dipinjam";
                String sqlPinjam = "UPDATE pinjaman SET status_pinjaman = ? WHERE id_buku = ? AND status_pinjaman != 'Selesai'";
                PreparedStatement psP = conn.prepareStatement(sqlPinjam);
                psP.setString(1, statusPinjam);
                psP.setInt(2, buku.getIdBuku());
                psP.executeUpdate();

                conn.commit();
                muatDataTawaranSaya(); // Refresh Tampilan
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    private void bukaPopupTambahAtauEdit(Book buku) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/PopupTambahBuku.fxml"));
            Parent root = loader.load();
            if (buku != null) {
                PopUpTambahBukuController controller = loader.getController();
                controller.initDataEdit(buku);
            }
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
            muatDataTawaranSaya(); 
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void handleHapusBuku(Book buku) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Hapus penawaran buku: " + buku.getJudulBuku() + "?", ButtonType.OK, ButtonType.CANCEL);
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try (Connection conn = DatabaseConnection.connect();
                     PreparedStatement pstmt = conn.prepareStatement("DELETE FROM buku WHERE id_buku = ?")) {
                    pstmt.setInt(1, buku.getIdBuku());
                    pstmt.executeUpdate();
                    muatDataTawaranSaya();
                } catch (SQLException e) { e.printStackTrace(); }
            }
        });
    }

    private void muatDataTawaranSaya() {
        listMenunggu.clear(); listDipinjam.clear(); listTersedia.clear();
        String sql = "SELECT b.id_buku, b.judul, u.nama_lengkap AS nama_peminjam, p.status_pinjaman, b.status_penawaran " +
                     "FROM buku b " +
                     "LEFT JOIN pinjaman p ON b.id_buku = p.id_buku AND p.status_pinjaman NOT IN ('Selesai', 'Dibatalkan') " +
                     "LEFT JOIN pengguna u ON p.id_peminjam = u.id_pengguna " +
                     "WHERE b.id_pemilik = 1";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id_buku");
                String judul = rs.getString("judul");
                String peminjam = rs.getString("nama_peminjam") == null ? "-" : rs.getString("nama_peminjam");
                String statusP = rs.getString("status_pinjaman");
                String statusB = rs.getString("status_penawaran");

                if ("Menunggu Konfirmasi".equalsIgnoreCase(statusP)) {
                    listMenunggu.add(new Book(id, judul, peminjam, "Menunggu", "Aksi"));
                } else if ("Dipinjam".equalsIgnoreCase(statusP)) {
                    listDipinjam.add(new Book(id, judul, peminjam, "Dipinjam", "Lihat"));
                } else if ("Tersedia".equalsIgnoreCase(statusB)) {
                    listTersedia.add(new Book(id, judul, "-", "Tersedia", "Aksi"));
                }
            }
            tabelMenunggu.setItems(listMenunggu);
            tabelDipinjam.setItems(listDipinjam);
            tabelTersedia.setItems(listTersedia);
        } catch (Exception e) { e.printStackTrace(); }
    }
}