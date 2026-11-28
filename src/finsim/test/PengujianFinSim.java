package finsim.test;

import finsim.exception.AsetTidakDitemukanException;
import finsim.exception.NominalTidakValidException;
import finsim.exception.SaldoTidakCukupException;
import finsim.model.Deposito;
import finsim.model.HasilProyeksiAset;
import finsim.model.Pemasukan;
import finsim.model.Pengeluaran;
import finsim.model.Pengguna;
import finsim.model.ProfilRisiko;
import finsim.model.ReksaDana;
import finsim.model.Saham;
import finsim.model.SkenarioPasar;
import finsim.model.TargetTabungan;
import finsim.service.PenasihatInvestasi;
import finsim.service.SimulatorInvestasi;
import finsim.storage.DataStorage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Suite pengujian terotomasi dengan 12 skenario uji fungsional & validasi aturan bisnis FinSim.
 */
public class PengujianFinSim {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println(" PENGUJIAN OTOMATIS FINSIM (D16) - 12 SKENARIO PENGUJIAN");
        System.out.println("============================================================");

        uji("T01", "Pemasukan valid menambah saldo utama", PengujianFinSim::test01PemasukanValid);
        uji("T02", "Pengeluaran valid mengurangi saldo utama", PengujianFinSim::test02PengeluaranValid);
        uji("T03", "Validasi nominal <= 0 melempar NominalTidakValidException", PengujianFinSim::test03NominalTidakValid);
        uji("T04", "Pengeluaran melebihi saldo melempar SaldoTidakCukupException", PengujianFinSim::test04SaldoTidakCukup);
        uji("T05", "Target tabungan dan alokasi dana mencapai status TERCAPAI", PengujianFinSim::test05TargetTabunganTercapai);
        uji("T06", "Pembelian aset investasi memotong saldo & masuk portofolio", PengujianFinSim::test06BeliAsetInvestasi);
        uji("T07", "Pencairan aset investasi mengembalikan dana ke saldo", PengujianFinSim::test07CairkanAset);
        uji("T08", "Pencairan ID aset tidak ada melempar AsetTidakDitemukanException", PengujianFinSim::test08AsetTidakDitemukan);
        uji("T09", "Simulasi polimorfik skenario OPTIMIS (Untung)", PengujianFinSim::test09SimulasiOptimis);
        uji("T10", "Simulasi polimorfik skenario KRISIS (Deposito aman, Saham turun)", PengujianFinSim::test10SimulasiKrisis);
        uji("T11", "Evaluasi profil risiko & rekomendasi PenasihatInvestasi", PengujianFinSim::test11ProfilRisikoDanRekomendasi);
        uji("T12", "Persistensi simpan & muat data lokal via DataStorage", PengujianFinSim::test12SimpanMuatData);

        System.out.println("------------------------------------------------------------");
        System.out.printf("RINGKASAN: %d LULUS, %d GAGAL dari %d skenario.%n",
                passed, failed, (passed + failed));
        System.out.println("============================================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    @FunctionalInterface
    interface TestCase {
        void run() throws Exception;
    }

    private static void uji(String kode, String deskripsi, TestCase tc) {
        try {
            tc.run();
            passed++;
            System.out.printf("[PASS] %s - %s%n", kode, deskripsi);
        } catch (Throwable t) {
            failed++;
            System.out.printf("[FAIL] %s - %s -> %s%n", kode, deskripsi, t.getMessage());
            t.printStackTrace(System.out);
        }
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }

    private static void assertEquals(double expected, double actual, double delta, String msg) {
        if (Math.abs(expected - actual) > delta) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void assertEquals(int expected, int actual, String msg) {
        if (expected != actual) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static Pengguna buatPenggunaDenganSaldo(double saldo) throws Exception {
        Pengguna p = new Pengguna("Tester", 21, 5_000_000, ProfilRisiko.MODERAT);
        if (saldo > 0) {
            p.getDompet().tambahTransaksi(new Pemasukan(
                    "TX-INIT", LocalDate.now(), "Saldo Awal", "Modal Uji", saldo, "Bank"));
        }
        return p;
    }

    private static void test01PemasukanValid() throws Exception {
        Pengguna p = buatPenggunaDenganSaldo(1_000_000);
        p.getDompet().tambahTransaksi(new Pemasukan(
                "TX-1", LocalDate.now(), "Bonus", "Bonus Proyek", 500_000, "Klien"));
        assertEquals(1_500_000, p.getDompet().getSaldoUtama(), 0.01, "Saldo harus 1.500.000");
        assertEquals(1_500_000, p.getDompet().getTotalPemasukan(), 0.01, "Total pemasukan harus 1.500.000");
    }

    private static void test02PengeluaranValid() throws Exception {
        Pengguna p = buatPenggunaDenganSaldo(1_000_000);
        p.getDompet().tambahTransaksi(new Pengeluaran(
                "TX-2", LocalDate.now(), "Makan", "Makan Siang", 250_000, "QRIS", true));
        assertEquals(750_000, p.getDompet().getSaldoUtama(), 0.01, "Saldo tersisa harus 750.000");
        assertEquals(250_000, p.getDompet().getTotalPengeluaran(), 0.01, "Total pengeluaran harus 250.000");
    }

    private static void test03NominalTidakValid() throws Exception {
        boolean tertangkap = false;
        try {
            new Pemasukan("TX-ERR", LocalDate.now(), "Gaji", "Minus", -100_000, "Bank");
        } catch (NominalTidakValidException ex) {
            tertangkap = true;
        }
        assertTrue(tertangkap, "Nominal negatif wajib melempar NominalTidakValidException");
    }

    private static void test04SaldoTidakCukup() throws Exception {
        Pengguna p = buatPenggunaDenganSaldo(500_000);
        boolean tertangkap = false;
        try {
            p.getDompet().tambahTransaksi(new Pengeluaran(
                    "TX-OVER", LocalDate.now(), "Belanja", "Gadget", 1_000_000, "Transfer", false));
        } catch (SaldoTidakCukupException ex) {
            tertangkap = true;
        }
        assertTrue(tertangkap, "Pengeluaran melebihi saldo wajib melempar SaldoTidakCukupException");
        assertEquals(500_000, p.getDompet().getSaldoUtama(), 0.01, "Saldo tidak boleh berubah saat gagal");
    }

    private static void test05TargetTabunganTercapai() throws Exception {
        Pengguna p = buatPenggunaDenganSaldo(3_000_000);
        TargetTabungan target = new TargetTabungan("TG-UJI", "Beli Monitor", 2_000_000, LocalDate.now().plusMonths(3));
        p.getDompet().tambahTargetTabungan(target);
        p.getDompet().alokasiKeTabungan("TG-UJI", 2_000_000);
        assertTrue(target.isTercapai(), "Target tabungan harus berstatus TERCAPAI");
        assertEquals(100.0, target.getPersentaseTercapai(), 0.01, "Persentase harus 100%");
        assertEquals(1_000_000, p.getDompet().getSaldoUtama(), 0.01, "Saldo utama harus berkurang ke 1.000.000");
    }

    private static void test06BeliAsetInvestasi() throws Exception {
        Pengguna p = buatPenggunaDenganSaldo(5_000_000);
        p.beliAsetInvestasi(new Saham("AS-BBCA", "Saham BBCA", 2_000_000, LocalDate.now(), "BBCA", 1.2));
        assertEquals(3_000_000, p.getDompet().getSaldoUtama(), 0.01, "Saldo harus terpotong 2.000.000");
        assertEquals(1, p.getPortofolio().getDaftarAset().size(), "Portofolio harus memiliki 1 aset");
        assertEquals(5_000_000, p.getTotalKekayaanBersih(), 0.01, "Net worth tetap 5.000.000");
    }

    private static void test07CairkanAset() throws Exception {
        Pengguna p = buatPenggunaDenganSaldo(2_000_000);
        Deposito depo = new Deposito("AS-DEPO", "Deposito BRI", 1_000_000, LocalDate.now(), 0.06, 12);
        p.beliAsetInvestasi(depo);
        depo.terapkanNilaiBaru(1_060_000);
        double cair = p.jualAsetInvestasi("AS-DEPO");
        assertEquals(1_060_000, cair, 0.01, "Nilai pencairan harus 1.060.000");
        assertEquals(2_060_000, p.getDompet().getSaldoUtama(), 0.01, "Saldo akhir harus 2.060.000");
        assertTrue(p.getPortofolio().getDaftarAset().isEmpty(), "Portofolio harus kosong setelah pencairan");
    }

    private static void test08AsetTidakDitemukan() throws Exception {
        Pengguna p = buatPenggunaDenganSaldo(1_000_000);
        boolean tertangkap = false;
        try {
            p.jualAsetInvestasi("ID-TIDAK-ADA");
        } catch (AsetTidakDitemukanException ex) {
            tertangkap = true;
        }
        assertTrue(tertangkap, "ID aset fiktif wajib melempar AsetTidakDitemukanException");
    }

    private static void test09SimulasiOptimis() throws Exception {
        Pengguna p = buatPenggunaDenganSaldo(10_000_000);
        p.beliAsetInvestasi(new Deposito("D1", "Deposito A", 1_000_000, LocalDate.now(), 0.06, 12));
        p.beliAsetInvestasi(new ReksaDana("R1", "Reksa Dana B", 1_000_000, LocalDate.now(), "Campuran", 0.08));
        p.beliAsetInvestasi(new Saham("S1", "Saham C", 1_000_000, LocalDate.now(), "TLKM", 1.2));

        SimulatorInvestasi sim = new SimulatorInvestasi();
        List<HasilProyeksiAset> hasil = sim.jalankanSimulasi(p.getPortofolio(), SkenarioPasar.OPTIMIS, 12, false);
        assertEquals(3, hasil.size(), 0.01, "Harus ada 3 hasil proyeksi");
        // Pada kondisi optimis +18%, return Saham > Reksa Dana > Deposito
        assertTrue(hasil.get(2).getNilaiProyeksi() > hasil.get(1).getNilaiProyeksi(),
                "Pada skenario OPTIMIS, proyeksi Saham harus lebih tinggi daripada Reksa Dana");
        assertTrue(hasil.get(1).getNilaiProyeksi() > hasil.get(0).getNilaiProyeksi(),
                "Pada skenario OPTIMIS, proyeksi Reksa Dana harus lebih tinggi daripada Deposito");
    }

    private static void test10SimulasiKrisis() throws Exception {
        Pengguna p = buatPenggunaDenganSaldo(10_000_000);
        p.beliAsetInvestasi(new Deposito("D1", "Deposito Aman", 1_000_000, LocalDate.now(), 0.05, 12));
        p.beliAsetInvestasi(new Saham("S1", "Saham Agresif", 1_000_000, LocalDate.now(), "GOTO", 1.5));

        SimulatorInvestasi sim = new SimulatorInvestasi();
        List<HasilProyeksiAset> hasil = sim.jalankanSimulasi(p.getPortofolio(), SkenarioPasar.KRISIS, 12, true);
        assertTrue(hasil.get(0).getNilaiProyeksi() > 1_000_000,
                "Deposito harus tetap tumbuh positif walau pasar krisis");
        assertTrue(hasil.get(1).getNilaiProyeksi() < 1_000_000,
                "Saham harus mengalami penurunan nilai saat pasar krisis");
        assertEquals(hasil.get(1).getNilaiProyeksi(),
                p.getPortofolio().cariAset("S1").getNilaiSekarang(),
                0.01,
                "Flag terapkan=true harus memperbarui nilaiSekarang pada portofolio");
    }

    private static void test11ProfilRisikoDanRekomendasi() throws Exception {
        PenasihatInvestasi penasihat = new PenasihatInvestasi();
        assertTrue(penasihat.evaluasiProfilRisiko(1, 1, 1) == ProfilRisiko.KONSERVATIF,
                "Skor rendah harus menghasilkan KONSERVATIF");
        assertTrue(penasihat.evaluasiProfilRisiko(2, 2, 2) == ProfilRisiko.MODERAT,
                "Skor sedang harus menghasilkan MODERAT");
        assertTrue(penasihat.evaluasiProfilRisiko(3, 3, 3) == ProfilRisiko.AGRESIF,
                "Skor tinggi harus menghasilkan AGRESIF");

        Pengguna p = DataStorage.buatDataContohDefault();
        assertTrue(p.getDompet().getTotalPengeluaranKonsumsi() < p.getDompet().getTotalPengeluaran(),
                "Pengeluaran konsumsi riil harus dipisahkan dari mutasi tabungan/investasi");
        List<String> rek = penasihat.buatRekomendasi(p);
        assertTrue(rek.size() >= 3, "Penasihat harus menghasilkan minimal 3 poin rekomendasi");
    }

    private static void test12SimpanMuatData() throws Exception {
        Path tempDat = Files.createTempFile("finsim_test_", ".dat");
        DataStorage storage = new DataStorage(tempDat.toString());
        try {
            Pengguna asli = DataStorage.buatDataContohDefault();
            storage.simpanPengguna(asli);
            Pengguna dimuat = storage.muatPengguna();

            assertTrue(dimuat != null, "Data hasil muat tidak boleh null");
            assertEquals(asli.getTotalKekayaanBersih(), dimuat.getTotalKekayaanBersih(), 0.01,
                    "Total kekayaan bersih setelah load harus sama persis");
            assertEquals(asli.getPortofolio().getDaftarAset().size(),
                    dimuat.getPortofolio().getDaftarAset().size(),
                    0.01,
                    "Jumlah aset portofolio harus terjaga setelah deserialisasi");
        } finally {
            Files.deleteIfExists(tempDat);
            Files.deleteIfExists(storage.getCsvSummaryPath());
        }
    }
}
