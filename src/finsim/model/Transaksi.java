package finsim.model;

import finsim.exception.NominalTidakValidException;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Kelas abstrak dasar untuk seluruh catatan transaksi keuangan (Pemasukan & Pengeluaran).
 */
public abstract class Transaksi implements Serializable {

    private static final long serialVersionUID = 1L;

    protected String idTransaksi;
    protected LocalDate tanggal;
    protected String kategori;
    protected String deskripsi;
    protected double nominal;

    protected Transaksi(
            String idTransaksi,
            LocalDate tanggal,
            String kategori,
            String deskripsi,
            double nominal) throws NominalTidakValidException {
        if (nominal <= 0 || Double.isNaN(nominal) || Double.isInfinite(nominal)) {
            throw new NominalTidakValidException("Nominal transaksi harus lebih besar dari 0.");
        }
        if (kategori == null || kategori.trim().isEmpty()) {
            throw new NominalTidakValidException("Kategori transaksi tidak boleh kosong.");
        }
        this.idTransaksi = (idTransaksi == null || idTransaksi.isBlank())
                ? "TX-" + System.nanoTime()
                : idTransaksi;
        this.tanggal = (tanggal != null) ? tanggal : LocalDate.now();
        this.kategori = kategori.trim();
        this.deskripsi = (deskripsi == null || deskripsi.isBlank()) ? "-" : deskripsi.trim();
        this.nominal = nominal;
    }

    public abstract String getJenis();

    public abstract double hitungDampakSaldo();

    public abstract String getDetailTambahan();

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public String getKategori() {
        return kategori;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public double getNominal() {
        return nominal;
    }

    public void setNominal(double nominal) throws NominalTidakValidException {
        if (nominal <= 0 || Double.isNaN(nominal)) {
            throw new NominalTidakValidException("Nominal transaksi harus lebih besar dari 0.");
        }
        this.nominal = nominal;
    }

    public String getRingkasan() {
        return String.format("[%s] %s | %s (%s) : Rp %,.0f",
                tanggal, getJenis(), kategori, deskripsi, nominal);
    }
}
