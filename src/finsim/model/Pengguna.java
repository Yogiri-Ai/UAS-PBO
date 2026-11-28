package finsim.model;

import finsim.exception.AsetTidakDitemukanException;
import finsim.exception.NominalTidakValidException;
import finsim.exception.SaldoTidakCukupException;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Entitas utama pemilik akun keuangan pribadi dan portofolio investasi.
 */
public class Pengguna implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nama;
    private int usia;
    private double penghasilanBulanan;
    private ProfilRisiko profilRisiko;
    private final DompetKeuangan dompet;
    private final PortofolioInvestasi portofolio;

    public Pengguna(
            String nama,
            int usia,
            double penghasilanBulanan,
            ProfilRisiko profilRisiko) throws NominalTidakValidException {
        if (nama == null || nama.isBlank()) {
            throw new NominalTidakValidException("Nama pengguna tidak boleh kosong.");
        }
        if (usia < 15 || usia > 100) {
            throw new NominalTidakValidException("Usia harus antara 15 hingga 100 tahun.");
        }
        if (penghasilanBulanan < 0) {
            throw new NominalTidakValidException("Penghasilan bulanan tidak boleh negatif.");
        }
        this.nama = nama.trim();
        this.usia = usia;
        this.penghasilanBulanan = penghasilanBulanan;
        this.profilRisiko = (profilRisiko != null) ? profilRisiko : ProfilRisiko.MODERAT;
        this.dompet = new DompetKeuangan(0.0);
        this.portofolio = new PortofolioInvestasi();
    }

    /**
     * Membeli aset investasi baru menggunakan saldo utama dompet secara atomik.
     */
    public void beliAsetInvestasi(AsetInvestasi aset)
            throws NominalTidakValidException, SaldoTidakCukupException {
        if (aset == null) {
            throw new NominalTidakValidException("Aset investasi tidak boleh null.");
        }
        Pengeluaran catatBeli = new Pengeluaran(
                "TX-INV-" + (dompet.getDaftarTransaksi().size() + 1),
                LocalDate.now(),
                DompetKeuangan.KATEGORI_INVESTASI,
                "Beli " + aset.getJenisAset() + " - " + aset.getNamaAset(),
                aset.getModalAwal(),
                "Dompet Utama",
                false);
        dompet.tambahTransaksi(catatBeli);
        portofolio.tambahAset(aset);
    }

    /**
     * Mencairkan aset investasi menjadi saldo utama dan mencatat pemasukan pencairan.
     */
    public double jualAsetInvestasi(String idAset)
            throws AsetTidakDitemukanException, NominalTidakValidException, SaldoTidakCukupException {
        AsetInvestasi target = portofolio.cariAset(idAset);
        String namaAset = target.getNamaAset();
        double nilaiCair = portofolio.cairkanAset(idAset);
        if (nilaiCair > 0) {
            Pemasukan catatJual = new Pemasukan(
                    "TX-CAIR-" + System.nanoTime(),
                    LocalDate.now(),
                    "Pencairan Investasi",
                    "Jual/Cairkan " + namaAset,
                    nilaiCair,
                    "Portofolio Investasi");
            dompet.tambahTransaksi(catatJual);
        }
        return nilaiCair;
    }

    public double getTotalKekayaanBersih() {
        return dompet.getSaldoUtama()
                + dompet.getTotalTabungan()
                + portofolio.getTotalNilaiSekarang();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) throws NominalTidakValidException {
        if (nama == null || nama.isBlank()) {
            throw new NominalTidakValidException("Nama pengguna tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public int getUsia() {
        return usia;
    }

    public void setUsia(int usia) throws NominalTidakValidException {
        if (usia < 15 || usia > 100) {
            throw new NominalTidakValidException("Usia harus antara 15 hingga 100 tahun.");
        }
        this.usia = usia;
    }

    public double getPenghasilanBulanan() {
        return penghasilanBulanan;
    }

    public void setPenghasilanBulanan(double penghasilanBulanan) throws NominalTidakValidException {
        if (penghasilanBulanan < 0) {
            throw new NominalTidakValidException("Penghasilan bulanan tidak boleh negatif.");
        }
        this.penghasilanBulanan = penghasilanBulanan;
    }

    public ProfilRisiko getProfilRisiko() {
        return profilRisiko;
    }

    public void setProfilRisiko(ProfilRisiko profilRisiko) {
        if (profilRisiko != null) {
            this.profilRisiko = profilRisiko;
        }
    }

    public DompetKeuangan getDompet() {
        return dompet;
    }

    public PortofolioInvestasi getPortofolio() {
        return portofolio;
    }
}
