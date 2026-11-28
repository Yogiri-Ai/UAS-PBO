package finsim.model;

import finsim.exception.NominalTidakValidException;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Kelas abstrak dasar seluruh instrumen investasi yang mendukung simulasi polimorfik.
 */
public abstract class AsetInvestasi implements Simulatable, Serializable {

    private static final long serialVersionUID = 1L;

    protected String idAset;
    protected String namaAset;
    protected double modalAwal;
    protected double nilaiSekarang;
    protected LocalDate tanggalBeli;

    protected AsetInvestasi(String idAset, String namaAset, double modalAwal, LocalDate tanggalBeli)
            throws NominalTidakValidException {
        if (namaAset == null || namaAset.isBlank()) {
            throw new NominalTidakValidException("Nama aset investasi tidak boleh kosong.");
        }
        if (modalAwal <= 0 || Double.isNaN(modalAwal) || Double.isInfinite(modalAwal)) {
            throw new NominalTidakValidException("Modal awal investasi harus lebih besar dari 0.");
        }
        this.idAset = (idAset == null || idAset.isBlank())
                ? "AS-" + System.nanoTime()
                : idAset;
        this.namaAset = namaAset.trim();
        this.modalAwal = modalAwal;
        this.nilaiSekarang = modalAwal;
        this.tanggalBeli = (tanggalBeli != null) ? tanggalBeli : LocalDate.now();
    }

    public abstract String getJenisAset();

    public abstract String getTingkatRisiko();

    public abstract String getParameterRingkas();

    /**
     * Menghitung laju return periode simulasi sesuai karakter risiko masing-masing aset.
     */
    protected abstract double hitungRasioReturn(double perubahanPasarDesimal, int jumlahBulan);

    protected void validasiBulanSimulasi(int jumlahBulan) throws NominalTidakValidException {
        if (jumlahBulan <= 0 || jumlahBulan > 240) {
            throw new NominalTidakValidException("Durasi simulasi harus antara 1 hingga 240 bulan.");
        }
    }

    @Override
    public HasilProyeksiAset simulasiPerubahanNilai(SkenarioPasar skenario, int jumlahBulan)
            throws NominalTidakValidException {
        validasiBulanSimulasi(jumlahBulan);
        double perubahanPasarPeriode = skenario.getPersentaseTahunan() * (jumlahBulan / 12.0);
        return buatHasilProyeksi(perubahanPasarPeriode, jumlahBulan);
    }

    @Override
    public HasilProyeksiAset simulasiCustom(double persentasePasarPersen, int jumlahBulan)
            throws NominalTidakValidException {
        validasiBulanSimulasi(jumlahBulan);
        if (Double.isNaN(persentasePasarPersen) || persentasePasarPersen < -99.0 || persentasePasarPersen > 500.0) {
            throw new NominalTidakValidException("Persentase skenario custom harus antara -99% sampai 500%.");
        }
        return buatHasilProyeksi(persentasePasarPersen / 100.0, jumlahBulan);
    }

    private HasilProyeksiAset buatHasilProyeksi(double perubahanPasarDesimal, int jumlahBulan) {
        double rasioReturn = hitungRasioReturn(perubahanPasarDesimal, jumlahBulan);
        double nilaiBaru = Math.max(0.0, nilaiSekarang * (1.0 + rasioReturn));
        return new HasilProyeksiAset(
                idAset,
                namaAset,
                getJenisAset(),
                getTingkatRisiko(),
                nilaiSekarang,
                nilaiBaru);
    }

    public void terapkanNilaiBaru(double nilaiBaru) throws NominalTidakValidException {
        if (nilaiBaru < 0 || Double.isNaN(nilaiBaru)) {
            throw new NominalTidakValidException("Nilai aset baru tidak boleh negatif.");
        }
        this.nilaiSekarang = nilaiBaru;
    }

    public double getKeuntunganRugi() {
        return nilaiSekarang - modalAwal;
    }

    public double getPersentaseReturn() {
        return (modalAwal > 0) ? (getKeuntunganRugi() / modalAwal) * 100.0 : 0.0;
    }

    public String getIdAset() {
        return idAset;
    }

    public String getNamaAset() {
        return namaAset;
    }

    public double getModalAwal() {
        return modalAwal;
    }

    public double getNilaiSekarang() {
        return nilaiSekarang;
    }

    public LocalDate getTanggalBeli() {
        return tanggalBeli;
    }
}
