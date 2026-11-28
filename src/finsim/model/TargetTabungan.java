package finsim.model;

import finsim.exception.NominalTidakValidException;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Target tabungan pribadi dengan pemantauan progres pencapaian.
 */
public class TargetTabungan implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String idTarget;
    private String namaTarget;
    private double targetNominal;
    private double danaTerkumpul;
    private LocalDate tenggatWaktu;

    public TargetTabungan(
            String idTarget,
            String namaTarget,
            double targetNominal,
            LocalDate tenggatWaktu) throws NominalTidakValidException {
        if (namaTarget == null || namaTarget.isBlank()) {
            throw new NominalTidakValidException("Nama target tabungan tidak boleh kosong.");
        }
        if (targetNominal <= 0 || Double.isNaN(targetNominal)) {
            throw new NominalTidakValidException("Target nominal tabungan harus lebih besar dari 0.");
        }
        this.idTarget = (idTarget == null || idTarget.isBlank())
                ? "TG-" + System.nanoTime()
                : idTarget;
        this.namaTarget = namaTarget.trim();
        this.targetNominal = targetNominal;
        this.danaTerkumpul = 0.0;
        this.tenggatWaktu = (tenggatWaktu != null) ? tenggatWaktu : LocalDate.now().plusMonths(6);
    }

    public void tambahDana(double jumlah) throws NominalTidakValidException {
        if (jumlah <= 0 || Double.isNaN(jumlah)) {
            throw new NominalTidakValidException("Nominal alokasi tabungan harus lebih besar dari 0.");
        }
        this.danaTerkumpul += jumlah;
    }

    public double getPersentaseTercapai() {
        return Math.min(100.0, (danaTerkumpul / targetNominal) * 100.0);
    }

    public boolean isTercapai() {
        return danaTerkumpul >= targetNominal;
    }

    public String getStatusLabel() {
        return isTercapai() ? "TERCAPAI" : "BERJALAN";
    }

    public String getIdTarget() {
        return idTarget;
    }

    public String getNamaTarget() {
        return namaTarget;
    }

    public void setNamaTarget(String namaTarget) {
        if (namaTarget != null && !namaTarget.isBlank()) {
            this.namaTarget = namaTarget.trim();
        }
    }

    public double getTargetNominal() {
        return targetNominal;
    }

    public double getDanaTerkumpul() {
        return danaTerkumpul;
    }

    public LocalDate getTenggatWaktu() {
        return tenggatWaktu;
    }

    @Override
    public String toString() {
        return namaTarget + " (" + String.format("%.1f%%", getPersentaseTercapai()) + ")";
    }
}
