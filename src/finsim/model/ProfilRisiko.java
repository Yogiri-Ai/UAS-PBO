package finsim.model;

/**
 * Enum profil risiko investor beserta rekomendasi proporsi portofolio ideal.
 */
public enum ProfilRisiko {
    KONSERVATIF(
            "Konservatif (Utamakan Keamanan Modal)",
            0.60, 0.30, 0.10),
    MODERAT(
            "Moderat (Seimbang antara Aman & Bertumbuh)",
            0.30, 0.45, 0.25),
    AGRESIF(
            "Agresif (Kejar Pertumbuhan Maksimal)",
            0.10, 0.30, 0.60);

    private final String deskripsi;
    private final double porsiDeposito;
    private final double porsiReksaDana;
    private final double porsiSaham;

    ProfilRisiko(String deskripsi, double porsiDeposito, double porsiReksaDana, double porsiSaham) {
        this.deskripsi = deskripsi;
        this.porsiDeposito = porsiDeposito;
        this.porsiReksaDana = porsiReksaDana;
        this.porsiSaham = porsiSaham;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public double getPorsiDeposito() {
        return porsiDeposito;
    }

    public double getPorsiReksaDana() {
        return porsiReksaDana;
    }

    public double getPorsiSaham() {
        return porsiSaham;
    }

    @Override
    public String toString() {
        return name() + " - " + deskripsi;
    }
}
