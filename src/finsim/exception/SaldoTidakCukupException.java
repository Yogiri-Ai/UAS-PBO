package finsim.exception;

/**
 * Dilempar ketika saldo utama tidak mencukupi untuk pengeluaran, tabungan, atau pembelian aset.
 */
public class SaldoTidakCukupException extends KeuanganException {

    private final double saldoTersedia;
    private final double nominalDiminta;

    public SaldoTidakCukupException(double saldoTersedia, double nominalDiminta) {
        super(String.format(
                "Saldo tidak mencukupi! Saldo tersedia: Rp %,.0f, dibutuhkan: Rp %,.0f.",
                saldoTersedia, nominalDiminta));
        this.saldoTersedia = saldoTersedia;
        this.nominalDiminta = nominalDiminta;
    }

    public double getSaldoTersedia() {
        return saldoTersedia;
    }

    public double getNominalDiminta() {
        return nominalDiminta;
    }
}
