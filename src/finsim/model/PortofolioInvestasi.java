package finsim.model;

import finsim.exception.AsetTidakDitemukanException;
import finsim.exception.NominalTidakValidException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mengelola kumpulan aset investasi pengguna beserta perhitungan nilai dan komposisi.
 */
public class PortofolioInvestasi implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<AsetInvestasi> daftarAset;

    public PortofolioInvestasi() {
        this.daftarAset = new ArrayList<>();
    }

    public void tambahAset(AsetInvestasi aset) throws NominalTidakValidException {
        if (aset == null) {
            throw new NominalTidakValidException("Aset investasi tidak boleh null.");
        }
        daftarAset.add(aset);
    }

    public AsetInvestasi cariAset(String idAset) throws AsetTidakDitemukanException {
        for (AsetInvestasi aset : daftarAset) {
            if (aset.getIdAset().equals(idAset)) {
                return aset;
            }
        }
        throw new AsetTidakDitemukanException(idAset);
    }

    public double cairkanAset(String idAset) throws AsetTidakDitemukanException {
        AsetInvestasi aset = cariAset(idAset);
        daftarAset.remove(aset);
        return aset.getNilaiSekarang();
    }

    public List<AsetInvestasi> getDaftarAset() {
        return Collections.unmodifiableList(daftarAset);
    }

    public double getTotalModal() {
        double total = 0;
        for (AsetInvestasi aset : daftarAset) {
            total += aset.getModalAwal();
        }
        return total;
    }

    public double getTotalNilaiSekarang() {
        double total = 0;
        for (AsetInvestasi aset : daftarAset) {
            total += aset.getNilaiSekarang();
        }
        return total;
    }

    public double getTotalProfitLoss() {
        return getTotalNilaiSekarang() - getTotalModal();
    }

    public Map<String, Double> getKomposisiPerJenis() {
        Map<String, Double> komposisi = new LinkedHashMap<>();
        komposisi.put("Deposito", 0.0);
        komposisi.put("Reksa Dana", 0.0);
        komposisi.put("Saham", 0.0);
        for (AsetInvestasi aset : daftarAset) {
            komposisi.merge(aset.getJenisAset(), aset.getNilaiSekarang(), Double::sum);
        }
        return komposisi;
    }
}
