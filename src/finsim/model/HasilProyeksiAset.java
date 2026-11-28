package finsim.model;

/**
 * Objek hasil proyeksi simulasi perubahan nilai untuk satu aset investasi.
 */
public class HasilProyeksiAset {

    private final String idAset;
    private final String namaAset;
    private final String jenisAset;
    private final String tingkatRisiko;
    private final double nilaiSebelum;
    private final double nilaiProyeksi;
    private final double selisihNominal;
    private final double persentasePerubahan;

    public HasilProyeksiAset(
            String idAset,
            String namaAset,
            String jenisAset,
            String tingkatRisiko,
            double nilaiSebelum,
            double nilaiProyeksi) {
        this.idAset = idAset;
        this.namaAset = namaAset;
        this.jenisAset = jenisAset;
        this.tingkatRisiko = tingkatRisiko;
        this.nilaiSebelum = nilaiSebelum;
        this.nilaiProyeksi = nilaiProyeksi;
        this.selisihNominal = nilaiProyeksi - nilaiSebelum;
        this.persentasePerubahan = (nilaiSebelum > 0)
                ? (this.selisihNominal / nilaiSebelum) * 100.0
                : 0.0;
    }

    public String getIdAset() {
        return idAset;
    }

    public String getNamaAset() {
        return namaAset;
    }

    public String getJenisAset() {
        return jenisAset;
    }

    public String getTingkatRisiko() {
        return tingkatRisiko;
    }

    public double getNilaiSebelum() {
        return nilaiSebelum;
    }

    public double getNilaiProyeksi() {
        return nilaiProyeksi;
    }

    public double getSelisihNominal() {
        return selisihNominal;
    }

    public double getPersentasePerubahan() {
        return persentasePerubahan;
    }
}
