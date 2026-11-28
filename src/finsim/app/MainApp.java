package finsim.app;

import finsim.model.Pengguna;
import finsim.storage.DataStorage;
import finsim.ui.FinSimFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk utama aplikasi desktop FinSim (Tema D16).
 */
public class MainApp {

    public static final String DEFAULT_DATA_PATH = "data/finsim_data.dat";

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Gunakan LookAndFeel bawaan jika system L&F tidak tersedia
        }

        SwingUtilities.invokeLater(() -> {
            try {
                DataStorage storage = new DataStorage(DEFAULT_DATA_PATH);
                Pengguna pengguna = storage.muatPengguna();
                if (pengguna == null) {
                    pengguna = DataStorage.buatDataContohDefault();
                    storage.simpanPengguna(pengguna);
                }
                FinSimFrame frame = new FinSimFrame(pengguna, storage);
                frame.setVisible(true);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
}
