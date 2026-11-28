package finsim.ui;

import finsim.exception.KeuanganException;
import finsim.exception.NominalTidakValidException;
import finsim.model.AsetInvestasi;
import finsim.model.Deposito;
import finsim.model.DompetKeuangan;
import finsim.model.HasilProyeksiAset;
import finsim.model.Pemasukan;
import finsim.model.Pengeluaran;
import finsim.model.Pengguna;
import finsim.model.PortofolioInvestasi;
import finsim.model.ProfilRisiko;
import finsim.model.ReksaDana;
import finsim.model.Saham;
import finsim.model.SkenarioPasar;
import finsim.model.TargetTabungan;
import finsim.model.Transaksi;
import finsim.service.PenasihatInvestasi;
import finsim.service.SimulatorInvestasi;
import finsim.storage.DataStorage;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Antarmuka utama aplikasi desktop FinSim (Tema D16 - Personal Finance & Investment Simulator).
 */
public class FinSimFrame extends JFrame {

    private static final Color BG_APP = new Color(241, 245, 249);
    private static final Color BG_HEADER = new Color(15, 23, 42);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SLATE = new Color(203, 213, 225);
    private static final Color PRIMARY_BLUE = new Color(37, 99, 235);
    private static final Color GREEN_OK = new Color(22, 163, 74);
    private static final Color RED_ALERT = new Color(220, 38, 38);
    private static final Color AMBER_WARN = new Color(217, 119, 6);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private static final NumberFormat RUPIAH_FMT =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private Pengguna pengguna;
    private final DataStorage storage;
    private final PenasihatInvestasi penasihat;
    private final SimulatorInvestasi simulator;

    private JTabbedPane tabbedPane;

    // Header & KPI
    private JLabel lblHeaderUser;
    private JLabel lblKpiSaldo;
    private JLabel lblKpiTabungan;
    private JLabel lblKpiInvestasi;
    private JLabel lblKpiNetWorth;

    // Tab 1: Dashboard
    private JTextArea txtRekomendasi;
    private GrafikKomposisiPanel grafikKomposisiPanel;
    private JTextField txtProfilNama;
    private JTextField txtProfilUsia;
    private JTextField txtProfilPenghasilan;

    // Tab 2: Transaksi
    private JComboBox<String> cmbJenisTx;
    private JComboBox<String> cmbKategoriTx;
    private JTextField txtDeskripsiTx;
    private JTextField txtNominalTx;
    private JTextField txtDetailTx;
    private JCheckBox chkKebutuhanPokok;
    private JComboBox<String> cmbFilterTx;
    private DefaultTableModel modelTabelTx;
    private JLabel lblRingkasanArusKas;

    // Tab 3: Tabungan
    private JTextField txtNamaTarget;
    private JTextField txtNominalTarget;
    private JTextField txtTenggatBulan;
    private JComboBox<TargetTabungan> cmbPilihTarget;
    private JTextField txtNominalAlokasi;
    private DefaultTableModel modelTabelTabungan;

    // Tab 4: Portofolio
    private JComboBox<String> cmbJenisAset;
    private JTextField txtNamaAset;
    private JTextField txtModalAset;
    private JPanel panelParamAset;
    private CardLayout cardParamAset;
    private JTextField txtDepoBunga;
    private JTextField txtDepoTenor;
    private JComboBox<String> cmbRdJenis;
    private JTextField txtRdReturn;
    private JTextField txtSahamTicker;
    private JTextField txtSahamBeta;
    private DefaultTableModel modelTabelAset;
    private JTable tabelAset;
    private JLabel lblRingkasanPortofolio;

    // Tab 5: Simulator & Profil Risiko
    private JComboBox<String> cmbQHorison;
    private JComboBox<String> cmbQToleransi;
    private JComboBox<String> cmbQTujuan;
    private JLabel lblProfilAktif;
    private JComboBox<String> cmbSkenarioSim;
    private JTextField txtCustomPersen;
    private JTextField txtDurasiSim;
    private JCheckBox chkTerapkanSim;
    private DefaultTableModel modelTabelSim;
    private JLabel lblRingkasanSim;
    private GrafikSimulasiPanel grafikSimulasiPanel;

    public FinSimFrame(Pengguna pengguna, DataStorage storage) {
        this.pengguna = pengguna;
        this.storage = storage;
        this.penasihat = new PenasihatInvestasi();
        this.simulator = new SimulatorInvestasi();

        setTitle("FinSim - Personal Finance and Investment Simulator (Tema D16)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 780);
        setMinimumSize(new Dimension(1060, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_APP);
        setLayout(new BorderLayout(0, 10));

        add(buatHeaderPanel(), BorderLayout.NORTH);
        add(buatKontenUtama(), BorderLayout.CENTER);

        refreshSemuaTampilan();
    }

    public JTabbedPane getTabbedPane() {
        return tabbedPane;
    }

    private JPanel buatHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(BG_HEADER);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("FinSim — Personal Finance & Investment Simulator");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 19));

        JLabel subtitle = new JLabel("Tema D16 | Manajemen Keuangan Pribadi, Profil Risiko & Simulasi Investasi Polimorfik");
        subtitle.setForeground(new Color(148, 163, 184));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));

        kiri.add(title);
        kiri.add(Box.createVerticalStrut(3));
        kiri.add(subtitle);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        kanan.setOpaque(false);

        lblHeaderUser = new JLabel();
        lblHeaderUser.setForeground(new Color(191, 219, 254));
        lblHeaderUser.setFont(new Font("SansSerif", Font.BOLD, 12));

        JButton btnSimpan = buatTombol("Simpan Data", PRIMARY_BLUE);
        btnSimpan.addActionListener(e -> simpanDataDenganNotif());

        JButton btnReset = buatTombol("Reset Demo", new Color(71, 85, 105));
        btnReset.addActionListener(e -> resetDataContoh());

        kanan.add(lblHeaderUser);
        kanan.add(btnSimpan);
        kanan.add(btnReset);

        header.add(kiri, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private JPanel buatKontenUtama() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(0, 16, 16, 16));

        wrapper.add(buatPanelKpi(), BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabbedPane.addTab("1. Dashboard & Rekomendasi", buatTabDashboard());
        tabbedPane.addTab("2. Pemasukan & Pengeluaran", buatTabTransaksi());
        tabbedPane.addTab("3. Target Tabungan", buatTabTabungan());
        tabbedPane.addTab("4. Portofolio Investasi", buatTabPortofolio());
        tabbedPane.addTab("5. Simulator & Profil Risiko", buatTabSimulator());

        wrapper.add(tabbedPane, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buatPanelKpi() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 12, 0));
        grid.setOpaque(false);

        lblKpiSaldo = new JLabel();
        lblKpiTabungan = new JLabel();
        lblKpiInvestasi = new JLabel();
        lblKpiNetWorth = new JLabel();

        grid.add(buatKartuKpi("Saldo Utama (Dompet)", lblKpiSaldo, PRIMARY_BLUE));
        grid.add(buatKartuKpi("Total Target Tabungan", lblKpiTabungan, new Color(14, 116, 144)));
        grid.add(buatKartuKpi("Nilai Portofolio Investasi", lblKpiInvestasi, GREEN_OK));
        grid.add(buatKartuKpi("Total Kekayaan Bersih", lblKpiNetWorth, new Color(109, 40, 217)));
        return grid;
    }

    private JPanel buatKartuKpi(String judul, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 1, 1, accent),
                new EmptyBorder(10, 14, 10, 14)));

        JLabel title = new JLabel(judul);
        title.setForeground(TEXT_MUTED);
        title.setFont(new Font("SansSerif", Font.BOLD, 12));

        valueLabel.setForeground(TEXT_DARK);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatTabDashboard() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_APP);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Kiri: Grafik Komposisi Portofolio Aktual vs Ideal
        JPanel cardGrafik = buatSectionCard("Visualisasi Komposisi Portofolio & Arus Kas");
        grafikKomposisiPanel = new GrafikKomposisiPanel();
        cardGrafik.add(grafikKomposisiPanel, BorderLayout.CENTER);

        // Kanan: Rekomendasi Cerdas
        JPanel cardRek = buatSectionCard("Rekomendasi Penasihat Keuangan (Decision Engine)");
        txtRekomendasi = new JTextArea();
        txtRekomendasi.setEditable(false);
        txtRekomendasi.setLineWrap(true);
        txtRekomendasi.setWrapStyleWord(true);
        txtRekomendasi.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtRekomendasi.setBorder(new EmptyBorder(8, 8, 8, 8));
        cardRek.add(new JScrollPane(txtRekomendasi), BorderLayout.CENTER);

        JSplitPane splitAtas = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, cardGrafik, cardRek);
        splitAtas.setResizeWeight(0.52);
        splitAtas.setDividerSize(8);
        splitAtas.setBorder(null);

        // Bawah: Pengaturan Profil Ringkas
        JPanel cardProfil = buatSectionCard("Profil Pemilik Akun");
        JPanel formProfil = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        formProfil.setOpaque(false);

        txtProfilNama = new JTextField(16);
        txtProfilUsia = new JTextField(5);
        txtProfilPenghasilan = new JTextField(12);
        JButton btnUpdateProfil = buatTombol("Perbarui Profil", PRIMARY_BLUE);
        btnUpdateProfil.addActionListener(e -> perbaruiProfilDasar());

        formProfil.add(new JLabel("Nama:"));
        formProfil.add(txtProfilNama);
        formProfil.add(new JLabel("Usia:"));
        formProfil.add(txtProfilUsia);
        formProfil.add(new JLabel("Penghasilan/Bulan (Rp):"));
        formProfil.add(txtProfilPenghasilan);
        formProfil.add(btnUpdateProfil);

        cardProfil.add(formProfil, BorderLayout.CENTER);

        panel.add(splitAtas, BorderLayout.CENTER);
        panel.add(cardProfil, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatTabTransaksi() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_APP);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Form Kiri
        JPanel formCard = buatSectionCard("Catat Transaksi Baru");
        formCard.setPreferredSize(new Dimension(350, 0));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = buatGbc();

        cmbJenisTx = new JComboBox<>(new String[]{"Pemasukan", "Pengeluaran"});
        cmbKategoriTx = new JComboBox<>(new String[]{
                "Gaji / Uang Saku", "Freelance", "Bonus",
                "Makan & Kebutuhan", "Transportasi", "Tagihan & Internet", "Hiburan", "Lainnya"});
        cmbKategoriTx.setEditable(true);
        txtDeskripsiTx = new JTextField();
        txtNominalTx = new JTextField();
        txtDetailTx = new JTextField("Transfer / QRIS");
        chkKebutuhanPokok = new JCheckBox("Termasuk Kebutuhan Pokok", true);
        chkKebutuhanPokok.setOpaque(false);

        cmbJenisTx.addActionListener(e -> {
            boolean isPengeluaran = "Pengeluaran".equals(cmbJenisTx.getSelectedItem());
            chkKebutuhanPokok.setEnabled(isPengeluaran);
        });
        chkKebutuhanPokok.setEnabled(false);

        tambahBarisForm(grid, gbc, 0, "Jenis Transaksi:", cmbJenisTx);
        tambahBarisForm(grid, gbc, 1, "Kategori:", cmbKategoriTx);
        tambahBarisForm(grid, gbc, 2, "Deskripsi:", txtDeskripsiTx);
        tambahBarisForm(grid, gbc, 3, "Nominal (Rp):", txtNominalTx);
        tambahBarisForm(grid, gbc, 4, "Sumber / Metode:", txtDetailTx);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        grid.add(chkKebutuhanPokok, gbc);

        JButton btnTambahTx = buatTombol("Simpan Transaksi", PRIMARY_BLUE);
        btnTambahTx.addActionListener(e -> prosesTambahTransaksi());
        gbc.gridy = 6;
        gbc.insets = new Insets(12, 4, 4, 4);
        grid.add(btnTambahTx, gbc);

        gbc.gridy = 7;
        gbc.weighty = 1.0;
        grid.add(Box.createVerticalGlue(), gbc);

        formCard.add(grid, BorderLayout.CENTER);

        // Tabel Kanan
        JPanel tableCard = buatSectionCard("Riwayat Transaksi Keuangan");
        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(0, 0, 8, 0));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPanel.setOpaque(false);
        cmbFilterTx = new JComboBox<>(new String[]{"Semua", "PEMASUKAN", "PENGELUARAN"});
        cmbFilterTx.addActionListener(e -> refreshTabelTransaksi());
        filterPanel.add(new JLabel("Filter Jenis:"));
        filterPanel.add(cmbFilterTx);

        lblRingkasanArusKas = new JLabel();
        lblRingkasanArusKas.setFont(new Font("SansSerif", Font.BOLD, 12));

        topBar.add(filterPanel, BorderLayout.WEST);
        topBar.add(lblRingkasanArusKas, BorderLayout.EAST);

        modelTabelTx = new DefaultTableModel(
                new String[]{"ID", "Tanggal", "Jenis", "Kategori", "Deskripsi", "Nominal", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelTx = new JTable(modelTabelTx);
        styleTable(tabelTx);
        tabelTx.getColumnModel().getColumn(2).setCellRenderer(new JenisTransaksiRenderer());
        tabelTx.getColumnModel().getColumn(5).setCellRenderer(new RightAlignRenderer());

        tableCard.add(topBar, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(tabelTx), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabTabungan() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_APP);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel leftContainer = new JPanel();
        leftContainer.setOpaque(false);
        leftContainer.setPreferredSize(new Dimension(350, 0));
        leftContainer.setLayout(new BoxLayout(leftContainer, BoxLayout.Y_AXIS));

        // Form 1: Buat Target Baru
        JPanel cardBaru = buatSectionCard("Buat Target Tabungan Baru");
        JPanel g1 = new JPanel(new GridBagLayout());
        g1.setOpaque(false);
        GridBagConstraints gbc1 = buatGbc();

        txtNamaTarget = new JTextField();
        txtNominalTarget = new JTextField();
        txtTenggatBulan = new JTextField("6");
        JButton btnBuatTarget = buatTombol("Tambah Target", PRIMARY_BLUE);
        btnBuatTarget.addActionListener(e -> prosesBuatTargetTabungan());

        tambahBarisForm(g1, gbc1, 0, "Nama Target:", txtNamaTarget);
        tambahBarisForm(g1, gbc1, 1, "Target Nominal (Rp):", txtNominalTarget);
        tambahBarisForm(g1, gbc1, 2, "Tenggat (Bulan):", txtTenggatBulan);
        gbc1.gridx = 0;
        gbc1.gridy = 3;
        gbc1.gridwidth = 2;
        gbc1.insets = new Insets(10, 4, 4, 4);
        g1.add(btnBuatTarget, gbc1);
        cardBaru.add(g1, BorderLayout.CENTER);

        // Form 2: Alokasi Dana
        JPanel cardAlokasi = buatSectionCard("Alokasi Saldo ke Target Tabungan");
        JPanel g2 = new JPanel(new GridBagLayout());
        g2.setOpaque(false);
        GridBagConstraints gbc2 = buatGbc();

        cmbPilihTarget = new JComboBox<>();
        txtNominalAlokasi = new JTextField();
        JButton btnAlokasi = buatTombol("Setor ke Tabungan", GREEN_OK);
        btnAlokasi.addActionListener(e -> prosesAlokasiTabungan());

        tambahBarisForm(g2, gbc2, 0, "Pilih Target:", cmbPilihTarget);
        tambahBarisForm(g2, gbc2, 1, "Nominal Setor (Rp):", txtNominalAlokasi);
        gbc2.gridx = 0;
        gbc2.gridy = 2;
        gbc2.gridwidth = 2;
        gbc2.insets = new Insets(10, 4, 4, 4);
        g2.add(btnAlokasi, gbc2);
        cardAlokasi.add(g2, BorderLayout.CENTER);

        leftContainer.add(cardBaru);
        leftContainer.add(Box.createVerticalStrut(12));
        leftContainer.add(cardAlokasi);
        leftContainer.add(Box.createVerticalGlue());

        // Tabel Target Tabungan
        JPanel tableCard = buatSectionCard("Daftar & Progres Target Tabungan");
        modelTabelTabungan = new DefaultTableModel(
                new String[]{"ID", "Nama Target", "Terkumpul", "Target Nominal", "Progres (%)", "Tenggat", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelTabungan = new JTable(modelTabelTabungan);
        styleTable(tabelTabungan);
        tabelTabungan.getColumnModel().getColumn(2).setCellRenderer(new RightAlignRenderer());
        tabelTabungan.getColumnModel().getColumn(3).setCellRenderer(new RightAlignRenderer());
        tabelTabungan.getColumnModel().getColumn(4).setCellRenderer(new ProgressBarRenderer());

        tableCard.add(new JScrollPane(tabelTabungan), BorderLayout.CENTER);

        panel.add(leftContainer, BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabPortofolio() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_APP);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formCard = buatSectionCard("Beli Aset Investasi Baru");
        formCard.setPreferredSize(new Dimension(360, 0));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = buatGbc();

        cmbJenisAset = new JComboBox<>(new String[]{"Deposito", "Reksa Dana", "Saham"});
        txtNamaAset = new JTextField();
        txtModalAset = new JTextField();

        cardParamAset = new CardLayout();
        panelParamAset = new JPanel(cardParamAset);
        panelParamAset.setOpaque(false);

        // Card Deposito
        JPanel pDepo = new JPanel(new GridBagLayout());
        pDepo.setOpaque(false);
        GridBagConstraints gd = buatGbc();
        txtDepoBunga = new JTextField("5.5");
        txtDepoTenor = new JTextField("12");
        tambahBarisForm(pDepo, gd, 0, "Bunga (%/tahun):", txtDepoBunga);
        tambahBarisForm(pDepo, gd, 1, "Tenor (bulan):", txtDepoTenor);

        // Card Reksa Dana
        JPanel pRd = new JPanel(new GridBagLayout());
        pRd.setOpaque(false);
        GridBagConstraints gr = buatGbc();
        cmbRdJenis = new JComboBox<>(new String[]{"Pasar Uang", "Pendapatan Tetap", "Campuran"});
        txtRdReturn = new JTextField("8.5");
        tambahBarisForm(pRd, gr, 0, "Jenis Reksa Dana:", cmbRdJenis);
        tambahBarisForm(pRd, gr, 1, "Base Return (%/thn):", txtRdReturn);

        // Card Saham
        JPanel pSaham = new JPanel(new GridBagLayout());
        pSaham.setOpaque(false);
        GridBagConstraints gs = buatGbc();
        txtSahamTicker = new JTextField("BBCA");
        txtSahamBeta = new JTextField("1.25");
        tambahBarisForm(pSaham, gs, 0, "Kode Ticker:", txtSahamTicker);
        tambahBarisForm(pSaham, gs, 1, "Koefisien Beta:", txtSahamBeta);

        panelParamAset.add(pDepo, "Deposito");
        panelParamAset.add(pRd, "Reksa Dana");
        panelParamAset.add(pSaham, "Saham");

        cmbJenisAset.addActionListener(e ->
                cardParamAset.show(panelParamAset, (String) cmbJenisAset.getSelectedItem()));

        tambahBarisForm(grid, gbc, 0, "Instrumen:", cmbJenisAset);
        tambahBarisForm(grid, gbc, 1, "Nama Aset:", txtNamaAset);
        tambahBarisForm(grid, gbc, 2, "Modal Awal (Rp):", txtModalAset);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        grid.add(panelParamAset, gbc);

        JButton btnBeliAset = buatTombol("Beli Aset (Potong Saldo)", PRIMARY_BLUE);
        btnBeliAset.addActionListener(e -> prosesBeliAset());
        gbc.gridy = 4;
        gbc.insets = new Insets(12, 4, 4, 4);
        grid.add(btnBeliAset, gbc);

        gbc.gridy = 5;
        gbc.weighty = 1.0;
        grid.add(Box.createVerticalGlue(), gbc);

        formCard.add(grid, BorderLayout.CENTER);

        // Tabel Portofolio
        JPanel tableCard = buatSectionCard("Daftar Aset dalam Portofolio Investasi");
        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(0, 0, 8, 0));

        lblRingkasanPortofolio = new JLabel();
        lblRingkasanPortofolio.setFont(new Font("SansSerif", Font.BOLD, 12));

        JButton btnCairkan = buatTombol("Cairkan / Jual Aset Terpilih", AMBER_WARN);
        btnCairkan.addActionListener(e -> prosesCairkanAset());

        topBar.add(lblRingkasanPortofolio, BorderLayout.WEST);
        topBar.add(btnCairkan, BorderLayout.EAST);

        modelTabelAset = new DefaultTableModel(
                new String[]{"ID", "Jenis", "Nama Aset", "Parameter", "Modal Awal", "Nilai Sekarang", "Profit/Loss", "Risiko"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelAset = new JTable(modelTabelAset);
        styleTable(tabelAset);
        tabelAset.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelAset.getColumnModel().getColumn(4).setCellRenderer(new RightAlignRenderer());
        tabelAset.getColumnModel().getColumn(5).setCellRenderer(new RightAlignRenderer());
        tabelAset.getColumnModel().getColumn(6).setCellRenderer(new ProfitLossRenderer());

        tableCard.add(topBar, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(tabelAset), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabSimulator() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_APP);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Atas: Kuesioner Profil Risiko & Kontrol Simulasi berdampingan
        JPanel topGrid = new JPanel(new GridLayout(1, 2, 12, 0));
        topGrid.setOpaque(false);

        // Card Profil Risiko
        JPanel cardProfil = buatSectionCard("Penentuan Profil Risiko (Kuesioner)");
        JPanel gp = new JPanel(new GridBagLayout());
        gp.setOpaque(false);
        GridBagConstraints gbp = buatGbc();

        cmbQHorison = new JComboBox<>(new String[]{
                "1 - Jangka Pendek (< 1 tahun)",
                "2 - Jangka Menengah (1 - 3 tahun)",
                "3 - Jangka Panjang (> 3 tahun)"});
        cmbQToleransi = new JComboBox<>(new String[]{
                "1 - Tidak siap turun (utamakan aman)",
                "2 - Siap fluktuasi wajar (< 15%)",
                "3 - Siap risiko tinggi demi return besar"});
        cmbQTujuan = new JComboBox<>(new String[]{
                "1 - Perlindungan nilai / dana darurat",
                "2 - Pertumbuhan seimbang",
                "3 - Pertumbuhan aset agresif"});
        cmbQHorison.setSelectedIndex(1);
        cmbQToleransi.setSelectedIndex(1);
        cmbQTujuan.setSelectedIndex(1);

        lblProfilAktif = new JLabel();
        lblProfilAktif.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblProfilAktif.setForeground(PRIMARY_BLUE);

        JButton btnHitungProfil = buatTombol("Evaluasi & Terapkan Profil Risiko", PRIMARY_BLUE);
        btnHitungProfil.addActionListener(e -> prosesEvaluasiProfil());

        tambahBarisForm(gp, gbp, 0, "Horison Waktu:", cmbQHorison);
        tambahBarisForm(gp, gbp, 1, "Toleransi Turun:", cmbQToleransi);
        tambahBarisForm(gp, gbp, 2, "Tujuan Investasi:", cmbQTujuan);
        gbp.gridx = 0;
        gbp.gridy = 3;
        gbp.gridwidth = 2;
        gp.add(lblProfilAktif, gbp);
        gbp.gridy = 4;
        gp.add(btnHitungProfil, gbp);
        cardProfil.add(gp, BorderLayout.CENTER);

        // Card Kontrol Simulasi
        JPanel cardSim = buatSectionCard("Simulator Skenario Untung / Rugi Investasi");
        JPanel gs = new JPanel(new GridBagLayout());
        gs.setOpaque(false);
        GridBagConstraints gbs = buatGbc();

        List<String> opsiSkenario = new ArrayList<>();
        for (SkenarioPasar sk : SkenarioPasar.values()) {
            opsiSkenario.add(sk.getLabel());
        }
        opsiSkenario.add("Custom Persentase Pasar (%)");

        cmbSkenarioSim = new JComboBox<>(opsiSkenario.toArray(new String[0]));
        txtCustomPersen = new JTextField("15");
        txtCustomPersen.setEnabled(false);
        cmbSkenarioSim.addActionListener(e ->
                txtCustomPersen.setEnabled(cmbSkenarioSim.getSelectedIndex() == SkenarioPasar.values().length));

        txtDurasiSim = new JTextField("12");
        chkTerapkanSim = new JCheckBox("Terapkan nilai proyeksi langsung ke portofolio");
        chkTerapkanSim.setOpaque(false);

        JButton btnJalankanSim = buatTombol("Jalankan Simulasi Pasar", GREEN_OK);
        btnJalankanSim.addActionListener(e -> prosesSimulasi());

        tambahBarisForm(gs, gbs, 0, "Skenario Pasar:", cmbSkenarioSim);
        tambahBarisForm(gs, gbs, 1, "Custom Pasar (%):", txtCustomPersen);
        tambahBarisForm(gs, gbs, 2, "Durasi (Bulan):", txtDurasiSim);
        gbs.gridx = 0;
        gbs.gridy = 3;
        gbs.gridwidth = 2;
        gs.add(chkTerapkanSim, gbs);
        gbs.gridy = 4;
        gs.add(btnJalankanSim, gbs);
        cardSim.add(gs, BorderLayout.CENTER);

        topGrid.add(cardProfil);
        topGrid.add(cardSim);

        // Bawah: Tabel Hasil Simulasi + Grafik Batang Sebelum vs Sesudah
        JPanel cardHasil = buatSectionCard("Hasil Proyeksi Simulasi Per Aset (Polimorfik)");
        lblRingkasanSim = new JLabel("Pilih skenario lalu klik 'Jalankan Simulasi Pasar' untuk melihat proyeksi untung/rugi.");
        lblRingkasanSim.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblRingkasanSim.setBorder(new EmptyBorder(0, 0, 8, 0));

        modelTabelSim = new DefaultTableModel(
                new String[]{"Aset", "Jenis", "Risiko", "Nilai Sebelum", "Nilai Proyeksi", "Selisih (Rp)", "Perubahan (%)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelSim = new JTable(modelTabelSim);
        styleTable(tabelSim);
        tabelSim.getColumnModel().getColumn(3).setCellRenderer(new RightAlignRenderer());
        tabelSim.getColumnModel().getColumn(4).setCellRenderer(new RightAlignRenderer());
        tabelSim.getColumnModel().getColumn(5).setCellRenderer(new ProfitLossRenderer());
        tabelSim.getColumnModel().getColumn(6).setCellRenderer(new ProfitLossRenderer());

        grafikSimulasiPanel = new GrafikSimulasiPanel();

        JSplitPane splitHasil = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(tabelSim),
                grafikSimulasiPanel);
        splitHasil.setResizeWeight(0.62);
        splitHasil.setDividerSize(8);
        splitHasil.setBorder(null);

        cardHasil.add(lblRingkasanSim, BorderLayout.NORTH);
        cardHasil.add(splitHasil, BorderLayout.CENTER);

        panel.add(topGrid, BorderLayout.NORTH);
        panel.add(cardHasil, BorderLayout.CENTER);
        return panel;
    }

    // ==================== EVENT HANDLERS ====================

    private void perbaruiProfilDasar() {
        try {
            pengguna.setNama(txtProfilNama.getText());
            pengguna.setUsia(Integer.parseInt(txtProfilUsia.getText().trim()));
            pengguna.setPenghasilanBulanan(parseNominal(txtProfilPenghasilan.getText()));
            simpanOtomatis();
            refreshSemuaTampilan();
            JOptionPane.showMessageDialog(this, "Profil pengguna berhasil diperbarui!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            tampilkanError("Format usia atau penghasilan harus berupa angka valid.");
        } catch (KeuanganException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void prosesTambahTransaksi() {
        try {
            String jenis = (String) cmbJenisTx.getSelectedItem();
            String kategori = String.valueOf(cmbKategoriTx.getSelectedItem());
            String deskripsi = txtDeskripsiTx.getText();
            double nominal = parseNominal(txtNominalTx.getText());
            String detail = txtDetailTx.getText();

            Transaksi tx;
            if ("Pemasukan".equals(jenis)) {
                tx = new Pemasukan(null, LocalDate.now(), kategori, deskripsi, nominal, detail);
            } else {
                tx = new Pengeluaran(
                        null, LocalDate.now(), kategori, deskripsi, nominal,
                        detail, chkKebutuhanPokok.isSelected());
            }

            pengguna.getDompet().tambahTransaksi(tx);
            simpanOtomatis();
            txtDeskripsiTx.setText("");
            txtNominalTx.setText("");
            refreshSemuaTampilan();
            JOptionPane.showMessageDialog(this, jenis + " berhasil dicatat.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (KeuanganException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void prosesBuatTargetTabungan() {
        try {
            String nama = txtNamaTarget.getText();
            double target = parseNominal(txtNominalTarget.getText());
            int bulan = Integer.parseInt(txtTenggatBulan.getText().trim());
            if (bulan <= 0) {
                throw new NominalTidakValidException("Tenggat bulan harus lebih dari 0.");
            }
            TargetTabungan tt = new TargetTabungan(
                    null, nama, target, LocalDate.now().plusMonths(bulan));
            pengguna.getDompet().tambahTargetTabungan(tt);
            simpanOtomatis();
            txtNamaTarget.setText("");
            txtNominalTarget.setText("");
            refreshSemuaTampilan();
            JOptionPane.showMessageDialog(this, "Target tabungan '" + tt.getNamaTarget() + "' berhasil dibuat.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            tampilkanError("Tenggat bulan harus berupa angka bulat.");
        } catch (KeuanganException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void prosesAlokasiTabungan() {
        TargetTabungan target = (TargetTabungan) cmbPilihTarget.getSelectedItem();
        if (target == null) {
            tampilkanError("Belum ada target tabungan yang dipilih.");
            return;
        }
        try {
            double nominal = parseNominal(txtNominalAlokasi.getText());
            pengguna.getDompet().alokasiKeTabungan(target.getIdTarget(), nominal);
            simpanOtomatis();
            txtNominalAlokasi.setText("");
            refreshSemuaTampilan();
            JOptionPane.showMessageDialog(this,
                    "Berhasil mengalokasikan " + formatRupiah(nominal) + " ke " + target.getNamaTarget(),
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (KeuanganException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void prosesBeliAset() {
        try {
            String jenis = (String) cmbJenisAset.getSelectedItem();
            String nama = txtNamaAset.getText();
            double modal = parseNominal(txtModalAset.getText());

            AsetInvestasi aset;
            if ("Deposito".equals(jenis)) {
                double bunga = parseAngka(txtDepoBunga.getText()) / 100.0;
                int tenor = Integer.parseInt(txtDepoTenor.getText().trim());
                aset = new Deposito(null, nama, modal, LocalDate.now(), bunga, tenor);
            } else if ("Reksa Dana".equals(jenis)) {
                String jenisRd = (String) cmbRdJenis.getSelectedItem();
                double ret = parseAngka(txtRdReturn.getText()) / 100.0;
                aset = new ReksaDana(null, nama, modal, LocalDate.now(), jenisRd, ret);
            } else {
                String ticker = txtSahamTicker.getText();
                double beta = parseAngka(txtSahamBeta.getText());
                aset = new Saham(null, nama, modal, LocalDate.now(), ticker, beta);
            }

            pengguna.beliAsetInvestasi(aset);
            simpanOtomatis();
            txtNamaAset.setText("");
            txtModalAset.setText("");
            refreshSemuaTampilan();
            JOptionPane.showMessageDialog(this, "Berhasil membeli aset " + aset.getNamaAset() + ".",
                    "Investasi Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            tampilkanError("Pastikan angka parameter aset (tenor/bunga/beta) diisi dengan format benar.");
        } catch (KeuanganException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void prosesCairkanAset() {
        int row = tabelAset.getSelectedRow();
        if (row < 0) {
            tampilkanError("Pilih salah satu baris aset pada tabel terlebih dahulu.");
            return;
        }
        String idAset = String.valueOf(modelTabelAset.getValueAt(row, 0));
        String namaAset = String.valueOf(modelTabelAset.getValueAt(row, 2));
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cairkan aset '" + namaAset + "' ke saldo utama dompet?",
                "Konfirmasi Pencairan",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            double hasil = pengguna.jualAsetInvestasi(idAset);
            simpanOtomatis();
            refreshSemuaTampilan();
            JOptionPane.showMessageDialog(this,
                    "Aset dicairkan! Dana masuk ke saldo utama: " + formatRupiah(hasil),
                    "Pencairan Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (KeuanganException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void prosesEvaluasiProfil() {
        int s1 = cmbQHorison.getSelectedIndex() + 1;
        int s2 = cmbQToleransi.getSelectedIndex() + 1;
        int s3 = cmbQTujuan.getSelectedIndex() + 1;
        ProfilRisiko hasil = penasihat.evaluasiProfilRisiko(s1, s2, s3);
        pengguna.setProfilRisiko(hasil);
        simpanOtomatis();
        refreshSemuaTampilan();
        JOptionPane.showMessageDialog(this,
                "Profil Risiko Anda ditetapkan: " + hasil.toString(),
                "Hasil Evaluasi Profil Risiko", JOptionPane.INFORMATION_MESSAGE);
    }

    public void prosesSimulasi() {
        if (pengguna.getPortofolio().getDaftarAset().isEmpty()) {
            tampilkanError("Portofolio investasi masih kosong. Beli aset terlebih dahulu pada Tab 4.");
            return;
        }
        try {
            int bulan = Integer.parseInt(txtDurasiSim.getText().trim());
            boolean terapkan = chkTerapkanSim.isSelected();
            int idx = cmbSkenarioSim.getSelectedIndex();
            SkenarioPasar[] skenarios = SkenarioPasar.values();

            List<HasilProyeksiAset> hasil;
            String judulSkenario;
            if (idx < skenarios.length) {
                SkenarioPasar sk = skenarios[idx];
                judulSkenario = sk.getLabel();
                hasil = simulator.jalankanSimulasi(pengguna.getPortofolio(), sk, bulan, terapkan);
            } else {
                double persen = parseAngka(txtCustomPersen.getText());
                judulSkenario = String.format("Custom %+.1f%%", persen);
                hasil = simulator.jalankanSimulasiCustom(pengguna.getPortofolio(), persen, bulan, terapkan);
            }

            if (terapkan) {
                simpanOtomatis();
                refreshSemuaTampilan();
            }

            tampilkanHasilSimulasi(hasil, judulSkenario, bulan, terapkan);
        } catch (NumberFormatException ex) {
            tampilkanError("Durasi bulan dan persentase custom harus berupa angka valid.");
        } catch (KeuanganException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void tampilkanHasilSimulasi(
            List<HasilProyeksiAset> hasilList,
            String judulSkenario,
            int bulan,
            boolean diterapkan) {
        modelTabelSim.setRowCount(0);
        double totalSebelum = 0;
        double totalSesudah = 0;

        for (HasilProyeksiAset h : hasilList) {
            totalSebelum += h.getNilaiSebelum();
            totalSesudah += h.getNilaiProyeksi();
            modelTabelSim.addRow(new Object[]{
                    h.getNamaAset(),
                    h.getJenisAset(),
                    h.getTingkatRisiko(),
                    formatRupiah(h.getNilaiSebelum()),
                    formatRupiah(h.getNilaiProyeksi()),
                    formatSelisihRupiah(h.getSelisihNominal()),
                    String.format("%+.2f%%", h.getPersentasePerubahan())
            });
        }

        double selisihTotal = totalSesudah - totalSebelum;
        double persenTotal = (totalSebelum > 0) ? (selisihTotal / totalSebelum) * 100.0 : 0.0;
        lblRingkasanSim.setForeground(selisihTotal >= 0 ? GREEN_OK : RED_ALERT);
        lblRingkasanSim.setText(String.format(
                "%s (%d bln)%s | Total Sebelum: %s -> Proyeksi: %s (%s / %+.2f%%)",
                judulSkenario,
                bulan,
                diterapkan ? " [DITERAPKAN]" : " [PREVIEW]",
                formatRupiah(totalSebelum),
                formatRupiah(totalSesudah),
                formatSelisihRupiah(selisihTotal),
                persenTotal));

        grafikSimulasiPanel.setData(hasilList);
    }

    // ==================== REFRESH & STORAGE ====================

    public void refreshSemuaTampilan() {
        DompetKeuangan dompet = pengguna.getDompet();
        PortofolioInvestasi port = pengguna.getPortofolio();

        lblHeaderUser.setText(pengguna.getNama() + "  |  Profil: " + pengguna.getProfilRisiko().name());
        lblKpiSaldo.setText(formatRupiah(dompet.getSaldoUtama()));
        lblKpiTabungan.setText(formatRupiah(dompet.getTotalTabungan()));

        double pl = port.getTotalProfitLoss();
        lblKpiInvestasi.setText(formatRupiah(port.getTotalNilaiSekarang())
                + " (" + (pl >= 0 ? "+" : "") + String.format("%.1f%%",
                port.getTotalModal() > 0 ? (pl / port.getTotalModal()) * 100.0 : 0.0) + ")");
        lblKpiNetWorth.setText(formatRupiah(pengguna.getTotalKekayaanBersih()));

        // Dashboard
        txtProfilNama.setText(pengguna.getNama());
        txtProfilUsia.setText(String.valueOf(pengguna.getUsia()));
        txtProfilPenghasilan.setText(String.format(Locale.US, "%.0f", pengguna.getPenghasilanBulanan()));

        StringBuilder sbRek = new StringBuilder();
        for (String baris : penasihat.buatRekomendasi(pengguna)) {
            sbRek.append("• ").append(baris).append("\n\n");
        }
        txtRekomendasi.setText(sbRek.toString());
        txtRekomendasi.setCaretPosition(0);
        grafikKomposisiPanel.setData(pengguna);

        // Transaksi
        refreshTabelTransaksi();

        // Tabungan
        modelTabelTabungan.setRowCount(0);
        cmbPilihTarget.removeAllItems();
        for (TargetTabungan tt : dompet.getDaftarTabungan()) {
            cmbPilihTarget.addItem(tt);
            modelTabelTabungan.addRow(new Object[]{
                    tt.getIdTarget(),
                    tt.getNamaTarget(),
                    formatRupiah(tt.getDanaTerkumpul()),
                    formatRupiah(tt.getTargetNominal()),
                    (int) Math.round(tt.getPersentaseTercapai()),
                    tt.getTenggatWaktu().toString(),
                    tt.getStatusLabel()
            });
        }

        // Portofolio
        modelTabelAset.setRowCount(0);
        for (AsetInvestasi a : port.getDaftarAset()) {
            modelTabelAset.addRow(new Object[]{
                    a.getIdAset(),
                    a.getJenisAset(),
                    a.getNamaAset(),
                    a.getParameterRingkas(),
                    formatRupiah(a.getModalAwal()),
                    formatRupiah(a.getNilaiSekarang()),
                    formatSelisihRupiah(a.getKeuntunganRugi()) + String.format(" (%+.1f%%)", a.getPersentaseReturn()),
                    a.getTingkatRisiko()
            });
        }
        lblRingkasanPortofolio.setText(String.format(
                "Total Modal: %s  |  Nilai Kini: %s  |  Profit/Loss: %s",
                formatRupiah(port.getTotalModal()),
                formatRupiah(port.getTotalNilaiSekarang()),
                formatSelisihRupiah(port.getTotalProfitLoss())));

        // Profil Risiko Label
        lblProfilAktif.setText("Profil Aktif: " + pengguna.getProfilRisiko().toString());
    }

    private void refreshTabelTransaksi() {
        modelTabelTx.setRowCount(0);
        String filter = (String) cmbFilterTx.getSelectedItem();
        DompetKeuangan dompet = pengguna.getDompet();
        for (Transaksi t : dompet.getDaftarTransaksi()) {
            if (!"Semua".equals(filter) && !t.getJenis().equals(filter)) {
                continue;
            }
            modelTabelTx.addRow(new Object[]{
                    t.getIdTransaksi(),
                    t.getTanggal().toString(),
                    t.getJenis(),
                    t.getKategori(),
                    t.getDeskripsi(),
                    formatRupiah(t.getNominal()),
                    t.getDetailTambahan()
            });
        }
        lblRingkasanArusKas.setText(String.format(
                "Total Masuk: %s   |   Total Keluar: %s",
                formatRupiah(dompet.getTotalPemasukan()),
                formatRupiah(dompet.getTotalPengeluaran())));
    }

    private void simpanOtomatis() {
        try {
            storage.simpanPengguna(pengguna);
        } catch (Exception ex) {
            tampilkanError("Gagal menyimpan data ke penyimpanan lokal: " + ex.getMessage());
        }
    }

    private void simpanDataDenganNotif() {
        try {
            storage.simpanPengguna(pengguna);
            JOptionPane.showMessageDialog(this,
                    "Data berhasil disimpan ke:\n" + storage.getFilePath().toAbsolutePath()
                    + "\nRingkasan CSV:\n" + storage.getCsvSummaryPath().toAbsolutePath(),
                    "Penyimpanan Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            tampilkanError("Gagal menyimpan data: " + ex.getMessage());
        }
    }

    private void resetDataContoh() {
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Reset seluruh data kembali ke skenario demo awal?",
                "Konfirmasi Reset Data",
                JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            this.pengguna = DataStorage.buatDataContohDefault();
            storage.simpanPengguna(this.pengguna);
            modelTabelSim.setRowCount(0);
            lblRingkasanSim.setText("Data di-reset ke contoh awal. Jalankan simulasi untuk melihat proyeksi.");
            lblRingkasanSim.setForeground(TEXT_DARK);
            grafikSimulasiPanel.setData(new ArrayList<>());
            refreshSemuaTampilan();
        } catch (Exception ex) {
            tampilkanError("Gagal mereset data demo: " + ex.getMessage());
        }
    }

    // ==================== HELPER UI & PARSING ====================

    private double parseNominal(String raw) throws NominalTidakValidException {
        double val = parseAngkaInternal(raw);
        if (val <= 0) {
            throw new NominalTidakValidException("Nominal harus lebih besar dari 0.");
        }
        return val;
    }

    private double parseAngka(String raw) throws NominalTidakValidException {
        return parseAngkaInternal(raw);
    }

    private double parseAngkaInternal(String raw) throws NominalTidakValidException {
        if (raw == null || raw.isBlank()) {
            throw new NominalTidakValidException("Input angka tidak boleh kosong.");
        }
        try {
            String cleaned = raw.trim().replace("Rp", "").replace(" ", "").replace("_", "");
            // Izinkan pemisah ribuan titik jika ada lebih dari 3 digit setelah titik
            if (cleaned.matches("-?\\d{1,3}(\\.\\d{3})+")) {
                cleaned = cleaned.replace(".", "");
            } else {
                cleaned = cleaned.replace(",", "");
            }
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException ex) {
            throw new NominalTidakValidException("Format angka '" + raw + "' tidak valid.");
        }
    }

    private static String formatRupiah(double nominal) {
        return RUPIAH_FMT.format(Math.round(nominal));
    }

    private static String formatSelisihRupiah(double selisih) {
        String prefix = selisih >= 0 ? "+" : "-";
        return prefix + formatRupiah(Math.abs(selisih));
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi / Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel buatSectionCard(String judul) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SLATE, 1),
                new EmptyBorder(12, 14, 12, 14)));

        JLabel title = new JLabel(judul);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(TEXT_DARK);
        title.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SLATE),
                new EmptyBorder(0, 0, 6, 0)));

        card.add(title, BorderLayout.NORTH);
        return card;
    }

    private JButton buatTombol(String teks, Color bg) {
        JButton btn = new JButton(teks);
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        return btn;
    }

    private GridBagConstraints buatGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        return gbc;
    }

    private void tambahBarisForm(JPanel p, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridwidth = 1;
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        p.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        p.add(comp, gbc);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(226, 232, 240));
        table.setGridColor(new Color(226, 232, 240));
        table.setShowVerticalLines(false);
    }

    // ==================== CUSTOM RENDERERS & CHARTS ====================

    private static class RightAlignRenderer extends DefaultTableCellRenderer {
        RightAlignRenderer() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }
    }

    private static class JenisTransaksiRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(getFont().deriveFont(Font.BOLD));
            if (!isSelected) {
                c.setForeground("PEMASUKAN".equals(String.valueOf(value)) ? GREEN_OK : RED_ALERT);
            }
            return c;
        }
    }

    private static class ProfitLossRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setFont(getFont().deriveFont(Font.BOLD));
            if (!isSelected) {
                String txt = String.valueOf(value);
                c.setForeground(txt.startsWith("-") ? RED_ALERT : GREEN_OK);
            }
            return c;
        }
    }

    private static class ProgressBarRenderer extends JProgressBar implements javax.swing.table.TableCellRenderer {
        ProgressBarRenderer() {
            super(0, 100);
            setStringPainted(true);
            setFont(new Font("SansSerif", Font.BOLD, 11));
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            int val = (value instanceof Number) ? ((Number) value).intValue() : 0;
            setValue(val);
            setString(val + "%");
            setForeground(val >= 100 ? GREEN_OK : PRIMARY_BLUE);
            return this;
        }
    }

    /**
     * Panel grafik batang horizontal perbandingan komposisi portofolio aktual vs target profil risiko.
     */
    private static class GrafikKomposisiPanel extends JPanel {
        private Pengguna data;

        GrafikKomposisiPanel() {
            setBackground(Color.WHITE);
        }

        void setData(Pengguna pengguna) {
            this.data = pengguna;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int barWidth = Math.max(120, w - 190);
            int xStart = 145;
            int y = 26;

            PortofolioInvestasi port = data.getPortofolio();
            double totalInv = port.getTotalNilaiSekarang();
            Map<String, Double> komp = port.getKomposisiPerJenis();
            ProfilRisiko profil = data.getProfilRisiko();

            String[] labels = {"Deposito", "Reksa Dana", "Saham"};
            double[] targets = {
                    profil.getPorsiDeposito() * 100,
                    profil.getPorsiReksaDana() * 100,
                    profil.getPorsiSaham() * 100
            };
            Color[] colors = {
                    new Color(14, 165, 233),
                    new Color(37, 99, 235),
                    new Color(124, 58, 237)
            };

            g2.setColor(TEXT_DARK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString("Alokasi Portofolio: Aktual (Solid) vs Target Ideal " + profil.name() + " (Garis)", 16, y);
            y += 22;

            for (int i = 0; i < labels.length; i++) {
                double nilai = komp.getOrDefault(labels[i], 0.0);
                double porsiAktual = (totalInv > 0) ? (nilai / totalInv) * 100.0 : 0.0;

                g2.setColor(TEXT_DARK);
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.drawString(labels[i], 16, y + 16);

                // Background track
                g2.setColor(new Color(226, 232, 240));
                g2.fillRoundRect(xStart, y, barWidth, 22, 8, 8);

                // Actual fill
                int fillW = (int) Math.round((Math.min(100.0, porsiAktual) / 100.0) * barWidth);
                g2.setColor(colors[i]);
                g2.fillRoundRect(xStart, y, fillW, 22, 8, 8);

                // Ideal target marker
                int targetX = xStart + (int) Math.round((targets[i] / 100.0) * barWidth);
                g2.setColor(TEXT_DARK);
                g2.fillRect(targetX - 1, y - 4, 3, 30);

                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g2.drawString(String.format("%.1f%% (Ideal %.0f%%)", porsiAktual, targets[i]),
                        xStart + 6, y + 37);
                y += 54;
            }

            // Bagian Arus Kas Singkat
            y += 12;
            double masuk = data.getDompet().getTotalPemasukan();
            double keluar = data.getDompet().getTotalPengeluaran();
            double maks = Math.max(1.0, Math.max(masuk, keluar));

            g2.setColor(TEXT_DARK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString("Perbandingan Total Arus Kas", 16, y);
            y += 18;

            gambarBarArus(g2, "Pemasukan", masuk, maks, GREEN_OK, xStart, y, barWidth);
            y += 34;
            gambarBarArus(g2, "Pengeluaran", keluar, maks, RED_ALERT, xStart, y, barWidth);
        }

        private void gambarBarArus(
                Graphics2D g2, String label, double nilai, double maks, Color c, int x, int y, int w) {
            g2.setColor(TEXT_DARK);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString(label, 16, y + 15);
            g2.setColor(new Color(226, 232, 240));
            g2.fillRoundRect(x, y, w, 20, 8, 8);
            int fillW = (int) Math.round((nilai / maks) * w);
            g2.setColor(c);
            g2.fillRoundRect(x, y, fillW, 20, 8, 8);
            g2.setColor(fillW > 110 ? Color.WHITE : TEXT_DARK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.drawString(formatRupiah(nilai), x + 8, y + 14);
        }
    }

    /**
     * Panel grafik perbandingan nilai portofolio Sebelum vs Proyeksi Simulasi.
     */
    private static class GrafikSimulasiPanel extends JPanel {
        private List<HasilProyeksiAset> data = new ArrayList<>();

        GrafikSimulasiPanel() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(BORDER_SLATE, 1));
        }

        void setData(List<HasilProyeksiAset> hasil) {
            this.data = (hasil != null) ? hasil : new ArrayList<>();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(TEXT_DARK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString("Sebelum (Abu) vs Proyeksi", 12, 22);

            if (data.isEmpty()) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g2.drawString("Belum ada hasil simulasi.", 12, 55);
                return;
            }

            double maks = 1.0;
            for (HasilProyeksiAset h : data) {
                maks = Math.max(maks, Math.max(h.getNilaiSebelum(), h.getNilaiProyeksi()));
            }

            int w = getWidth() - 24;
            int maxBarH = Math.max(40, getHeight() - 95);
            int baseline = getHeight() - 28;
            int groupW = Math.max(55, w / data.size());
            int barW = Math.min(28, (groupW - 18) / 2);

            for (int i = 0; i < data.size(); i++) {
                HasilProyeksiAset item = data.get(i);
                int gx = 16 + i * groupW;

                int h1 = (int) Math.round((item.getNilaiSebelum() / maks) * maxBarH);
                int h2 = (int) Math.round((item.getNilaiProyeksi() / maks) * maxBarH);

                g2.setColor(new Color(148, 163, 184));
                g2.fillRect(gx, baseline - h1, barW, h1);

                g2.setColor(item.getSelisihNominal() >= 0 ? GREEN_OK : RED_ALERT);
                g2.fillRect(gx + barW + 4, baseline - h2, barW, h2);

                g2.setColor(TEXT_DARK);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                String shortName = item.getJenisAset();
                g2.drawString(shortName, gx, baseline + 14);
                g2.drawString(String.format("%+.1f%%", item.getPersentasePerubahan()), gx, baseline - h2 - 6);
            }
        }
    }
}
