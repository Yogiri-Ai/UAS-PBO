package finsim.model;

import finsim.exception.NominalTidakValidException;
import java.time.LocalDate;

/**
 * Representasi transaksi pemasukan dana yang menambah saldo utama.
 */
public class Pemasukan extends Transaksi {

    private static final long serialVersionUID = 1L;

    private final String sumberDana;

    public Pemasukan(
            String idTransaksi,
            LocalDate tanggal,
            String kategori,
            String deskripsi,
            double nominal,
            String sumberDana) throws NominalTidakValidException {
        super(idTransaksi, tanggal, kategori, deskripsi, nominal);
        this.sumberDana = (sumberDana == null || sumberDana.isBlank()) ? "Umum" : sumberDana.trim();
    }

    @Override
    public String getJenis() {
        return "PEMASUKAN";
    }

    @Override
    public double hitungDampakSaldo() {
        return nominal;
    }

    @Override
    public String getDetailTambahan() {
        return "Sumber: " + sumberDana;
    }

    public String getSumberDana() {
        return sumberDana;
    }
}
