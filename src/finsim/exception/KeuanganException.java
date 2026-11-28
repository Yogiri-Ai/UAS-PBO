package finsim.exception;

/**
 * Base exception untuk seluruh kesalahan domain keuangan pada aplikasi FinSim.
 */
public class KeuanganException extends Exception {

    public KeuanganException(String message) {
        super(message);
    }

    public KeuanganException(String message, Throwable cause) {
        super(message, cause);
    }
}
