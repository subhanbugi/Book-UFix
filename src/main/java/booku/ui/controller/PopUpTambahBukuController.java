package booku.ui.controller;

import booku.model.Book;
import booku.util.DatabaseConnection;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class PopUpTambahBukuController implements Initializable {

    @FXML private TextField txtJudul, txtPenulis, txtISBN, txtPenerbit, txtPoin;
    @FXML private ComboBox<String> cbKondisi;
    @FXML private TextArea txtDeskripsi;

    private boolean isEditMode = false;
    private int idBukuEdit;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbKondisi.getItems().addAll("Mulus/Baru", "Bagus", "Lecet Wajar", "Lama");
    }

    public void initDataEdit(Book buku) {
        this.isEditMode = true;
        this.idBukuEdit = buku.getIdBuku();
        txtJudul.setText(buku.getJudulBuku());
        txtPenulis.setText(buku.getPenulis());
        // Ambil data lengkap dari DB karena TableView mungkin tidak menampilkan semua kolom
        muatDataLengkapBuku(buku.getIdBuku());
    }

    private void muatDataLengkapBuku(int id) {
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT isbn, penerbit, poin_per_hari, deskripsi_kondisi FROM buku WHERE id_buku=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                txtISBN.setText(rs.getString("isbn"));
                txtPenerbit.setText(rs.getString("penerbit"));
                txtPoin.setText(String.valueOf(rs.getInt("poin_per_hari")));
                cbKondisi.setValue(rs.getString("deskripsi_kondisi"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @FXML
    private void handleSimpan() {
        String query;
        if (isEditMode) {
            query = "UPDATE buku SET judul=?, penulis=?, isbn=?, penerbit=?, poin_per_hari=?, deskripsi_kondisi=? WHERE id_buku=?";
        } else {
            query = "INSERT INTO buku (judul, penulis, isbn, penerbit, poin_per_hari, deskripsi_kondisi, id_pemilik, status_penawaran, tanggal_ditawarkan) VALUES (?,?,?,?,?,?,1,'Tersedia',NOW())";
        }

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, txtJudul.getText());
            ps.setString(2, txtPenulis.getText());
            ps.setString(3, txtISBN.getText());
            ps.setString(4, txtPenerbit.getText());
            ps.setInt(5, Integer.parseInt(txtPoin.getText()));
            ps.setString(6, cbKondisi.getValue());
            if (isEditMode) ps.setInt(7, idBukuEdit);

            ps.executeUpdate();
            ((Stage) txtJudul.getScene().getWindow()).close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML private void handleBatal() { ((Stage) txtJudul.getScene().getWindow()).close(); }
}