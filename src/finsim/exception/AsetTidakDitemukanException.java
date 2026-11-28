package finsim.exception;

/**
 * Dilempar ketika aset investasi atau target tabungan tidak ditemukan pada koleksi.
 */
public class AsetTidakDitemukanException extends KeuanganException {

    public AsetTidakDitemukanException(String idObjek) {
        super("Data dengan ID '" + idObjek + "' tidak ditemukan.");
    }
}
