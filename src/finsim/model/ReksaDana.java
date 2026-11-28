package finsim.model;

import finsim.exception.NominalTidakValidException;
import java.time.LocalDate;

/**
 * Aset investasi berisiko menengah yang memadukan return dasar dengan sensitivitas pasar moderat.
 */
public class ReksaDana extends AsetInvestasi {

    private static final long serialVersionUID = 1L;

    private final String jenisReksaDana;
    private final double returnDasarTahunan;
    private final double expenseRatio;

    public ReksaDana(
            String idAset,
            String namaAset,
            double modalAwal,
            LocalDate tanggalBeli,
            String jenisReksaDana,
            double returnDasarTahunan) throws NominalTidakValidException {
        super(idAset, namaAset, modalAwal, tanggalBeli);
        this.jenisReksaDana = (jenisReksaDana == null || jenisReksaDana.isBlank())
                ? "Campuran"
                : jenisReksaDana.trim();
        this.returnDasarTahunan = returnDasarTahunan;
        this.expenseRatio = 0.01; // Biaya manajer investasi standar 1%/tahun
    }

    @Override
    public String getJenisAset() {
        return "Reksa Dana";
    }

    @Override
    public String getTingkatRisiko() {
        return "Menengah";
    }

    @Override
    public String getParameterRingkas() {
        return String.format("%s | Base Return %.1f%%/thn", jenisReksaDana, returnDasarTahunan * 100);
    }

    @Override
    protected double hitungRasioReturn(double perubahanPasarDesimal, int jumlahBulan) {
        double faktorTahun = jumlahBulan / 12.0;
        double sensitivitasPasar = 0.45 * perubahanPasarDesimal;
        double returnBersih = (returnDasarTahunan - expenseRatio) * faktorTahun;
        return sensitivitasPasar + returnBersih;
    }

    public String getJenisReksaDana() {
        return jenisReksaDana;
    }

    public double getReturnDasarTahunan() {
        return returnDasarTahunan;
    }

    public double getExpenseRatio() {
        return expenseRatio;
    }
}
