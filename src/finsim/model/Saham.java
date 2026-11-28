package finsim.model;

import finsim.exception.NominalTidakValidException;
import java.time.LocalDate;

/**
 * Aset investasi berisiko tinggi dengan fluktuasi nilai mengikuti beta pasar dan dividen.
 */
public class Saham extends AsetInvestasi {

    private static final long serialVersionUID = 1L;

    private final String kodeTicker;
    private final double koefisienBeta;
    private final double dividenYieldTahunan;

    public Saham(
            String idAset,
            String namaAset,
            double modalAwal,
            LocalDate tanggalBeli,
            String kodeTicker,
            double koefisienBeta) throws NominalTidakValidException {
        super(idAset, namaAset, modalAwal, tanggalBeli);
        if (koefisienBeta <= 0 || koefisienBeta > 3.0) {
            throw new NominalTidakValidException("Koefisien beta saham harus antara 0.1 hingga 3.0.");
        }
        this.kodeTicker = (kodeTicker == null || kodeTicker.isBlank())
                ? "IDX"
                : kodeTicker.trim().toUpperCase();
        this.koefisienBeta = koefisienBeta;
        this.dividenYieldTahunan = 0.025; // Rata-rata dividen 2.5%/tahun
    }

    @Override
    public String getJenisAset() {
        return "Saham";
    }

    @Override
    public String getTingkatRisiko() {
        return "Tinggi";
    }

    @Override
    public String getParameterRingkas() {
        return String.format("Ticker %s | Beta %.2f", kodeTicker, koefisienBeta);
    }

    @Override
    protected double hitungRasioReturn(double perubahanPasarDesimal, int jumlahBulan) {
        double dampakPasar = koefisienBeta * perubahanPasarDesimal;
        double dividen = dividenYieldTahunan * (jumlahBulan / 12.0);
        return dampakPasar + dividen;
    }

    public String getKodeTicker() {
        return kodeTicker;
    }

    public double getKoefisienBeta() {
        return koefisienBeta;
    }

    public double getDividenYieldTahunan() {
        return dividenYieldTahunan;
    }
}
