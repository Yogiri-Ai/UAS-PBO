package finsim.model;

import finsim.exception.NominalTidakValidException;
import java.time.LocalDate;

/**
 * Representasi transaksi pengeluaran dana yang mengurangi saldo utama.
 */
public class Pengeluaran extends Transaksi {

    private static final long serialVersionUID = 1L;

    private final String metodePembayaran;
    private final boolean kebutuhanPokok;

    public Pengeluaran(
            String idTransaksi,
            LocalDate tanggal,
            String kategori,
            String deskripsi,
            double nominal,
            String metodePembayaran,
            boolean kebutuhanPokok) throws NominalTidakValidException {
        super(idTransaksi, tanggal, kategori, deskripsi, nominal);
        this.metodePembayaran = (metodePembayaran == null || metodePembayaran.isBlank())
                ? "Tunai/Transfer"
                : metodePembayaran.trim();
        this.kebutuhanPokok = kebutuhanPokok;
    }

    @Override
    public String getJenis() {
        return "PENGELUARAN";
    }

    @Override
    public double hitungDampakSaldo() {
        return -nominal;
    }

    @Override
    public String getDetailTambahan() {
        return metodePembayaran + (kebutuhanPokok ? " (Pokok)" : " (Sekunder/Investasi)");
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public boolean isKebutuhanPokok() {
        return kebutuhanPokok;
    }
}
