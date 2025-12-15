package booku.ui.controller; // Sesuaikan dengan package Anda (misal: com.mycompany.trialbooku)

import booku.model.Book;
import booku.util.DatabaseConnection; 

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Callback;

public class AktivitasBukuController1 implements Initializable {
    
    @FXML
    private Button btnBukuSayaTawarkan;

    @FXML
    private TableView<Book> tabelBuku;
    
    // Kita butuh akses ke kolom Aksi untuk mengubahnya jadi tombol
    @FXML
    private TableColumn<Book, String> colAksi; 

    private ObservableList<Book> dataBuku = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        btnBukuSayaTawarkan.setOnAction(event -> {
            try {
                // Pastikan path-nya benar (AktivitasBuku2.fxml)
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/booku/ui/views/AktivitasBuku2.fxml"));
                javafx.scene.Parent root = loader.load();
                
                // Ambil stage dan ganti scene
                javafx.stage.Stage stage = (javafx.stage.Stage) btnBukuSayaTawarkan.getScene().getWindow();
                stage.setScene(new javafx.scene.Scene(root));
                stage.show();
            } catch (java.io.IOException e) {
                e.printStackTrace();
            }
        });
        
        
        // 1. Atur agar kolom Aksi berisi Tombol, bukan cuma teks
        aturTombolAksi();

        // 2. Ambil data dari database
        loadDataDariDatabase();
        
        // 3. Masukkan data ke tabel
        tabelBuku.setItems(dataBuku);
    }

    private void loadDataDariDatabase() {
        dataBuku.clear(); // Bersihkan data lama agar tidak dobel
        
        // Query disesuaikan dengan struktur tabel pinjaman Anda
        String query = "SELECT b.id_buku, b.judul, b.penulis, p.status_pinjaman " +
                       "FROM pinjaman p " +
                       "JOIN buku b ON p.id_buku = b.id_buku " +
                       "WHERE p.id_peminjam = ?"; 

        try (Connection conn = DatabaseConnection.connect()) {
            if (conn == null) return;

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, 1); // ID User = 1 (Cipung)

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id= rs.getInt("id_buku");
                String judul = rs.getString("judul");
                String penulis = rs.getString("penulis");
                String statusDB = rs.getString("status_pinjaman"); // Ambil dari status_pinjaman
                
                // --- LOGIKA STATUS ---
                // Mapping: Apa yang tertulis di DB vs Apa yang tampil di Layar
                String statusTampil = statusDB; 
                String aksiTeks = "";

                if (statusDB.equalsIgnoreCase("Dipinjam")) {
                    statusTampil = "Meminjam"; // Sesuai desain Anda
                    aksiTeks = "Kembalikan";
                } else if (statusDB.equalsIgnoreCase("Menunggu Konfirmasi")) {
                    statusTampil = "Menunggu Konfirmasi";
                    aksiTeks = "Batalkan"; // Opsional: kalau mau bisa batal request
                } else {
                    aksiTeks = "Detail";
                }

                // Masukkan ke Model Book
                dataBuku.add(new Book(id, judul, penulis, statusTampil, aksiTeks));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- LOGIKA TOMBOL & POPUP (CellFactory) ---
    private void aturTombolAksi() {
        Callback<TableColumn<Book, String>, TableCell<Book, String>> cellFactory = (TableColumn<Book, String> param) -> {
            return new TableCell<Book, String>() {
                final Button btn = new Button();

                @Override
                public void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                        setText(null);
                    } else {
                        // 'item' adalah teks yang kita set di Model (misal: "Kembalikan")
                        btn.setText(item);
                        
                        // Style tombol biar cantik (mirip desain biru)
                        btn.setStyle("-fx-background-color: #3f51b5; -fx-text-fill: white; -fx-cursor: hand;");

                        // Aksi saat tombol diklik
                        btn.setOnAction(event -> {
                            Book bukuDipilih = getTableView().getItems().get(getIndex());
                            
                            if (item.equals("Kembalikan")) {
                                tampilkanPopupPengembalian(bukuDipilih);
                            } else {
                                System.out.println("Tombol lain diklik: " + item);
                            }
                        });
                        
                        setGraphic(btn);
                        setText(null);
                    }
                }
            };
        };
        colAksi.setCellFactory(cellFactory);
    }

    private void tampilkanPopupPengembalian(Book buku) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Pengembalian");
        alert.setHeaderText("Kembalikan Buku?");
        alert.setContentText("Apakah Anda yakin ingin mengembalikan buku: " + buku.getJudulBuku() + "?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // TODO: Di sini nanti tambahkan kode SQL UPDATE ke database untuk mengubah status jadi 'Selesai'
                System.out.println("Buku " + buku.getJudulBuku() + " dikembalikan!");
                
                // Hapus baris dari tabel agar update (simulasi)
                dataBuku.remove(buku);  
                }
            });
//        if (response == ButtonType.OK) {
//    // 1. Query SQL untuk mengajukan pengembalian
//    String sql = "UPDATE pinjaman p " +
//                 "JOIN buku b ON p.id_buku = b.id_buku " +
//                 "SET p.status_pinjaman = 'Menunggu Konfirmasi Pengembalian' " +
//                 "WHERE b.judul = ? AND p.status_pinjaman = 'Dipinjam'";
//
//    try (Connection conn = booku.util.KoneksiDB.connect();
//         PreparedStatement pstmt = conn.prepareStatement(sql)) {
//        
//        pstmt.setString(1, buku.getJudulBuku());
//        int rowsAffected = pstmt.executeUpdate();
//        
//        if (rowsAffected > 0) {
//            // 2. Update data di memori aplikasi (biar tampilan langsung berubah)
//            buku.setStatus("Menunggu Konfirmasi Pengembalian");
//            buku.setAksi("Proses..."); // Mengubah teks tombol agar tidak bisa diklik lagi
//            
//            // 3. Refresh tabel agar perubahan terlihat
//            tabelBuku.refresh();
//
//            // 4. Beri tahu pengguna
//            Alert info = new Alert(Alert.AlertType.INFORMATION);
//            info.setHeaderText("Permintaan Terkirim");
//            info.setContentText("Silakan serahkan buku ke pemilik. Status akan berubah setelah dikonfirmasi pemilik.");
//            info.show();
//        }
//    } catch (Exception e) {
//        e.printStackTrace();
//    }
//}
    }
}