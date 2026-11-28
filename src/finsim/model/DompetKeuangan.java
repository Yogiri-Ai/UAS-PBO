package finsim.model;

import finsim.exception.AsetTidakDitemukanException;
import finsim.exception.NominalTidakValidException;
import finsim.exception.SaldoTidakCukupException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mengelola saldo utama, riwayat transaksi, dan target tabungan pengguna.
 */
public class DompetKeuangan implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String KATEGORI_ALOKASI_TABUNGAN = "Alokasi Tabungan";
    public static final String KATEGORI_INVESTASI = "Investasi";

    private double saldoUtama;
    private final List<Transaksi> daftarTransaksi;
    private final List<TargetTabungan> daftarTabungan;

    public DompetKeuangan(double saldoAwal) throws NominalTidakValidException {
        if (saldoAwal < 0 || Double.isNaN(saldoAwal)) {
            throw new NominalTidakValidException("Saldo awal tidak boleh negatif.");
        }
        this.saldoUtama = saldoAwal;
        this.daftarTransaksi = new ArrayList<>();
        this.daftarTabungan = new ArrayList<>();
    }

    public void tambahTransaksi(Transaksi transaksi)
            throws SaldoTidakCukupException, NominalTidakValidException {
        if (transaksi == null) {
            throw new NominalTidakValidException("Objek transaksi tidak boleh null.");
        }
        double dampak = transaksi.hitungDampakSaldo();
        if (dampak < 0 && (saldoUtama + dampak) < 0) {
            throw new SaldoTidakCukupException(saldoUtama, -dampak);
        }
        saldoUtama += dampak;
        daftarTransaksi.add(transaksi);
    }

    public void tambahTargetTabungan(TargetTabungan target) throws NominalTidakValidException {
        if (target == null) {
            throw new NominalTidakValidException("Target tabungan tidak boleh null.");
        }
        daftarTabungan.add(target);
    }

    public TargetTabungan cariTargetTabungan(String idTarget) throws AsetTidakDitemukanException {
        for (TargetTabungan target : daftarTabungan) {
            if (target.getIdTarget().equals(idTarget)) {
                return target;
            }
        }
        throw new AsetTidakDitemukanException(idTarget);
    }

    public void alokasiKeTabungan(String idTarget, double nominal)
            throws NominalTidakValidException, SaldoTidakCukupException, AsetTidakDitemukanException {
        if (nominal <= 0 || Double.isNaN(nominal)) {
            throw new NominalTidakValidException("Nominal alokasi tabungan harus lebih besar dari 0.");
        }
        TargetTabungan target = cariTargetTabungan(idTarget);
        if (saldoUtama < nominal) {
            throw new SaldoTidakCukupException(saldoUtama, nominal);
        }
        Pengeluaran catatAlokasi = new Pengeluaran(
                "TX-TAB-" + (daftarTransaksi.size() + 1),
                LocalDate.now(),
                KATEGORI_ALOKASI_TABUNGAN,
                "Setor ke " + target.getNamaTarget(),
                nominal,
                "Dompet Utama",
                true);
        tambahTransaksi(catatAlokasi);
        target.tambahDana(nominal);
    }

    public double getSaldoUtama() {
        return saldoUtama;
    }

    public double getTotalPemasukan() {
        double total = 0;
        for (Transaksi t : daftarTransaksi) {
            if (t instanceof Pemasukan) {
                total += t.getNominal();
            }
        }
        return total;
    }

    /**
     * Total seluruh arus keluar termasuk alokasi tabungan dan pembelian aset investasi.
     */
    public double getTotalPengeluaran() {
        double total = 0;
        for (Transaksi t : daftarTransaksi) {
            if (t instanceof Pengeluaran) {
                total += t.getNominal();
            }
        }
        return total;
    }

    /**
     * Total pengeluaran konsumsi riil (tidak menghitung mutasi ke tabungan atau pembelian investasi).
     */
    public double getTotalPengeluaranKonsumsi() {
        double total = 0;
        for (Transaksi t : daftarTransaksi) {
            if (t instanceof Pengeluaran && !isMutasiAset(t.getKategori())) {
                total += t.getNominal();
            }
        }
        return total;
    }

    private boolean isMutasiAset(String kategori) {
        return KATEGORI_ALOKASI_TABUNGAN.equalsIgnoreCase(kategori)
                || KATEGORI_INVESTASI.equalsIgnoreCase(kategori);
    }

    public double getTotalTabungan() {
        double total = 0;
        for (TargetTabungan target : daftarTabungan) {
            total += target.getDanaTerkumpul();
        }
        return total;
    }

    public Map<String, Double> getRingkasanPengeluaranPerKategori() {
        Map<String, Double> ringkasan = new LinkedHashMap<>();
        for (Transaksi t : daftarTransaksi) {
            if (t instanceof Pengeluaran && !isMutasiAset(t.getKategori())) {
                ringkasan.merge(t.getKategori(), t.getNominal(), Double::sum);
            }
        }
        return ringkasan;
    }

    public List<Transaksi> getDaftarTransaksi() {
        return Collections.unmodifiableList(daftarTransaksi);
    }

    public List<TargetTabungan> getDaftarTabungan() {
        return Collections.unmodifiableList(daftarTabungan);
    }
}
