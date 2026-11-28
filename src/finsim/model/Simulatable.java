package finsim.model;

import finsim.exception.NominalTidakValidException;

/**
 * Kontrak perilaku simulasi perubahan nilai untuk seluruh aset investasi.
 */
public interface Simulatable {

    HasilProyeksiAset simulasiPerubahanNilai(SkenarioPasar skenario, int jumlahBulan)
            throws NominalTidakValidException;

    HasilProyeksiAset simulasiCustom(double persentasePasarPersen, int jumlahBulan)
            throws NominalTidakValidException;
}
