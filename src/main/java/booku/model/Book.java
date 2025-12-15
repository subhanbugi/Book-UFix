package booku.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Book {
    // 1. FIELDS (Variabel Pembungkus Data)
    private final IntegerProperty idBuku; // Tambahan ID untuk identitas database
    private final StringProperty judulBuku;
    private final StringProperty penulis;
    private final StringProperty status;
    private final StringProperty aksi;

    // 2. CONSTRUCTOR
    // Tambahkan 'int idBuku' di parameter pertama
    public Book(int idBuku, String judulBuku, String penulis, String status, String aksi) {
        this.idBuku = new SimpleIntegerProperty(idBuku);
        this.judulBuku = new SimpleStringProperty(judulBuku);
        this.penulis = new SimpleStringProperty(penulis);
        this.status = new SimpleStringProperty(status);
        this.aksi = new SimpleStringProperty(aksi);
    }

    // ==========================================================
    // BAGIAN 1: Property Getters (WAJIB UNTUK TABLEVIEW)
    // ==========================================================
    public IntegerProperty idBukuProperty() {
        return idBuku;
    }

    public StringProperty judulBukuProperty() {
        return judulBuku;
    }

    public StringProperty penulisProperty() {
        return penulis;
    }

    public StringProperty statusProperty() {
        return status;
    }

    public StringProperty aksiProperty() {
        return aksi;
    }

    // ==========================================================
    // BAGIAN 2: Standard Getters (Untuk mengambil nilai asli)
    // ==========================================================
    public int getIdBuku() {
        return idBuku.get();
    }

    public String getJudulBuku() {
        return judulBuku.get();
    }

    public String getPenulis() {
        return penulis.get();
    }

    public String getStatus() {
        return status.get();
    }

    public String getAksi() {
        return aksi.get();
    }

    // ==========================================================
    // BAGIAN 3: Standard Setters (Untuk mengubah nilai)
    // ==========================================================
    public void setIdBuku(int value) {
        idBuku.set(value);
    }

    public void setJudulBuku(String value) {
        judulBuku.set(value);
    }

    public void setPenulis(String value) {
        penulis.set(value);
    }

    public void setStatus(String value) {
        status.set(value);
    }

    public void setAksi(String value) {
        aksi.set(value);
    }
}