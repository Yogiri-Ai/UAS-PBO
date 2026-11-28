package finsim.exception;

/**
 * Dilempar ketika nominal uang, durasi, atau angka input tidak valid (<= 0 atau NaN).
 */
public class NominalTidakValidException extends KeuanganException {

    public NominalTidakValidException(String message) {
        super(message);
    }
}
