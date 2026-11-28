package finsim.service;

import finsim.exception.NominalTidakValidException;
import finsim.model.AsetInvestasi;
import finsim.model.HasilProyeksiAset;
import finsim.model.PortofolioInvestasi;
import finsim.model.SkenarioPasar;
import java.util.ArrayList;
import java.util.List;

/**
 * Layanan untuk menjalankan simulasi perubahan nilai portofolio secara polimorfik.
 */
public class SimulatorInvestasi {

    public List<HasilProyeksiAset> jalankanSimulasi(
            PortofolioInvestasi portofolio,
            SkenarioPasar skenario,
            int jumlahBulan,
            boolean terapkanKePortofolio) throws NominalTidakValidException {
        return jalankanInternal(portofolio, skenario, null, jumlahBulan, terapkanKePortofolio);
    }

    public List<HasilProyeksiAset> jalankanSimulasiCustom(
            PortofolioInvestasi portofolio,
            double persentasePasarPersen,
            int jumlahBulan,
            boolean terapkanKePortofolio) throws NominalTidakValidException {
        return jalankanInternal(portofolio, null, persentasePasarPersen, jumlahBulan, terapkanKePortofolio);
    }

    private List<HasilProyeksiAset> jalankanInternal(
            PortofolioInvestasi portofolio,
            SkenarioPasar skenario,
            Double customPersen,
            int jumlahBulan,
            boolean terapkanKePortofolio) throws NominalTidakValidException {
        if (portofolio == null) {
            throw new NominalTidakValidException("Portofolio investasi tidak boleh null.");
        }
        List<HasilProyeksiAset> hasilList = new ArrayList<>();
        for (AsetInvestasi aset : portofolio.getDaftarAset()) {
            HasilProyeksiAset hasil = (skenario != null)
                    ? aset.simulasiPerubahanNilai(skenario, jumlahBulan)
                    : aset.simulasiCustom(customPersen, jumlahBulan);
            hasilList.add(hasil);
            if (terapkanKePortofolio) {
                aset.terapkanNilaiBaru(hasil.getNilaiProyeksi());
            }
        }
        return hasilList;
    }
}
