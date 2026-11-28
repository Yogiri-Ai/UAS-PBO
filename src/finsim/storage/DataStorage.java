package finsim.storage;

import finsim.exception.KeuanganException;
import finsim.exception.NominalTidakValidException;
import finsim.model.AsetInvestasi;
import finsim.model.Deposito;
import finsim.model.Pemasukan;
import finsim.model.Pengeluaran;
import finsim.model.Pengguna;
import finsim.model.ProfilRisiko;
import finsim.model.ReksaDana;
import finsim.model.Saham;
import finsim.model.TargetTabungan;
import finsim.model.Transaksi;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

/**
 * Mengelola penyimpanan persisten data keuangan ke file lokal serta ekspor ringkasan CSV.
 */
public class DataStorage {

    private final Path filePath;
    private final Path csvSummaryPath;

    public DataStorage(String filePath) {
        this.filePath = Paths.get(filePath);
        Path parent = this.filePath.getParent();
        this.csvSummaryPath = (parent != null)
                ? parent.resolve("ringkasan_keuangan.csv")
                : Paths.get("ringkasan_keuangan.csv");
    }

    public void simpanPengguna(Pengguna pengguna) throws IOException {
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(filePath))) {
            oos.writeObject(pengguna);
        }
        eksporRingkasanCsv(pengguna);
    }

    public Pengguna muatPengguna() throws IOException, ClassNotFoundException {
        if (!Files.exists(filePath)) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(filePath))) {
            return (Pengguna) ois.readObject();
        }
    }

    public void hapusDataTersimpan() throws IOException {
        Files.deleteIfExists(filePath);
    }

    public void eksporRingkasanCsv(Pengguna pengguna) throws IOException {
        if (csvSummaryPath.getParent() != null) {
            Files.createDirectories(csvSummaryPath.getParent());
        }
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(csvSummaryPath, StandardCharsets.UTF_8))) {
            pw.println("RINGKASAN PROFIL");
            pw.printf("Nama,%s%n", escapeCsv(pengguna.getNama()));
            pw.printf("Usia,%d%n", pengguna.getUsia());
            pw.printf("Penghasilan Bulanan,%.0f%n", pengguna.getPenghasilanBulanan());
            pw.printf("Profil Risiko,%s%n", pengguna.getProfilRisiko().name());
            pw.printf("Saldo Utama,%.0f%n", pengguna.getDompet().getSaldoUtama());
            pw.printf("Total Tabungan,%.0f%n", pengguna.getDompet().getTotalTabungan());
            pw.printf("Total Investasi,%.0f%n", pengguna.getPortofolio().getTotalNilaiSekarang());
            pw.printf("Total Kekayaan Bersih,%.0f%n%n", pengguna.getTotalKekayaanBersih());

            pw.println("RIWAYAT TRANSAKSI");
            pw.println("ID,Tanggal,Jenis,Kategori,Deskripsi,Nominal,Detail");
            for (Transaksi t : pengguna.getDompet().getDaftarTransaksi()) {
                pw.printf("%s,%s,%s,%s,%s,%.0f,%s%n",
                        escapeCsv(t.getIdTransaksi()),
                        t.getTanggal(),
                        t.getJenis(),
                        escapeCsv(t.getKategori()),
                        escapeCsv(t.getDeskripsi()),
                        t.getNominal(),
                        escapeCsv(t.getDetailTambahan()));
            }
            pw.println();

            pw.println("PORTOFOLIO INVESTASI");
            pw.println("ID,Jenis,Nama Aset,Modal Awal,Nilai Sekarang,Profit/Loss,Risiko");
            for (AsetInvestasi a : pengguna.getPortofolio().getDaftarAset()) {
                pw.printf("%s,%s,%s,%.0f,%.0f,%.0f,%s%n",
                        escapeCsv(a.getIdAset()),
                        a.getJenisAset(),
                        escapeCsv(a.getNamaAset()),
                        a.getModalAwal(),
                        a.getNilaiSekarang(),
                        a.getKeuntunganRugi(),
                        a.getTingkatRisiko());
            }
        }
    }

    private String escapeCsv(String val) {
        if (val == null) {
            return "";
        }
        if (val.contains(",") || val.contains("\"")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }

    public Path getFilePath() {
        return filePath;
    }

    public Path getCsvSummaryPath() {
        return csvSummaryPath;
    }

    /**
     * Membuat data contoh awal yang realistis untuk demonstrasi aplikasi.
     */
    public static Pengguna buatDataContohDefault() throws KeuanganException {
        Pengguna pengguna = new Pengguna("Fakhri Dinal", 20, 4_500_000, ProfilRisiko.MODERAT);

        pengguna.getDompet().tambahTransaksi(new Pemasukan(
                "TX-001", LocalDate.now().minusDays(18), "Gaji / Uang Saku",
                "Asisten Lab & Kiriman Bulanan", 6_500_000, "Transfer Bank"));
        pengguna.getDompet().tambahTransaksi(new Pemasukan(
                "TX-002", LocalDate.now().minusDays(12), "Freelance",
                "Jasa Pembuatan Aplikasi Kasir", 4_000_000, "Klien Lokal"));
        pengguna.getDompet().tambahTransaksi(new Pemasukan(
                "TX-003", LocalDate.now().minusDays(6), "Bonus",
                "Insentif Proyek Kampus", 2_000_000, "Transfer Bank"));

        pengguna.getDompet().tambahTransaksi(new Pengeluaran(
                "TX-004", LocalDate.now().minusDays(14), "Kost & Makan",
                "Bayar Kost dan Kebutuhan Makan", 1_850_000, "QRIS", true));
        pengguna.getDompet().tambahTransaksi(new Pengeluaran(
                "TX-005", LocalDate.now().minusDays(8), "Transportasi & Kuota",
                "Bensin Motor & Paket Internet", 450_000, "E-Wallet", true));
        pengguna.getDompet().tambahTransaksi(new Pengeluaran(
                "TX-006", LocalDate.now().minusDays(3), "Hiburan",
                "Kopi & Nonton Akhir Pekan", 300_000, "E-Wallet", false));

        TargetTabungan danaDarurat = new TargetTabungan(
                "TG-001", "Dana Darurat", 9_000_000, LocalDate.now().plusMonths(8));
        TargetTabungan laptopBaru = new TargetTabungan(
                "TG-002", "Upgrade Laptop Skripsi", 7_500_000, LocalDate.now().plusMonths(5));
        pengguna.getDompet().tambahTargetTabungan(danaDarurat);
        pengguna.getDompet().tambahTargetTabungan(laptopBaru);
        pengguna.getDompet().alokasiKeTabungan("TG-001", 2_500_000);
        pengguna.getDompet().alokasiKeTabungan("TG-002", 1_400_000);

        pengguna.beliAsetInvestasi(new Deposito(
                "AS-001", "Deposito Bank Mandiri 6 Bln", 1_800_000,
                LocalDate.now().minusDays(4), 0.0525, 6));
        pengguna.beliAsetInvestasi(new ReksaDana(
                "AS-002", "Sucorinvest Stable Fund", 1_700_000,
                LocalDate.now().minusDays(3), "Pendapatan Tetap", 0.082));
        pengguna.beliAsetInvestasi(new Saham(
                "AS-003", "Bank Central Asia Tbk", 1_500_000,
                LocalDate.now().minusDays(2), "BBCA", 1.15));

        return pengguna;
    }
}
