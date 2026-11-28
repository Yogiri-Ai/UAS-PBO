package finsim.service;

import finsim.model.DompetKeuangan;
import finsim.model.Pengguna;
import finsim.model.PortofolioInvestasi;
import finsim.model.ProfilRisiko;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Mengevaluasi profil risiko investor dan menyusun saran alokasi keuangan pribadi.
 */
public class PenasihatInvestasi {

    /**
     * Item rekomendasi terstruktur untuk ditampilkan pada kartu analisis di UI.
     */
    public static class RekomendasiItem {
        public enum Level { SEHAT, INFO, PERHATIAN, PERINGATAN }

        private final Level level;
        private final String judul;
        private final String isi;

        public RekomendasiItem(Level level, String judul, String isi) {
            this.level = level;
            this.judul = judul;
            this.isi = isi;
        }

        public Level getLevel() {
            return level;
        }

        public String getJudul() {
            return judul;
        }

        public String getIsi() {
            return isi;
        }
    }

    public ProfilRisiko evaluasiProfilRisiko(int skorHorison, int skorToleransi, int skorTujuan) {
        int totalSkor = clampSkor(skorHorison) + clampSkor(skorToleransi) + clampSkor(skorTujuan);
        if (totalSkor <= 4) {
            return ProfilRisiko.KONSERVATIF;
        } else if (totalSkor <= 7) {
            return ProfilRisiko.MODERAT;
        } else {
            return ProfilRisiko.AGRESIF;
        }
    }

    private int clampSkor(int skor) {
        return Math.max(1, Math.min(3, skor));
    }

    public List<RekomendasiItem> buatRekomendasiDetail(Pengguna pengguna) {
        List<RekomendasiItem> items = new ArrayList<>();
        DompetKeuangan dompet = pengguna.getDompet();
        PortofolioInvestasi portofolio = pengguna.getPortofolio();
        ProfilRisiko profil = pengguna.getProfilRisiko();

        // 1. Evaluasi rasio pengeluaran konsumsi terhadap pemasukan
        double pemasukan = dompet.getTotalPemasukan();
        double konsumsi = dompet.getTotalPengeluaranKonsumsi();
        if (pemasukan > 0) {
            double rasioKonsumsi = (konsumsi / pemasukan) * 100.0;
            if (rasioKonsumsi > 75.0) {
                items.add(new RekomendasiItem(
                        RekomendasiItem.Level.PERINGATAN,
                        "Rasio Konsumsi Tinggi",
                        String.format(
                                "Pengeluaran konsumsi mencapai %.1f%% dari pemasukan. Kurangi belanja sekunder agar ruang menabung tetap terjaga.",
                                rasioKonsumsi)));
            } else if (rasioKonsumsi > 50.0) {
                items.add(new RekomendasiItem(
                        RekomendasiItem.Level.PERHATIAN,
                        "Arus Kas Cukup Terkendali",
                        String.format(
                                "Pengeluaran konsumsi berada di %.1f%% dari pemasukan. Usahakan tetap di bawah 50%% agar dana investasi tumbuh lebih cepat.",
                                rasioKonsumsi)));
            } else {
                items.add(new RekomendasiItem(
                        RekomendasiItem.Level.SEHAT,
                        "Arus Kas Sehat",
                        String.format(
                                "Pengeluaran konsumsi hanya %.1f%% dari pemasukan (Rp %,.0f). Sisa dana likuid ideal untuk tabungan dan investasi.",
                                rasioKonsumsi, konsumsi)));
            }
        }

        // 2. Evaluasi kecukupan dana darurat (minimal 3x penghasilan bulanan)
        double danaLikuid = dompet.getSaldoUtama() + dompet.getTotalTabungan();
        double targetDarurat = pengguna.getPenghasilanBulanan() * 3.0;
        if (targetDarurat > 0 && danaLikuid < targetDarurat) {
            items.add(new RekomendasiItem(
                    RekomendasiItem.Level.PERHATIAN,
                    "Bangun Dana Darurat",
                    String.format(
                            "Dana likuid saat ini Rp %,.0f (target ideal minimal 3x penghasilan: Rp %,.0f). Sisihkan rutin ke Target Tabungan.",
                            danaLikuid, targetDarurat)));
        } else if (targetDarurat > 0) {
            items.add(new RekomendasiItem(
                    RekomendasiItem.Level.SEHAT,
                    "Dana Darurat Terpenuhi",
                    String.format(
                            "Total dana likuid Rp %,.0f sudah melampaui batas aman 3x penghasilan bulanan.",
                            danaLikuid)));
        }

        // 3. Target alokasi portofolio berdasarkan profil risiko
        items.add(new RekomendasiItem(
                RekomendasiItem.Level.INFO,
                "Acuan Profil " + profil.name(),
                String.format(
                        "Proporsi ideal portofolio: Deposito %.0f%%, Reksa Dana %.0f%%, dan Saham %.0f%%.",
                        profil.getPorsiDeposito() * 100,
                        profil.getPorsiReksaDana() * 100,
                        profil.getPorsiSaham() * 100)));

        // 4. Evaluasi keseimbangan portofolio saat ini
        double totalInv = portofolio.getTotalNilaiSekarang();
        if (totalInv <= 0) {
            items.add(new RekomendasiItem(
                    RekomendasiItem.Level.INFO,
                    "Mulai Bangun Portofolio",
                    "Belum ada aset investasi tercatat. Mulailah bertahap sesuai acuan profil risiko Anda."));
            return items;
        }

        Map<String, Double> komposisi = portofolio.getKomposisiPerJenis();
        cekSelisih(items, "Deposito", komposisi.getOrDefault("Deposito", 0.0) / totalInv, profil.getPorsiDeposito());
        cekSelisih(items, "Reksa Dana", komposisi.getOrDefault("Reksa Dana", 0.0) / totalInv, profil.getPorsiReksaDana());
        cekSelisih(items, "Saham", komposisi.getOrDefault("Saham", 0.0) / totalInv, profil.getPorsiSaham());

        return items;
    }

    public List<String> buatRekomendasi(Pengguna pengguna) {
        List<String> hasil = new ArrayList<>();
        for (RekomendasiItem item : buatRekomendasiDetail(pengguna)) {
            hasil.add("[" + item.getJudul() + "] " + item.getIsi());
        }
        return hasil;
    }

    private void cekSelisih(
            List<RekomendasiItem> items,
            String namaInstrumen,
            double porsiAktual,
            double porsiTarget) {
        double selisihPersen = (porsiAktual - porsiTarget) * 100.0;
        if (selisihPersen > 10.0) {
            items.add(new RekomendasiItem(
                    RekomendasiItem.Level.PERHATIAN,
                    "Porsi " + namaInstrumen + " Berlebih",
                    String.format(
                            "Bobot %s saat ini %.1f%% (+%.1f%% di atas target %.0f%%). Pertimbangkan diversifikasi ke instrumen lain.",
                            namaInstrumen, porsiAktual * 100, selisihPersen, porsiTarget * 100)));
        } else if (selisihPersen < -10.0) {
            items.add(new RekomendasiItem(
                    RekomendasiItem.Level.INFO,
                    "Peluang Tambah " + namaInstrumen,
                    String.format(
                            "Bobot %s baru %.1f%% (kurang %.1f%% dari target %.0f%%). Dapat ditambah saat ada dana dingin.",
                            namaInstrumen, porsiAktual * 100, -selisihPersen, porsiTarget * 100)));
        }
    }
}
