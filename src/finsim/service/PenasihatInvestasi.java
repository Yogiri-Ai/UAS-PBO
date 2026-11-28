package finsim.service;

import finsim.model.DompetKeuangan;
import finsim.model.Pengguna;
import finsim.model.PortofolioInvestasi;
import finsim.model.ProfilRisiko;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Mesin pengambil keputusan untuk menentukan profil risiko dan menghasilkan rekomendasi keuangan.
 */
public class PenasihatInvestasi {

    /**
     * Menghitung profil risiko dari 3 jawaban kuesioner (skor masing-masing 1..3).
     */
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

    /**
     * Menghasilkan rekomendasi keuangan & penyeimbangan portofolio berdasarkan kondisi pengguna.
     */
    public List<String> buatRekomendasi(Pengguna pengguna) {
        List<String> rekomendasi = new ArrayList<>();
        DompetKeuangan dompet = pengguna.getDompet();
        PortofolioInvestasi portofolio = pengguna.getPortofolio();
        ProfilRisiko profil = pengguna.getProfilRisiko();

        // 1. Evaluasi Rasio Arus Kas
        double pemasukan = dompet.getTotalPemasukan();
        double pengeluaran = dompet.getTotalPengeluaran();
        if (pemasukan > 0) {
            double rasioPengeluaran = (pengeluaran / pemasukan) * 100.0;
            if (rasioPengeluaran > 80.0) {
                rekomendasi.add(String.format(
                        "[PERINGATAN ARUS KAS] Pengeluaran tercatat mencapai %.1f%% dari pemasukan. "
                        + "Prioritaskan pengurangan pos sekunder sebelum menambah investasi berisiko.",
                        rasioPengeluaran));
            } else {
                rekomendasi.add(String.format(
                        "[ARUS KAS SEHAT] Rasio pengeluaran terhadap pemasukan sebesar %.1f%%. "
                        + "Anda memiliki ruang likuiditas yang baik untuk tabungan dan investasi.",
                        rasioPengeluaran));
            }
        }

        // 2. Evaluasi Dana Darurat & Tabungan
        double danaLikuid = dompet.getSaldoUtama() + dompet.getTotalTabungan();
        double targetDanaDarurat = pengguna.getPenghasilanBulanan() * 3.0;
        if (targetDanaDarurat > 0 && danaLikuid < targetDanaDarurat) {
            rekomendasi.add(String.format(
                    "[DANA DARURAT] Total dana likuid (Rp %,.0f) masih di bawah 3x penghasilan bulanan (Rp %,.0f). "
                    + "Sisihkan minimal 15-20%% pemasukan ke Target Tabungan.",
                    danaLikuid, targetDanaDarurat));
        } else if (targetDanaDarurat > 0) {
            rekomendasi.add(String.format(
                    "[DANA DARURAT AMAN] Dana likuid (Rp %,.0f) telah memenuhi standar minimal 3x penghasilan.",
                    danaLikuid));
        }

        // 3. Evaluasi Alokasi Portofolio vs Target Profil Risiko
        rekomendasi.add(String.format(
                "[TARGET PROFIL %s] Alokasi ideal: Deposito %.0f%% | Reksa Dana %.0f%% | Saham %.0f%%.",
                profil.name(),
                profil.getPorsiDeposito() * 100,
                profil.getPorsiReksaDana() * 100,
                profil.getPorsiSaham() * 100));

        double totalInv = portofolio.getTotalNilaiSekarang();
        if (totalInv <= 0) {
            rekomendasi.add("[MULAI INVESTASI] Portofolio investasi masih kosong. Mulailah bertahap sesuai target profil risiko di atas.");
            return rekomendasi;
        }

        Map<String, Double> komposisi = portofolio.getKomposisiPerJenis();
        evaluasiSelisihPorsi(rekomendasi, "Deposito", komposisi.getOrDefault("Deposito", 0.0) / totalInv, profil.getPorsiDeposito());
        evaluasiSelisihPorsi(rekomendasi, "Reksa Dana", komposisi.getOrDefault("Reksa Dana", 0.0) / totalInv, profil.getPorsiReksaDana());
        evaluasiSelisihPorsi(rekomendasi, "Saham", komposisi.getOrDefault("Saham", 0.0) / totalInv, profil.getPorsiSaham());

        return rekomendasi;
    }

    private void evaluasiSelisihPorsi(
            List<String> rekomendasi,
            String namaInstrumen,
            double porsiAktual,
            double porsiTarget) {
        double selisihPersen = (porsiAktual - porsiTarget) * 100.0;
        if (selisihPersen > 12.0) {
            rekomendasi.add(String.format(
                    "[REBALANCING] Porsi %s saat ini %.1f%% (kelebihan +%.1f%% dari target %.0f%%). Pertimbangkan diversifikasi.",
                    namaInstrumen, porsiAktual * 100, selisihPersen, porsiTarget * 100));
        } else if (selisihPersen < -12.0) {
            rekomendasi.add(String.format(
                    "[PELUANG TAMBAH] Porsi %s baru %.1f%% (kurang %.1f%% dari target %.0f%%). Disarankan menambah alokasi.",
                    namaInstrumen, porsiAktual * 100, -selisihPersen, porsiTarget * 100));
        }
    }
}
