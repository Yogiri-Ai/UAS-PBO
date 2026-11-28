package finsim.model;

/**
 * Skenario kondisi pasar untuk simulasi perubahan nilai aset investasi.
 */
public enum SkenarioPasar {
    OPTIMIS("Optimis / Bullish (+18% / tahun)", 0.18),
    MODERAT_NAIK("Moderat Naik (+8% / tahun)", 0.08),
    STABIL("Stabil / Datar (+3% / tahun)", 0.03),
    KOREKSI("Koreksi Pasar (-12% / tahun)", -0.12),
    KRISIS("Krisis / Bearish (-28% / tahun)", -0.28);

    private final String label;
    private final double persentaseTahunan;

    SkenarioPasar(String label, double persentaseTahunan) {
        this.label = label;
        this.persentaseTahunan = persentaseTahunan;
    }

    public String getLabel() {
        return label;
    }

    public double getPersentaseTahunan() {
        return persentaseTahunan;
    }

    @Override
    public String toString() {
        return label;
    }
}
