package finsim.model;

import finsim.exception.NominalTidakValidException;
import java.time.LocalDate;

/**
 * Aset investasi berisiko rendah dengan imbal hasil tetap dan tahan gejolak pasar.
 */
public class Deposito extends AsetInvestasi {

    private static final long serialVersionUID = 1L;

    private final double bungaTahunan;
    private final int tenorBulan;

    public Deposito(
            String idAset,
            String namaAset,
            double modalAwal,
            LocalDate tanggalBeli,
            double bungaTahunan,
            int tenorBulan) throws NominalTidakValidException {
        super(idAset, namaAset, modalAwal, tanggalBeli);
        if (bungaTahunan <= 0 || bungaTahunan > 0.50) {
            throw new NominalTidakValidException("Bunga tahunan deposito harus antara 0% - 50% (misal 0.055).");
        }
        if (tenorBulan <= 0) {
            throw new NominalTidakValidException("Tenor deposito harus lebih dari 0 bulan.");
        }
        this.bungaTahunan = bungaTahunan;
        this.tenorBulan = tenorBulan;
    }

    @Override
    public String getJenisAset() {
        return "Deposito";
    }

    @Override
    public String getTingkatRisiko() {
        return "Rendah";
    }

    @Override
    public String getParameterRingkas() {
        return String.format("Bunga %.2f%%/thn | Tenor %d bln", bungaTahunan * 100, tenorBulan);
    }

    @Override
    protected double hitungRasioReturn(double perubahanPasarDesimal, int jumlahBulan) {
        // Deposito memberikan bunga tetap pro-rata dan terlindungi dari penurunan pasar.
        return bungaTahunan * (jumlahBulan / 12.0);
    }

    public double getBungaTahunan() {
        return bungaTahunan;
    }

    public int getTenorBulan() {
        return tenorBulan;
    }
}
