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
import finsim.service.PenasihatInvestasi.RekomendasiItem;
import finsim.service.SimulatorInvestasi;
import finsim.storage.DataStorage;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Antarmuka utama aplikasi desktop FinSim dengan navigasi sidebar dan visualisasi interaktif.
 */
public class FinSimFrame extends JFrame {

    private static final Color BG_CANVAS = new Color(245, 247, 250);
    private static final Color BG_SIDEBAR = new Color(17, 24, 39);
    private static final Color BG_SIDEBAR_ACTIVE = new Color(31, 41, 55);
    private static final Color BG_SIDEBAR_HOVER = new Color(26, 35, 50);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(226, 232, 240);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color EMERALD = new Color(5, 150, 105);
    private static final Color TEAL = new Color(13, 148, 136);
    private static final Color VIOLET = new Color(124, 58, 237);
    private static final Color AMBER = new Color(217, 119, 6);
    private static final Color CRIMSON = new Color(220, 38, 38);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color TEXT_SIDEBAR = new Color(203, 213, 225);

    private static final String FONT_NAME = "Segoe UI";
    private static final NumberFormat RUPIAH_FMT = buatFormatterRupiah();
    private static final DateTimeFormatter TGL_HEADER =
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID"));

    private static NumberFormat buatFormatterRupiah() {
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        nf.setMaximumFractionDigits(0);
        return nf;
    }

    private static final String[] PAGE_KEYS = {
            "DASHBOARD", "TRANSAKSI", "TABUNGAN", "PORTOFOLIO", "SIMULATOR"
    };
    private static final String[] PAGE_TITLES = {
            "Ringkasan Keuangan",
            "Pemasukan & Pengeluaran",
            "Target Tabungan",
            "Portofolio Investasi",
            "Simulator & Profil Risiko"
    };
    private static final String[] PAGE_SUBTITLES = {
            "Pantau saldo, komposisi portofolio, arus kas, dan rekomendasi keuangan pribadi.",
            "Catat pemasukan dan pengeluaran harian dengan validasi saldo otomatis.",
            "Tetapkan target dana darurat atau tujuan finansial dan pantau progresnya.",
            "Kelola instrumen Deposito, Reksa Dana, dan Saham dalam satu portofolio.",
            "Ukur profil risiko Anda dan uji ketahanan portofolio pada berbagai skenario pasar."
    };

    private Pengguna pengguna;
    private final DataStorage storage;
    private final PenasihatInvestasi penasihat;
    private final SimulatorInvestasi simulator;

    private CardLayout contentCards;
    private JPanel contentContainer;
    private final List<SidebarNavButton> navButtons = new ArrayList<>();
    private int activePageIndex = 0;

    // Top bar & Sidebar profile
    private JLabel lblPageTitle;
    private JLabel lblPageSubtitle;
    private JLabel lblSidebarNama;
    private JLabel lblSidebarProfil;

    // KPI labels
    private JLabel lblKpiSaldo;
    private JLabel lblKpiTabungan;
    private JLabel lblKpiInvestasi;
    private JLabel lblKpiInvestasiSub;
    private JLabel lblKpiNetWorth;

    // Dashboard components
    private DonutKomposisiPanel donutPanel;
    private JPanel panelRekomendasiList;
    private JTextField txtProfilNama;
    private JTextField txtProfilUsia;
    private JTextField txtProfilPenghasilan;

    // Transaksi components
    private JComboBox<String> cmbJenisTx;
    private JComboBox<String> cmbKategoriTx;
    private JTextField txtDeskripsiTx;
    private JTextField txtNominalTx;
    private JTextField txtDetailTx;
    private JCheckBox chkKebutuhanPokok;
    private JComboBox<String> cmbFilterTx;
    private JTextField txtCariTx;
    private DefaultTableModel modelTabelTx;
    private JLabel lblRingkasanArusKas;

    // Tabungan components
    private JTextField txtNamaTarget;
    private JTextField txtNominalTarget;
    private JTextField txtTenggatBulan;
    private JComboBox<TargetTabungan> cmbPilihTarget;
    private JTextField txtNominalAlokasi;
    private DefaultTableModel modelTabelTabungan;

    // Portofolio components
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

    // Simulator & Profil Risiko components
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

        setTitle("FinSim — Personal Finance & Investment Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_CANVAS);
        setLayout(new BorderLayout());

        add(buatSidebar(), BorderLayout.WEST);
        add(buatWorkspaceUtama(), BorderLayout.CENTER);

        selectPage(0);
        refreshSemuaTampilan();
    }

    public void selectPage(int index) {
        if (index < 0 || index >= PAGE_KEYS.length) {
            return;
        }
        activePageIndex = index;
        contentCards.show(contentContainer, PAGE_KEYS[index]);
        lblPageTitle.setText(PAGE_TITLES[index]);
        lblPageSubtitle.setText(PAGE_SUBTITLES[index]);
        for (int i = 0; i < navButtons.size(); i++) {
            navButtons.get(i).setActive(i == index);
        }
    }

    // ==================== SIDEBAR ====================

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(232, 0));
        sidebar.setBorder(new EmptyBorder(20, 14, 18, 14));

        // Brand Header
        JPanel brand = new JPanel(new BorderLayout(10, 0));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(0, 6, 22, 6));

        JPanel logoMark = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(EMERALD);
                g2.fillRoundRect(0, 2, 34, 34, 10, 10);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(9, 25, 15, 18);
                g2.drawLine(15, 18, 20, 21);
                g2.drawLine(20, 21, 26, 11);
                g2.fillOval(24, 9, 4, 4);
            }
        };
        logoMark.setOpaque(false);
        logoMark.setPreferredSize(new Dimension(36, 38));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel lblBrand = new JLabel("FinSim");
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setFont(new Font(FONT_NAME, Font.BOLD, 19));
        JLabel lblTag = new JLabel("Finance & Investment");
        lblTag.setForeground(new Color(148, 163, 184));
        lblTag.setFont(new Font(FONT_NAME, Font.PLAIN, 11));
        brandText.add(lblBrand);
        brandText.add(lblTag);

        brand.add(logoMark, BorderLayout.WEST);
        brand.add(brandText, BorderLayout.CENTER);

        // Navigation Items
        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));

        JLabel lblMenu = new JLabel("MENU UTAMA");
        lblMenu.setForeground(new Color(100, 116, 139));
        lblMenu.setFont(new Font(FONT_NAME, Font.BOLD, 10));
        lblMenu.setBorder(new EmptyBorder(0, 10, 8, 0));
        lblMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        navList.add(lblMenu);

        String[] navLabels = {
                "Dashboard", "Transaksi", "Target Tabungan", "Portofolio", "Simulator & Risiko"
        };
        for (int i = 0; i < navLabels.length; i++) {
            final int idx = i;
            SidebarNavButton btn = new SidebarNavButton(navLabels[i], i);
            btn.addActionListener(e -> selectPage(idx));
            navButtons.add(btn);
            navList.add(btn);
            navList.add(Box.createVerticalStrut(4));
        }
        navList.add(Box.createVerticalGlue());

        // Bottom User Card + Actions
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        JPanel userBox = new JPanel();
        userBox.setBackground(BG_SIDEBAR_ACTIVE);
        userBox.setLayout(new BoxLayout(userBox, BoxLayout.Y_AXIS));
        userBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                new EmptyBorder(10, 12, 10, 12)));
        userBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        userBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblSidebarNama = new JLabel("Fakhri Dinal");
        lblSidebarNama.setForeground(Color.WHITE);
        lblSidebarNama.setFont(new Font(FONT_NAME, Font.BOLD, 13));

        lblSidebarProfil = new JLabel("Profil: MODERAT");
        lblSidebarProfil.setForeground(new Color(52, 211, 153));
        lblSidebarProfil.setFont(new Font(FONT_NAME, Font.BOLD, 11));

        userBox.add(lblSidebarNama);
        userBox.add(Box.createVerticalStrut(3));
        userBox.add(lblSidebarProfil);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton btnSimpan = new RoundedButton("Simpan", PRIMARY);
        btnSimpan.addActionListener(e -> simpanDataDenganNotif());
        RoundedButton btnReset = new RoundedButton("Reset", new Color(51, 65, 85));
        btnReset.addActionListener(e -> resetDataContoh());

        btnRow.add(btnSimpan);
        btnRow.add(btnReset);

        bottom.add(userBox);
        bottom.add(Box.createVerticalStrut(10));
        bottom.add(btnRow);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navList, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    // ==================== MAIN WORKSPACE ====================

    private JPanel buatWorkspaceUtama() {
        JPanel workspace = new JPanel(new BorderLayout(0, 14));
        workspace.setBackground(BG_CANVAS);
        workspace.setBorder(new EmptyBorder(18, 22, 18, 22));

        // Top Bar + KPI Strip
        JPanel headerBlock = new JPanel(new BorderLayout(0, 14));
        headerBlock.setOpaque(false);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        lblPageTitle = new JLabel();
        lblPageTitle.setFont(new Font(FONT_NAME, Font.BOLD, 21));
        lblPageTitle.setForeground(TEXT_DARK);
        lblPageSubtitle = new JLabel();
        lblPageSubtitle.setFont(new Font(FONT_NAME, Font.PLAIN, 12));
        lblPageSubtitle.setForeground(TEXT_MUTED);
        titleGroup.add(lblPageTitle);
        titleGroup.add(Box.createVerticalStrut(2));
        titleGroup.add(lblPageSubtitle);

        JLabel lblTanggal = new JLabel(LocalDate.now().format(TGL_HEADER));
        lblTanggal.setFont(new Font(FONT_NAME, Font.BOLD, 12));
        lblTanggal.setForeground(TEXT_MUTED);
        lblTanggal.setVerticalAlignment(SwingConstants.TOP);

        topRow.add(titleGroup, BorderLayout.WEST);
        topRow.add(lblTanggal, BorderLayout.EAST);

        headerBlock.add(topRow, BorderLayout.NORTH);
        headerBlock.add(buatPanelKpi(), BorderLayout.CENTER);

        contentCards = new CardLayout();
        contentContainer = new JPanel(contentCards);
        contentContainer.setOpaque(false);
        contentContainer.add(buatPageDashboard(), PAGE_KEYS[0]);
        contentContainer.add(buatPageTransaksi(), PAGE_KEYS[1]);
        contentContainer.add(buatPageTabungan(), PAGE_KEYS[2]);
        contentContainer.add(buatPagePortofolio(), PAGE_KEYS[3]);
        contentContainer.add(buatPageSimulator(), PAGE_KEYS[4]);

        workspace.add(headerBlock, BorderLayout.NORTH);
        workspace.add(contentContainer, BorderLayout.CENTER);
        return workspace;
    }

    private JPanel buatPanelKpi() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 0));
        grid.setOpaque(false);

        lblKpiSaldo = new JLabel();
        lblKpiTabungan = new JLabel();
        lblKpiInvestasi = new JLabel();
        lblKpiInvestasiSub = new JLabel();
        lblKpiNetWorth = new JLabel();

        grid.add(buatKartuKpi("Saldo Utama", lblKpiSaldo, "Siap dibelanjakan / dialokasikan", PRIMARY));
        grid.add(buatKartuKpi("Total Tabungan", lblKpiTabungan, "Akumulasi seluruh target", TEAL));
        grid.add(buatKartuKpiDinamis("Portofolio Investasi", lblKpiInvestasi, lblKpiInvestasiSub, EMERALD));
        grid.add(buatKartuKpi("Total Kekayaan Bersih", lblKpiNetWorth, "Saldo + Tabungan + Investasi", VIOLET));
        return grid;
    }

    private JPanel buatKartuKpi(String judul, JLabel valLbl, String subText, Color accent) {
        JLabel subLbl = new JLabel(subText);
        return buatKartuKpiDinamis(judul, valLbl, subLbl, accent);
    }

    private JPanel buatKartuKpiDinamis(String judul, JLabel valLbl, JLabel subLbl, Color accent) {
        RoundedPanel card = new RoundedPanel(14, BG_CARD, BORDER_SOFT);
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        top.setOpaque(false);
        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillOval(0, 3, 9, 9);
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(10, 14));

        JLabel title = new JLabel(judul);
        title.setForeground(TEXT_MUTED);
        title.setFont(new Font(FONT_NAME, Font.BOLD, 12));
        top.add(dot);
        top.add(title);

        valLbl.setForeground(TEXT_DARK);
        valLbl.setFont(new Font(FONT_NAME, Font.BOLD, 19));

        subLbl.setForeground(TEXT_MUTED);
        subLbl.setFont(new Font(FONT_NAME, Font.PLAIN, 11));

        card.add(top, BorderLayout.NORTH);
        card.add(valLbl, BorderLayout.CENTER);
        card.add(subLbl, BorderLayout.SOUTH);
        return card;
    }

    // ==================== PAGE 1: DASHBOARD ====================

    private JPanel buatPageDashboard() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);

        JPanel cardGrafik = buatSectionCard("Komposisi Portofolio & Arus Kas");
        donutPanel = new DonutKomposisiPanel();
        cardGrafik.add(donutPanel, BorderLayout.CENTER);

        JPanel cardRek = buatSectionCard("Analisis & Rekomendasi Keuangan");
        panelRekomendasiList = new JPanel();
        panelRekomendasiList.setBackground(BG_CARD);
        panelRekomendasiList.setLayout(new BoxLayout(panelRekomendasiList, BoxLayout.Y_AXIS));
        panelRekomendasiList.setBorder(new EmptyBorder(4, 2, 4, 4));
        JScrollPane scrollRek = new JScrollPane(panelRekomendasiList);
        scrollRek.setBorder(null);
        scrollRek.getViewport().setBackground(BG_CARD);
        cardRek.add(scrollRek, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, cardGrafik, cardRek);
        split.setResizeWeight(0.54);
        split.setDividerSize(10);
        split.setBorder(null);
        split.setOpaque(false);

        JPanel cardProfil = buatSectionCard("Data Pemilik Akun");
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        row.setOpaque(false);
        txtProfilNama = buatInputField(16);
        txtProfilUsia = buatInputField(4);
        txtProfilPenghasilan = buatInputField(11);
        RoundedButton btnUpdate = new RoundedButton("Simpan Profil", PRIMARY);
        btnUpdate.addActionListener(e -> perbaruiProfilDasar());

        row.add(buatFormLabel("Nama:"));
        row.add(txtProfilNama);
        row.add(buatFormLabel("Usia:"));
        row.add(txtProfilUsia);
        row.add(buatFormLabel("Penghasilan / Bulan (Rp):"));
        row.add(txtProfilPenghasilan);
        row.add(btnUpdate);
        cardProfil.add(row, BorderLayout.CENTER);

        panel.add(split, BorderLayout.CENTER);
        panel.add(cardProfil, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== PAGE 2: TRANSAKSI ====================

    private JPanel buatPageTransaksi() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setOpaque(false);

        JPanel formCard = buatSectionCard("Catat Transaksi");
        formCard.setPreferredSize(new Dimension(320, 0));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = buatGbc();

        cmbJenisTx = new JComboBox<>(new String[]{"Pemasukan", "Pengeluaran"});
        cmbKategoriTx = new JComboBox<>(new String[]{
                "Gaji / Uang Saku", "Freelance", "Bonus",
                "Kost & Makan", "Transportasi & Kuota", "Tagihan", "Hiburan", "Lainnya"});
        cmbKategoriTx.setEditable(true);
        txtDeskripsiTx = buatInputField(0);
        txtNominalTx = buatInputField(0);
        txtDetailTx = buatInputField(0);
        txtDetailTx.setText("Transfer / QRIS");
        chkKebutuhanPokok = new JCheckBox("Kebutuhan pokok", true);
        chkKebutuhanPokok.setOpaque(false);
        chkKebutuhanPokok.setFont(new Font(FONT_NAME, Font.PLAIN, 12));
        chkKebutuhanPokok.setEnabled(false);

        cmbJenisTx.addActionListener(e ->
                chkKebutuhanPokok.setEnabled("Pengeluaran".equals(cmbJenisTx.getSelectedItem())));

        tambahBarisForm(grid, gbc, 0, "Jenis", cmbJenisTx);
        tambahBarisForm(grid, gbc, 1, "Kategori", cmbKategoriTx);
        tambahBarisForm(grid, gbc, 2, "Deskripsi", txtDeskripsiTx);
        tambahBarisForm(grid, gbc, 3, "Nominal (Rp)", txtNominalTx);
        tambahBarisForm(grid, gbc, 4, "Sumber / Metode", txtDetailTx);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        grid.add(chkKebutuhanPokok, gbc);

        RoundedButton btnSimpanTx = new RoundedButton("Catat Transaksi", PRIMARY);
        btnSimpanTx.addActionListener(e -> prosesTambahTransaksi());
        gbc.gridy = 6;
        gbc.insets = new Insets(12, 4, 4, 4);
        grid.add(btnSimpanTx, gbc);

        gbc.gridy = 7;
        gbc.weighty = 1.0;
        grid.add(Box.createVerticalGlue(), gbc);
        formCard.add(grid, BorderLayout.CENTER);

        // Tabel kanan
        JPanel tableCard = buatSectionCard("Riwayat Transaksi");
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(0, 0, 8, 0));

        JPanel leftTools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTools.setOpaque(false);
        cmbFilterTx = new JComboBox<>(new String[]{"Semua", "PEMASUKAN", "PENGELUARAN"});
        cmbFilterTx.addActionListener(e -> refreshTabelTransaksi());
        txtCariTx = buatInputField(14);
        txtCariTx.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshTabelTransaksi(); }
            public void removeUpdate(DocumentEvent e) { refreshTabelTransaksi(); }
            public void changedUpdate(DocumentEvent e) { refreshTabelTransaksi(); }
        });
        leftTools.add(buatFormLabel("Filter:"));
        leftTools.add(cmbFilterTx);
        leftTools.add(buatFormLabel("Cari:"));
        leftTools.add(txtCariTx);

        lblRingkasanArusKas = new JLabel();
        lblRingkasanArusKas.setFont(new Font(FONT_NAME, Font.BOLD, 12));
        lblRingkasanArusKas.setForeground(TEXT_DARK);
        lblRingkasanArusKas.setHorizontalAlignment(SwingConstants.RIGHT);
        lblRingkasanArusKas.setBorder(new EmptyBorder(6, 0, 0, 2));

        topBar.add(leftTools, BorderLayout.WEST);

        modelTabelTx = new DefaultTableModel(
                new String[]{"ID", "Tanggal", "Jenis", "Kategori", "Deskripsi", "Nominal", "Detail"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabelTx = new JTable(modelTabelTx);
        styleTable(tabelTx);
        setLebarKolom(tabelTx, 66, 78, 92, 118, 150, 96, 115);
        tabelTx.getColumnModel().getColumn(2).setCellRenderer(new JenisTransaksiRenderer());
        tabelTx.getColumnModel().getColumn(5).setCellRenderer(new RightAlignRenderer());

        tableCard.add(topBar, BorderLayout.NORTH);
        tableCard.add(wrapScroll(tabelTx), BorderLayout.CENTER);
        tableCard.add(lblRingkasanArusKas, BorderLayout.SOUTH);

        panel.add(formCard, BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    // ==================== PAGE 3: TABUNGAN ====================

    private JPanel buatPageTabungan() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setOpaque(false);

        JPanel leftStack = new JPanel();
        leftStack.setOpaque(false);
        leftStack.setPreferredSize(new Dimension(320, 0));
        leftStack.setLayout(new BoxLayout(leftStack, BoxLayout.Y_AXIS));

        JPanel cardBaru = buatSectionCard("Buat Target Baru");
        JPanel g1 = new JPanel(new GridBagLayout());
        g1.setOpaque(false);
        GridBagConstraints gbc1 = buatGbc();
        txtNamaTarget = buatInputField(0);
        txtNominalTarget = buatInputField(0);
        txtTenggatBulan = buatInputField(0);
        txtTenggatBulan.setText("6");
        RoundedButton btnBuat = new RoundedButton("Tambah Target", PRIMARY);
        btnBuat.addActionListener(e -> prosesBuatTargetTabungan());

        tambahBarisForm(g1, gbc1, 0, "Nama Target", txtNamaTarget);
        tambahBarisForm(g1, gbc1, 1, "Target (Rp)", txtNominalTarget);
        tambahBarisForm(g1, gbc1, 2, "Tenggat (Bln)", txtTenggatBulan);
        gbc1.gridx = 0;
        gbc1.gridy = 3;
        gbc1.gridwidth = 2;
        gbc1.insets = new Insets(10, 4, 4, 4);
        g1.add(btnBuat, gbc1);
        cardBaru.add(g1, BorderLayout.CENTER);

        JPanel cardSetor = buatSectionCard("Alokasi Saldo ke Tabungan");
        JPanel g2 = new JPanel(new GridBagLayout());
        g2.setOpaque(false);
        GridBagConstraints gbc2 = buatGbc();
        cmbPilihTarget = new JComboBox<>();
        txtNominalAlokasi = buatInputField(0);
        RoundedButton btnSetor = new RoundedButton("Setor Dana", EMERALD);
        btnSetor.addActionListener(e -> prosesAlokasiTabungan());

        tambahBarisForm(g2, gbc2, 0, "Target", cmbPilihTarget);
        tambahBarisForm(g2, gbc2, 1, "Nominal (Rp)", txtNominalAlokasi);
        gbc2.gridx = 0;
        gbc2.gridy = 2;
        gbc2.gridwidth = 2;
        gbc2.insets = new Insets(10, 4, 4, 4);
        g2.add(btnSetor, gbc2);
        cardSetor.add(g2, BorderLayout.CENTER);

        leftStack.add(cardBaru);
        leftStack.add(Box.createVerticalStrut(14));
        leftStack.add(cardSetor);
        leftStack.add(Box.createVerticalGlue());

        JPanel tableCard = buatSectionCard("Progres Target Tabungan");
        modelTabelTabungan = new DefaultTableModel(
                new String[]{"ID", "Nama Target", "Terkumpul", "Target Nominal", "Progres", "Tenggat", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabel = new JTable(modelTabelTabungan);
        styleTable(tabel);
        setLebarKolom(tabel, 62, 155, 102, 108, 110, 84, 80);
        tabel.getColumnModel().getColumn(2).setCellRenderer(new RightAlignRenderer());
        tabel.getColumnModel().getColumn(3).setCellRenderer(new RightAlignRenderer());
        tabel.getColumnModel().getColumn(4).setCellRenderer(new SmoothProgressRenderer());
        tabel.getColumnModel().getColumn(6).setCellRenderer(new StatusTabunganRenderer());

        tableCard.add(wrapScroll(tabel), BorderLayout.CENTER);

        panel.add(leftStack, BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    // ==================== PAGE 4: PORTOFOLIO ====================

    private JPanel buatPagePortofolio() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setOpaque(false);

        JPanel formCard = buatSectionCard("Beli Aset Investasi");
        formCard.setPreferredSize(new Dimension(330, 0));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = buatGbc();

        cmbJenisAset = new JComboBox<>(new String[]{"Deposito", "Reksa Dana", "Saham"});
        txtNamaAset = buatInputField(0);
        txtModalAset = buatInputField(0);

        cardParamAset = new CardLayout();
        panelParamAset = new JPanel(cardParamAset);
        panelParamAset.setOpaque(false);

        JPanel pDepo = new JPanel(new GridBagLayout());
        pDepo.setOpaque(false);
        GridBagConstraints gd = buatGbc();
        txtDepoBunga = buatInputField(0);
        txtDepoBunga.setText("5.25");
        txtDepoTenor = buatInputField(0);
        txtDepoTenor.setText("12");
        tambahBarisForm(pDepo, gd, 0, "Bunga (%/thn)", txtDepoBunga);
        tambahBarisForm(pDepo, gd, 1, "Tenor (bulan)", txtDepoTenor);

        JPanel pRd = new JPanel(new GridBagLayout());
        pRd.setOpaque(false);
        GridBagConstraints gr = buatGbc();
        cmbRdJenis = new JComboBox<>(new String[]{"Pasar Uang", "Pendapatan Tetap", "Campuran"});
        txtRdReturn = buatInputField(0);
        txtRdReturn.setText("8.2");
        tambahBarisForm(pRd, gr, 0, "Kategori RD", cmbRdJenis);
        tambahBarisForm(pRd, gr, 1, "Base Return (%)", txtRdReturn);

        JPanel pSaham = new JPanel(new GridBagLayout());
        pSaham.setOpaque(false);
        GridBagConstraints gs = buatGbc();
        txtSahamTicker = buatInputField(0);
        txtSahamTicker.setText("BBCA");
        txtSahamBeta = buatInputField(0);
        txtSahamBeta.setText("1.15");
        tambahBarisForm(pSaham, gs, 0, "Kode Ticker", txtSahamTicker);
        tambahBarisForm(pSaham, gs, 1, "Beta Saham", txtSahamBeta);

        panelParamAset.add(pDepo, "Deposito");
        panelParamAset.add(pRd, "Reksa Dana");
        panelParamAset.add(pSaham, "Saham");

        cmbJenisAset.addActionListener(e ->
                cardParamAset.show(panelParamAset, (String) cmbJenisAset.getSelectedItem()));

        tambahBarisForm(grid, gbc, 0, "Instrumen", cmbJenisAset);
        tambahBarisForm(grid, gbc, 1, "Nama Aset", txtNamaAset);
        tambahBarisForm(grid, gbc, 2, "Modal (Rp)", txtModalAset);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        grid.add(panelParamAset, gbc);

        RoundedButton btnBeli = new RoundedButton("Beli Aset (Potong Saldo)", PRIMARY);
        btnBeli.addActionListener(e -> prosesBeliAset());
        gbc.gridy = 4;
        gbc.insets = new Insets(12, 4, 4, 4);
        grid.add(btnBeli, gbc);

        gbc.gridy = 5;
        gbc.weighty = 1.0;
        grid.add(Box.createVerticalGlue(), gbc);
        formCard.add(grid, BorderLayout.CENTER);

        JPanel tableCard = buatSectionCard("Kepemilikan Aset Investasi");
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(0, 0, 8, 0));

        lblRingkasanPortofolio = new JLabel();
        lblRingkasanPortofolio.setFont(new Font(FONT_NAME, Font.BOLD, 12));
        lblRingkasanPortofolio.setForeground(TEXT_DARK);

        RoundedButton btnCairkan = new RoundedButton("Cairkan Aset Terpilih", AMBER);
        btnCairkan.addActionListener(e -> prosesCairkanAset());

        topBar.add(lblRingkasanPortofolio, BorderLayout.WEST);
        topBar.add(btnCairkan, BorderLayout.EAST);

        modelTabelAset = new DefaultTableModel(
                new String[]{"ID", "Jenis", "Nama Aset", "Parameter", "Modal Awal", "Nilai Kini", "Untung / Rugi", "Risiko"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelAset = new JTable(modelTabelAset);
        styleTable(tabelAset);
        tabelAset.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setLebarKolom(tabelAset, 56, 76, 148, 130, 92, 92, 108, 66);
        tabelAset.getColumnModel().getColumn(4).setCellRenderer(new RightAlignRenderer());
        tabelAset.getColumnModel().getColumn(5).setCellRenderer(new RightAlignRenderer());
        tabelAset.getColumnModel().getColumn(6).setCellRenderer(new ProfitLossRenderer());

        tableCard.add(topBar, BorderLayout.NORTH);
        tableCard.add(wrapScroll(tabelAset), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    // ==================== PAGE 5: SIMULATOR & PROFIL RISIKO ====================

    private JPanel buatPageSimulator() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);

        JPanel topGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        topGrid.setOpaque(false);

        // Kuesioner Profil Risiko
        JPanel cardProfil = buatSectionCard("Kuesioner Profil Risiko");
        JPanel gp = new JPanel(new GridBagLayout());
        gp.setOpaque(false);
        GridBagConstraints gbp = buatGbc();

        cmbQHorison = new JComboBox<>(new String[]{
                "1 - Jangka Pendek (< 1 tahun)",
                "2 - Jangka Menengah (1 - 3 tahun)",
                "3 - Jangka Panjang (> 3 tahun)"});
        cmbQToleransi = new JComboBox<>(new String[]{
                "1 - Utamakan aman, hindari penurunan",
                "2 - Siap fluktuasi wajar (< 15%)",
                "3 - Siap risiko tinggi demi return besar"});
        cmbQTujuan = new JComboBox<>(new String[]{
                "1 - Perlindungan dana / likuiditas",
                "2 - Pertumbuhan aset seimbang",
                "3 - Pertumbuhan modal agresif"});
        cmbQHorison.setSelectedIndex(1);
        cmbQToleransi.setSelectedIndex(1);
        cmbQTujuan.setSelectedIndex(1);

        lblProfilAktif = new JLabel();
        lblProfilAktif.setFont(new Font(FONT_NAME, Font.BOLD, 12));
        lblProfilAktif.setForeground(PRIMARY);

        RoundedButton btnProfil = new RoundedButton("Hitung & Terapkan Profil Risiko", PRIMARY);
        btnProfil.addActionListener(e -> prosesEvaluasiProfil());

        tambahBarisForm(gp, gbp, 0, "Horison Waktu", cmbQHorison);
        tambahBarisForm(gp, gbp, 1, "Toleransi Turun", cmbQToleransi);
        tambahBarisForm(gp, gbp, 2, "Tujuan Utama", cmbQTujuan);
        gbp.gridx = 0;
        gbp.gridy = 3;
        gbp.gridwidth = 2;
        gp.add(lblProfilAktif, gbp);
        gbp.gridy = 4;
        gp.add(btnProfil, gbp);
        cardProfil.add(gp, BorderLayout.CENTER);

        // Simulator Skenario
        JPanel cardSim = buatSectionCard("Pengaturan Simulasi Skenario Pasar");
        JPanel gs = new JPanel(new GridBagLayout());
        gs.setOpaque(false);
        GridBagConstraints gbs = buatGbc();

        List<String> opsi = new ArrayList<>();
        for (SkenarioPasar sk : SkenarioPasar.values()) {
            opsi.add(sk.getLabel());
        }
        opsi.add("Custom Persentase Pasar (%)");

        cmbSkenarioSim = new JComboBox<>(opsi.toArray(new String[0]));
        txtCustomPersen = buatInputField(0);
        txtCustomPersen.setText("15");
        txtCustomPersen.setEnabled(false);
        cmbSkenarioSim.addActionListener(e ->
                txtCustomPersen.setEnabled(cmbSkenarioSim.getSelectedIndex() == SkenarioPasar.values().length));

        txtDurasiSim = buatInputField(0);
        txtDurasiSim.setText("12");
        chkTerapkanSim = new JCheckBox("Terapkan proyeksi ke nilai portofolio saat ini");
        chkTerapkanSim.setOpaque(false);
        chkTerapkanSim.setFont(new Font(FONT_NAME, Font.PLAIN, 12));

        RoundedButton btnSim = new RoundedButton("Jalankan Simulasi", EMERALD);
        btnSim.addActionListener(e -> prosesSimulasi());

        tambahBarisForm(gs, gbs, 0, "Skenario", cmbSkenarioSim);
        tambahBarisForm(gs, gbs, 1, "Custom (%)", txtCustomPersen);
        tambahBarisForm(gs, gbs, 2, "Durasi (Bulan)", txtDurasiSim);
        gbs.gridx = 0;
        gbs.gridy = 3;
        gbs.gridwidth = 2;
        gs.add(chkTerapkanSim, gbs);
        gbs.gridy = 4;
        gs.add(btnSim, gbs);
        cardSim.add(gs, BorderLayout.CENTER);

        topGrid.add(cardProfil);
        topGrid.add(cardSim);

        // Hasil Simulasi
        JPanel cardHasil = buatSectionCard("Hasil Proyeksi Perubahan Nilai Aset");
        lblRingkasanSim = new JLabel("Pilih skenario pasar lalu tekan 'Jalankan Simulasi' untuk melihat perbandingan.");
        lblRingkasanSim.setFont(new Font(FONT_NAME, Font.BOLD, 12));
        lblRingkasanSim.setForeground(TEXT_MUTED);
        lblRingkasanSim.setBorder(new EmptyBorder(0, 0, 8, 0));

        modelTabelSim = new DefaultTableModel(
                new String[]{"Nama Aset", "Jenis", "Risiko", "Nilai Awal", "Nilai Proyeksi", "Selisih", "Perubahan"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabelSim = new JTable(modelTabelSim);
        styleTable(tabelSim);
        setLebarKolom(tabelSim, 145, 76, 66, 92, 96, 92, 74);
        tabelSim.getColumnModel().getColumn(3).setCellRenderer(new RightAlignRenderer());
        tabelSim.getColumnModel().getColumn(4).setCellRenderer(new RightAlignRenderer());
        tabelSim.getColumnModel().getColumn(5).setCellRenderer(new ProfitLossRenderer());
        tabelSim.getColumnModel().getColumn(6).setCellRenderer(new ProfitLossRenderer());

        grafikSimulasiPanel = new GrafikSimulasiPanel();
        grafikSimulasiPanel.setPreferredSize(new Dimension(330, 210));
        grafikSimulasiPanel.setMinimumSize(new Dimension(290, 180));

        JScrollPane spSim = wrapScroll(tabelSim);
        spSim.setPreferredSize(new Dimension(620, 210));
        JSplitPane splitHasil = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, spSim, grafikSimulasiPanel);
        splitHasil.setResizeWeight(0.65);
        splitHasil.setDividerLocation(630);
        splitHasil.setDividerSize(10);
        splitHasil.setBorder(null);
        splitHasil.setOpaque(false);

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
            JOptionPane.showMessageDialog(this, "Profil akun berhasil diperbarui.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            tampilkanError("Usia dan penghasilan harus berupa angka.");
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
            String nextId = String.format("TX-%03d", pengguna.getDompet().getDaftarTransaksi().size() + 1);

            Transaksi tx = "Pemasukan".equals(jenis)
                    ? new Pemasukan(nextId, LocalDate.now(), kategori, deskripsi, nominal, detail)
                    : new Pengeluaran(nextId, LocalDate.now(), kategori, deskripsi, nominal, detail,
                            chkKebutuhanPokok.isSelected());

            pengguna.getDompet().tambahTransaksi(tx);
            simpanOtomatis();
            txtDeskripsiTx.setText("");
            txtNominalTx.setText("");
            refreshSemuaTampilan();
            JOptionPane.showMessageDialog(this, jenis + " sebesar " + formatRupiah(nominal) + " tercatat.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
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
            String nextId = String.format("TG-%03d", pengguna.getDompet().getDaftarTabungan().size() + 1);
            TargetTabungan tt = new TargetTabungan(nextId, nama, target, LocalDate.now().plusMonths(bulan));
            pengguna.getDompet().tambahTargetTabungan(tt);
            simpanOtomatis();
            txtNamaTarget.setText("");
            txtNominalTarget.setText("");
            refreshSemuaTampilan();
            JOptionPane.showMessageDialog(this, "Target '" + tt.getNamaTarget() + "' berhasil ditambahkan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            tampilkanError("Tenggat bulan harus berupa angka bulat.");
        } catch (KeuanganException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void prosesAlokasiTabungan() {
        TargetTabungan target = (TargetTabungan) cmbPilihTarget.getSelectedItem();
        if (target == null) {
            tampilkanError("Pilih target tabungan terlebih dahulu.");
            return;
        }
        try {
            double nominal = parseNominal(txtNominalAlokasi.getText());
            pengguna.getDompet().alokasiKeTabungan(target.getIdTarget(), nominal);
            simpanOtomatis();
            txtNominalAlokasi.setText("");
            refreshSemuaTampilan();
            JOptionPane.showMessageDialog(this,
                    formatRupiah(nominal) + " dialokasikan ke '" + target.getNamaTarget() + "'.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (KeuanganException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void prosesBeliAset() {
        try {
            String jenis = (String) cmbJenisAset.getSelectedItem();
            String nama = txtNamaAset.getText();
            double modal = parseNominal(txtModalAset.getText());
            String nextId = String.format("AS-%03d", pengguna.getPortofolio().getDaftarAset().size() + 1);

            AsetInvestasi aset;
            if ("Deposito".equals(jenis)) {
                double bunga = parseAngka(txtDepoBunga.getText()) / 100.0;
                int tenor = Integer.parseInt(txtDepoTenor.getText().trim());
                aset = new Deposito(nextId, nama, modal, LocalDate.now(), bunga, tenor);
            } else if ("Reksa Dana".equals(jenis)) {
                String jenisRd = (String) cmbRdJenis.getSelectedItem();
                double ret = parseAngka(txtRdReturn.getText()) / 100.0;
                aset = new ReksaDana(nextId, nama, modal, LocalDate.now(), jenisRd, ret);
            } else {
                String ticker = txtSahamTicker.getText();
                double beta = parseAngka(txtSahamBeta.getText());
                aset = new Saham(nextId, nama, modal, LocalDate.now(), ticker, beta);
            }

            pengguna.beliAsetInvestasi(aset);
            simpanOtomatis();
            txtNamaAset.setText("");
            txtModalAset.setText("");
            refreshSemuaTampilan();
            JOptionPane.showMessageDialog(this, "Aset '" + aset.getNamaAset() + "' ditambahkan ke portofolio.",
                    "Investasi Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            tampilkanError("Periksa kembali format angka parameter aset.");
        } catch (KeuanganException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void prosesCairkanAset() {
        int row = tabelAset.getSelectedRow();
        if (row < 0) {
            tampilkanError("Pilih baris aset pada tabel yang ingin dicairkan.");
            return;
        }
        String idAset = String.valueOf(modelTabelAset.getValueAt(row, 0));
        String namaAset = String.valueOf(modelTabelAset.getValueAt(row, 2));
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cairkan aset '" + namaAset + "' ke saldo utama?",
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
                    "Aset berhasil dicairkan! Dana masuk saldo: " + formatRupiah(hasil),
                    "Pencairan Berhasil", JOptionPane.INFORMATION_MESSAGE);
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
                "Profil Risiko ditetapkan menjadi: " + hasil.toString(),
                "Profil Risiko Diperbarui", JOptionPane.INFORMATION_MESSAGE);
    }

    public void prosesSimulasi() {
        if (pengguna.getPortofolio().getDaftarAset().isEmpty()) {
            tampilkanError("Belum ada aset investasi di portofolio.");
            return;
        }
        try {
            int bulan = Integer.parseInt(txtDurasiSim.getText().trim());
            boolean terapkan = chkTerapkanSim.isSelected();
            int idx = cmbSkenarioSim.getSelectedIndex();
            SkenarioPasar[] skenarios = SkenarioPasar.values();

            List<HasilProyeksiAset> hasil;
            String judul;
            if (idx < skenarios.length) {
                SkenarioPasar sk = skenarios[idx];
                judul = sk.getLabel();
                hasil = simulator.jalankanSimulasi(pengguna.getPortofolio(), sk, bulan, terapkan);
            } else {
                double persen = parseAngka(txtCustomPersen.getText());
                judul = String.format("Custom %+.1f%%", persen);
                hasil = simulator.jalankanSimulasiCustom(pengguna.getPortofolio(), persen, bulan, terapkan);
            }

            if (terapkan) {
                simpanOtomatis();
                refreshSemuaTampilan();
            }
            tampilkanHasilSimulasi(hasil, judul, bulan, terapkan);
        } catch (NumberFormatException ex) {
            tampilkanError("Durasi bulan dan persentase custom harus berupa angka valid.");
        } catch (KeuanganException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void tampilkanHasilSimulasi(
            List<HasilProyeksiAset> hasilList, String judul, int bulan, boolean diterapkan) {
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
        double selisih = totalSesudah - totalSebelum;
        double persen = (totalSebelum > 0) ? (selisih / totalSebelum) * 100.0 : 0.0;
        lblRingkasanSim.setForeground(selisih >= 0 ? EMERALD : CRIMSON);
        lblRingkasanSim.setText(String.format(
                "%s (%d bln)%s  |  Awal: %s -> Proyeksi: %s  (%s / %+.2f%%)",
                judul, bulan, diterapkan ? " [Diterapkan]" : " [Simulasi]",
                formatRupiah(totalSebelum), formatRupiah(totalSesudah),
                formatSelisihRupiah(selisih), persen));
        grafikSimulasiPanel.setData(hasilList);
    }

    // ==================== REFRESH DATA ====================

    public void refreshSemuaTampilan() {
        DompetKeuangan dompet = pengguna.getDompet();
        PortofolioInvestasi port = pengguna.getPortofolio();

        lblSidebarNama.setText(pengguna.getNama());
        lblSidebarProfil.setText("Profil: " + pengguna.getProfilRisiko().name());

        lblKpiSaldo.setText(formatRupiah(dompet.getSaldoUtama()));
        lblKpiTabungan.setText(formatRupiah(dompet.getTotalTabungan()));
        lblKpiInvestasi.setText(formatRupiah(port.getTotalNilaiSekarang()));

        double pl = port.getTotalProfitLoss();
        double plPct = (port.getTotalModal() > 0) ? (pl / port.getTotalModal()) * 100.0 : 0.0;
        lblKpiInvestasiSub.setText(String.format("Imbal hasil: %s (%+.1f%%)", formatSelisihRupiah(pl), plPct));
        lblKpiInvestasiSub.setForeground(pl >= 0 ? EMERALD : CRIMSON);

        lblKpiNetWorth.setText(formatRupiah(pengguna.getTotalKekayaanBersih()));

        txtProfilNama.setText(pengguna.getNama());
        txtProfilUsia.setText(String.valueOf(pengguna.getUsia()));
        txtProfilPenghasilan.setText(String.format(Locale.US, "%.0f", pengguna.getPenghasilanBulanan()));

        donutPanel.setData(pengguna);
        refreshKartuRekomendasi();
        refreshTabelTransaksi();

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
                "Modal: %s   |   Nilai Kini: %s   |   Profit/Loss: %s",
                formatRupiah(port.getTotalModal()),
                formatRupiah(port.getTotalNilaiSekarang()),
                formatSelisihRupiah(port.getTotalProfitLoss())));

        lblProfilAktif.setText("Profil Aktif: " + pengguna.getProfilRisiko().toString());
    }

    private void refreshKartuRekomendasi() {
        panelRekomendasiList.removeAll();
        for (RekomendasiItem item : penasihat.buatRekomendasiDetail(pengguna)) {
            Color accent;
            Color bg;
            switch (item.getLevel()) {
                case SEHAT:
                    accent = EMERALD;
                    bg = new Color(236, 253, 245);
                    break;
                case PERHATIAN:
                    accent = AMBER;
                    bg = new Color(255, 251, 235);
                    break;
                case PERINGATAN:
                    accent = CRIMSON;
                    bg = new Color(254, 242, 242);
                    break;
                default:
                    accent = PRIMARY;
                    bg = new Color(239, 246, 255);
            }

            JPanel card = new JPanel(new BorderLayout(0, 3));
            card.setBackground(bg);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                    new EmptyBorder(8, 12, 8, 12)));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblJdl = new JLabel(item.getJudul());
            lblJdl.setFont(new Font(FONT_NAME, Font.BOLD, 12));
            lblJdl.setForeground(accent.darker());

            JLabel lblIsi = new JLabel("<html><body style='width:340px;'>" + item.getIsi() + "</body></html>");
            lblIsi.setFont(new Font(FONT_NAME, Font.PLAIN, 11));
            lblIsi.setForeground(TEXT_DARK);

            card.add(lblJdl, BorderLayout.NORTH);
            card.add(lblIsi, BorderLayout.CENTER);

            panelRekomendasiList.add(card);
            panelRekomendasiList.add(Box.createVerticalStrut(8));
        }
        panelRekomendasiList.add(Box.createVerticalGlue());
        panelRekomendasiList.revalidate();
        panelRekomendasiList.repaint();
    }

    private void refreshTabelTransaksi() {
        modelTabelTx.setRowCount(0);
        String filter = (String) cmbFilterTx.getSelectedItem();
        String query = (txtCariTx != null) ? txtCariTx.getText().trim().toLowerCase() : "";
        DompetKeuangan dompet = pengguna.getDompet();

        for (Transaksi t : dompet.getDaftarTransaksi()) {
            if (!"Semua".equals(filter) && !t.getJenis().equals(filter)) {
                continue;
            }
            if (!query.isEmpty()) {
                String hay = (t.getKategori() + " " + t.getDeskripsi() + " " + t.getDetailTambahan()).toLowerCase();
                if (!hay.contains(query)) {
                    continue;
                }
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
                "Masuk: %s  |  Konsumsi: %s",
                formatRupiah(dompet.getTotalPemasukan()),
                formatRupiah(dompet.getTotalPengeluaranKonsumsi())));
    }

    private void simpanOtomatis() {
        try {
            storage.simpanPengguna(pengguna);
        } catch (Exception ex) {
            tampilkanError("Gagal menyimpan data: " + ex.getMessage());
        }
    }

    private void simpanDataDenganNotif() {
        try {
            storage.simpanPengguna(pengguna);
            JOptionPane.showMessageDialog(this,
                    "Data tersimpan ke:\n" + storage.getFilePath().toAbsolutePath()
                    + "\nEkspor CSV:\n" + storage.getCsvSummaryPath().toAbsolutePath(),
                    "Simpan Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            tampilkanError("Gagal menyimpan data: " + ex.getMessage());
        }
    }

    private void resetDataContoh() {
        int konf = JOptionPane.showConfirmDialog(
                this,
                "Kembalikan seluruh data ke contoh awal?",
                "Konfirmasi Reset",
                JOptionPane.YES_NO_OPTION);
        if (konf != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            this.pengguna = DataStorage.buatDataContohDefault();
            storage.simpanPengguna(this.pengguna);
            modelTabelSim.setRowCount(0);
            lblRingkasanSim.setText("Data di-reset ke contoh awal. Tekan 'Jalankan Simulasi' untuk melihat proyeksi.");
            lblRingkasanSim.setForeground(TEXT_MUTED);
            grafikSimulasiPanel.setData(new ArrayList<>());
            refreshSemuaTampilan();
        } catch (Exception ex) {
            tampilkanError("Gagal mereset data: " + ex.getMessage());
        }
    }

    // ==================== HELPERS ====================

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

    private static String formatRupiahRingkas(double nominal) {
        if (Math.abs(nominal) >= 1_000_000) {
            return String.format(Locale.forLanguageTag("id-ID"), "Rp %.2f jt", nominal / 1_000_000.0);
        }
        return formatRupiah(nominal);
    }

    private static String formatSelisihRupiah(double selisih) {
        return (selisih >= 0 ? "+" : "-") + formatRupiah(Math.abs(selisih));
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel buatSectionCard(String judul) {
        RoundedPanel card = new RoundedPanel(14, BG_CARD, BORDER_SOFT);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel title = new JLabel(judul);
        title.setFont(new Font(FONT_NAME, Font.BOLD, 14));
        title.setForeground(TEXT_DARK);
        title.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT),
                new EmptyBorder(0, 0, 7, 0)));

        card.add(title, BorderLayout.NORTH);
        return card;
    }

    private JTextField buatInputField(int cols) {
        JTextField tf = cols > 0 ? new JTextField(cols) : new JTextField();
        tf.setFont(new Font(FONT_NAME, Font.PLAIN, 12));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                new EmptyBorder(5, 8, 5, 8)));
        return tf;
    }

    private JLabel buatFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font(FONT_NAME, Font.PLAIN, 12));
        lbl.setForeground(TEXT_MUTED);
        return lbl;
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
        gbc.weightx = 0.36;
        p.add(buatFormLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.64;
        p.add(comp, gbc);
    }

    private JScrollPane wrapScroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font(FONT_NAME, Font.PLAIN, 12));
        table.setForeground(TEXT_DARK);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_DARK);
        table.getTableHeader().setFont(new Font(FONT_NAME, Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.getTableHeader().setPreferredSize(new Dimension(0, 32));
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(8, 1));
    }

    private void setLebarKolom(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // ==================== CUSTOM STYLED COMPONENTS ====================

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fill;
        private final Color stroke;

        RoundedPanel(int radius, Color fill, Color stroke) {
            this.radius = radius;
            this.fill = fill;
            this.stroke = stroke;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (stroke != null) {
                g2.setColor(stroke);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedButton extends JButton {
        private final Color baseColor;
        private boolean hovered = false;

        RoundedButton(String text, Color baseColor) {
            super(text);
            this.baseColor = baseColor;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font(FONT_NAME, Font.BOLD, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 14, 9, 14));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? baseColor.darker() : baseColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class SidebarNavButton extends JButton {
        private final int iconType;
        private boolean active = false;
        private boolean hovered = false;

        SidebarNavButton(String text, int iconType) {
            super(text);
            this.iconType = iconType;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setForeground(TEXT_SIDEBAR);
            setFont(new Font(FONT_NAME, Font.PLAIN, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 38, 10, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : TEXT_SIDEBAR);
            setFont(new Font(FONT_NAME, active ? Font.BOLD : Font.PLAIN, 13));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(BG_SIDEBAR_ACTIVE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(EMERALD);
                g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
            } else if (hovered) {
                g2.setColor(BG_SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }

            // Minimal crisp vector icon
            g2.setColor(active ? EMERALD : new Color(148, 163, 184));
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int ix = 14;
            int iy = (getHeight() - 14) / 2;
            switch (iconType) {
                case 0: // Dashboard grid
                    g2.drawRect(ix, iy, 5, 5);
                    g2.drawRect(ix + 8, iy, 5, 5);
                    g2.drawRect(ix, iy + 8, 5, 5);
                    g2.drawRect(ix + 8, iy + 8, 5, 5);
                    break;
                case 1: // Transaksi arrows
                    g2.drawLine(ix, iy + 4, ix + 13, iy + 4);
                    g2.drawLine(ix + 9, iy + 1, ix + 13, iy + 4);
                    g2.drawLine(ix, iy + 10, ix + 13, iy + 10);
                    g2.drawLine(ix, iy + 10, ix + 4, iy + 13);
                    break;
                case 2: // Tabungan target ring
                    g2.drawOval(ix, iy, 13, 13);
                    g2.drawOval(ix + 4, iy + 4, 5, 5);
                    break;
                case 3: // Portofolio pie
                    g2.drawOval(ix, iy, 13, 13);
                    g2.drawLine(ix + 6, iy, ix + 6, iy + 6);
                    g2.drawLine(ix + 6, iy + 6, ix + 12, iy + 6);
                    break;
                default: // Simulator trend line
                    g2.drawLine(ix, iy + 12, ix + 4, iy + 7);
                    g2.drawLine(ix + 4, iy + 7, ix + 8, iy + 9);
                    g2.drawLine(ix + 8, iy + 9, ix + 13, iy + 2);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================== TABLE RENDERERS ====================

    private static class RightAlignRenderer extends DefaultTableCellRenderer {
        RightAlignRenderer() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }
    }

    private static class JenisTransaksiRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(getFont().deriveFont(Font.BOLD));
            if (!sel) {
                comp.setForeground("PEMASUKAN".equals(String.valueOf(v)) ? EMERALD : CRIMSON);
            }
            return comp;
        }
    }

    private static class ProfitLossRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setFont(getFont().deriveFont(Font.BOLD));
            if (!sel) {
                comp.setForeground(String.valueOf(v).startsWith("-") ? CRIMSON : EMERALD);
            }
            return comp;
        }
    }

    private static class StatusTabunganRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(getFont().deriveFont(Font.BOLD));
            if (!sel) {
                comp.setForeground("TERCAPAI".equals(String.valueOf(v)) ? EMERALD : PRIMARY);
            }
            return comp;
        }
    }

    private static class SmoothProgressRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private int pct = 0;

        SmoothProgressRenderer() {
            setOpaque(true);
            setBackground(Color.WHITE);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            this.pct = (v instanceof Number) ? ((Number) v).intValue() : 0;
            setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int padX = 8;
            int barH = 14;
            int barY = (getHeight() - barH) / 2;
            int barW = Math.max(20, getWidth() - padX * 2 - 36);

            g2.setColor(new Color(226, 232, 240));
            g2.fillRoundRect(padX, barY, barW, barH, 8, 8);
            int fillW = (int) Math.round((Math.min(100, pct) / 100.0) * barW);
            g2.setColor(pct >= 100 ? EMERALD : PRIMARY);
            g2.fillRoundRect(padX, barY, fillW, barH, 8, 8);

            g2.setColor(TEXT_DARK);
            g2.setFont(new Font(FONT_NAME, Font.BOLD, 11));
            g2.drawString(pct + "%", padX + barW + 6, barY + 11);
        }
    }

    // ==================== CUSTOM CHARTS ====================

    /**
     * Donut chart komposisi portofolio + perbandingan alokasi aktual vs ideal & arus kas.
     */
    private static class DonutKomposisiPanel extends JPanel {
        private Pengguna data;

        DonutKomposisiPanel() {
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

            PortofolioInvestasi port = data.getPortofolio();
            double totalInv = port.getTotalNilaiSekarang();
            Map<String, Double> komp = port.getKomposisiPerJenis();
            ProfilRisiko profil = data.getProfilRisiko();

            String[] labels = {"Deposito", "Reksa Dana", "Saham"};
            double[] vals = {
                    komp.getOrDefault("Deposito", 0.0),
                    komp.getOrDefault("Reksa Dana", 0.0),
                    komp.getOrDefault("Saham", 0.0)
            };
            double[] targets = {
                    profil.getPorsiDeposito() * 100,
                    profil.getPorsiReksaDana() * 100,
                    profil.getPorsiSaham() * 100
            };
            Color[] colors = {TEAL, PRIMARY, VIOLET};

            // 1. Donut Chart di kiri atas
            int cx = 74;
            int cy = 88;
            int outerR = 56;
            int innerR = 35;
            double startAngle = 90.0;

            if (totalInv > 0) {
                for (int i = 0; i < vals.length; i++) {
                    double sweep = (vals[i] / totalInv) * 360.0;
                    if (sweep > 0) {
                        g2.setColor(colors[i]);
                        g2.fill(new Arc2D.Double(cx - outerR, cy - outerR, outerR * 2, outerR * 2,
                                startAngle, -sweep, Arc2D.PIE));
                        startAngle -= sweep;
                    }
                }
            } else {
                g2.setColor(BORDER_SOFT);
                g2.fillOval(cx - outerR, cy - outerR, outerR * 2, outerR * 2);
            }
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - innerR, cy - innerR, innerR * 2, innerR * 2);

            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font(FONT_NAME, Font.PLAIN, 10));
            drawCentered(g2, "Portofolio", cx, cy - 4);
            g2.setColor(TEXT_DARK);
            g2.setFont(new Font(FONT_NAME, Font.BOLD, 11));
            drawCentered(g2, formatRupiahRingkas(totalInv), cx, cy + 11);

            // 2. Bar Aktual vs Ideal di kanan donut
            int rx = 148;
            int rw = Math.max(120, getWidth() - rx - 14);
            int y = 24;
            g2.setColor(TEXT_DARK);
            g2.setFont(new Font(FONT_NAME, Font.BOLD, 12));
            g2.drawString("Aktual vs Ideal (" + profil.name() + ")", rx, y);
            y += 18;

            for (int i = 0; i < labels.length; i++) {
                double pct = (totalInv > 0) ? (vals[i] / totalInv) * 100.0 : 0.0;
                g2.setColor(colors[i]);
                g2.fillOval(rx, y + 2, 8, 8);
                g2.setColor(TEXT_DARK);
                g2.setFont(new Font(FONT_NAME, Font.BOLD, 11));
                g2.drawString(labels[i], rx + 13, y + 10);

                String info = String.format("%.0f%% (Ideal %.0f%%)", pct, targets[i]);
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font(FONT_NAME, Font.PLAIN, 10));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(info, rx + rw - fm.stringWidth(info), y + 10);

                int by = y + 16;
                g2.setColor(new Color(226, 232, 240));
                g2.fillRoundRect(rx, by, rw, 10, 6, 6);
                int fw = (int) Math.round((Math.min(100.0, pct) / 100.0) * rw);
                g2.setColor(colors[i]);
                g2.fillRoundRect(rx, by, fw, 10, 6, 6);

                // Garis marker target ideal
                int tx = rx + (int) Math.round((targets[i] / 100.0) * rw);
                g2.setColor(TEXT_DARK);
                g2.fillRect(tx - 1, by - 3, 2, 16);
                y += 42;
            }

            // 3. Ringkasan Arus Kas Riil (Pemasukan vs Konsumsi vs Aset)
            int cy2 = Math.max(186, y + 14);
            g2.setColor(BORDER_SOFT);
            g2.drawLine(14, cy2 - 12, getWidth() - 14, cy2 - 12);

            double masuk = data.getDompet().getTotalPemasukan();
            double konsumsi = data.getDompet().getTotalPengeluaranKonsumsi();
            double asetMutasi = data.getDompet().getTotalTabungan() + data.getPortofolio().getTotalModal();
            double maks = Math.max(1.0, Math.max(masuk, Math.max(konsumsi, asetMutasi)));
            int barW = Math.max(120, getWidth() - 155);

            g2.setColor(TEXT_DARK);
            g2.setFont(new Font(FONT_NAME, Font.BOLD, 12));
            g2.drawString("Ringkasan Arus Kas & Alokasi Aset", 16, cy2 + 4);
            cy2 += 20;

            gambarBarKas(g2, "Pemasukan", masuk, maks, EMERALD, 126, cy2, barW);
            gambarBarKas(g2, "Konsumsi Riil", konsumsi, maks, CRIMSON, 126, cy2 + 30, barW);
            gambarBarKas(g2, "Tabungan & Inv.", asetMutasi, maks, PRIMARY, 126, cy2 + 60, barW);
        }

        private void drawCentered(Graphics2D g2, String text, int cx, int y) {
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
        }

        private void gambarBarKas(
                Graphics2D g2, String label, double val, double maks, Color c, int x, int y, int w) {
            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font(FONT_NAME, Font.BOLD, 11));
            g2.drawString(label, 16, y + 14);

            g2.setColor(new Color(241, 245, 249));
            g2.fillRoundRect(x, y, w, 20, 8, 8);
            int fw = (int) Math.round((val / maks) * w);
            g2.setColor(c);
            g2.fillRoundRect(x, y, fw, 20, 8, 8);

            g2.setFont(new Font(FONT_NAME, Font.BOLD, 11));
            String valStr = formatRupiah(val);
            FontMetrics fm = g2.getFontMetrics();
            if (fw >= fm.stringWidth(valStr) + 16) {
                g2.setColor(Color.WHITE);
                g2.drawString(valStr, x + 8, y + 14);
            } else {
                g2.setColor(TEXT_DARK);
                g2.drawString(valStr, x + fw + 8, y + 14);
            }
        }
    }

    /**
     * Grafik batang perbandingan nilai awal vs proyeksi simulasi dengan gridline dan legenda.
     */
    private static class GrafikSimulasiPanel extends JPanel {
        private List<HasilProyeksiAset> data = new ArrayList<>();

        GrafikSimulasiPanel() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1));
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

            // Header di baris 1, Legend rapi di baris 2 (tidak pernah bertabrakan)
            g2.setColor(TEXT_DARK);
            g2.setFont(new Font(FONT_NAME, Font.BOLD, 12));
            g2.drawString("Perbandingan Nilai Aset", 14, 20);

            g2.setColor(new Color(148, 163, 184));
            g2.fillRoundRect(14, 28, 10, 10, 3, 3);
            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font(FONT_NAME, Font.PLAIN, 11));
            g2.drawString("Nilai Awal", 28, 37);

            g2.setColor(EMERALD);
            g2.fillRoundRect(98, 28, 10, 10, 3, 3);
            g2.drawString("Proyeksi", 112, 37);

            if (data.isEmpty()) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font(FONT_NAME, Font.PLAIN, 12));
                g2.drawString("Jalankan simulasi untuk melihat grafik.", 14, 68);
                return;
            }

            double maks = 1.0;
            for (HasilProyeksiAset h : data) {
                maks = Math.max(maks, Math.max(h.getNilaiSebelum(), h.getNilaiProyeksi()));
            }
            maks *= 1.18;

            int topPad = 56;
            int bottomPad = 32;
            int baseline = getHeight() - bottomPad;
            int chartH = Math.max(45, baseline - topPad);

            g2.setColor(new Color(241, 245, 249));
            for (int k = 0; k <= 3; k++) {
                int gy = baseline - (int) Math.round((k / 3.0) * chartH);
                g2.drawLine(14, gy, getWidth() - 14, gy);
            }

            int usableW = Math.max(150, getWidth() - 24);
            int groupW = usableW / data.size();
            int barW = Math.max(14, Math.min(26, (groupW - 22) / 2));

            for (int i = 0; i < data.size(); i++) {
                HasilProyeksiAset item = data.get(i);
                int centerX = 12 + i * groupW + groupW / 2;
                int gx = centerX - barW - 3;

                int h1 = (int) Math.round((item.getNilaiSebelum() / maks) * chartH);
                int h2 = (int) Math.round((item.getNilaiProyeksi() / maks) * chartH);

                g2.setColor(new Color(148, 163, 184));
                g2.fillRoundRect(gx, baseline - h1, barW, h1, 6, 6);

                Color cProj = item.getSelisihNominal() >= 0 ? EMERALD : CRIMSON;
                g2.setColor(cProj);
                g2.fillRoundRect(gx + barW + 6, baseline - h2, barW, h2, 6, 6);

                String pctTxt = String.format("%+.1f%%", item.getPersentasePerubahan());
                g2.setColor(cProj);
                g2.setFont(new Font(FONT_NAME, Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(pctTxt, centerX - fm.stringWidth(pctTxt) / 2, baseline - Math.max(h1, h2) - 5);

                g2.setColor(TEXT_DARK);
                g2.setFont(new Font(FONT_NAME, Font.BOLD, 10));
                String lbl = item.getJenisAset();
                FontMetrics fm2 = g2.getFontMetrics();
                g2.drawString(lbl, centerX - fm2.stringWidth(lbl) / 2, baseline + 15);
            }
        }
    }
}
