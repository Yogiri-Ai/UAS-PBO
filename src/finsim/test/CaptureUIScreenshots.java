package finsim.test;

import finsim.model.Pengguna;
import finsim.storage.DataStorage;
import finsim.ui.FinSimFrame;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Utility untuk merender tangkapan layar seluruh tab aplikasi Swing FinSim ke file PNG.
 */
public class CaptureUIScreenshots {

    public static void main(String[] args) throws Exception {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        String outDirPath = (args.length > 0) ? args[0] : "diagrams";
        Path outDir = Path.of(outDirPath);
        Files.createDirectories(outDir);

        Path tempDat = Files.createTempFile("finsim_ui_", ".dat");
        DataStorage storage = new DataStorage(tempDat.toString());
        Pengguna pengguna = DataStorage.buatDataContohDefault();

        final FinSimFrame[] holder = new FinSimFrame[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                FinSimFrame frame = new FinSimFrame(pengguna, storage);
                frame.setSize(1220, 780);
                frame.setLocation(-2000, -2000);
                frame.setVisible(true);
                frame.validate();
                holder[0] = frame;
            });

            String[] filenames = {
                    "ui_01_dashboard.png",
                    "ui_02_transaksi.png",
                    "ui_03_tabungan.png",
                    "ui_04_portofolio.png",
                    "ui_05_simulator.png"
            };

            FinSimFrame frame = holder[0];
            JTabbedPane tabs = frame.getTabbedPane();

            for (int i = 0; i < filenames.length; i++) {
                final int idx = i;
                SwingUtilities.invokeAndWait(() -> {
                    tabs.setSelectedIndex(idx);
                    if (idx == 4) {
                        frame.prosesSimulasi();
                    }
                    frame.validate();
                    frame.repaint();
                });
                Thread.sleep(250);

                SwingUtilities.invokeAndWait(() -> {
                    try {
                        BufferedImage img = new BufferedImage(
                                frame.getContentPane().getWidth(),
                                frame.getContentPane().getHeight(),
                                BufferedImage.TYPE_INT_RGB);
                        Graphics2D g2 = img.createGraphics();
                        frame.getContentPane().printAll(g2);
                        g2.dispose();
                        File outFile = outDir.resolve(filenames[idx]).toFile();
                        ImageIO.write(img, "png", outFile);
                        System.out.println("Captured: " + outFile.getAbsolutePath());
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                });
            }
        } finally {
            if (holder[0] != null) {
                SwingUtilities.invokeAndWait(() -> holder[0].dispose());
            }
            Files.deleteIfExists(tempDat);
            Files.deleteIfExists(storage.getCsvSummaryPath());
        }
    }
}
