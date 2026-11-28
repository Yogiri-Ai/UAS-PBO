import html
import json
import os
from PIL import Image as PILImage
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.platypus import (
    Image,
    KeepTogether,
    PageBreak,
    Paragraph,
    Preformatted,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)

BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CONFIG_PATH = os.path.join(BASE_DIR, "kelompok_config.json")
DIAGRAM_DIR = os.path.join(BASE_DIR, "diagrams")
OUT_PDF = os.path.join(BASE_DIR, "01_Laporan_Project.pdf")

NAVY = colors.HexColor("#0F172A")
BLUE = colors.HexColor("#1E40AF")
LIGHT_BLUE = colors.HexColor("#EFF6FF")
SLATE_BG = colors.HexColor("#F8FAFC")
BORDER = colors.HexColor("#CBD5E1")
GREEN = colors.HexColor("#15803D")


def load_config():
    with open(CONFIG_PATH, "r", encoding="utf-8") as f:
        return json.load(f)


def build_styles():
    styles = getSampleStyleSheet()
    styles.add(
        ParagraphStyle(
            name="CoverTop",
            fontName="Helvetica-Bold",
            fontSize=14,
            leading=18,
            alignment=TA_CENTER,
            textColor=NAVY,
        )
    )
    styles.add(
        ParagraphStyle(
            name="CoverTitle",
            fontName="Helvetica-Bold",
            fontSize=22,
            leading=28,
            alignment=TA_CENTER,
            textColor=BLUE,
        )
    )
    styles.add(
        ParagraphStyle(
            name="CoverSub",
            fontName="Helvetica",
            fontSize=12,
            leading=17,
            alignment=TA_CENTER,
            textColor=colors.HexColor("#334155"),
        )
    )
    styles.add(
        ParagraphStyle(
            name="BabTitle",
            fontName="Helvetica-Bold",
            fontSize=15,
            leading=20,
            spaceBefore=6,
            spaceAfter=10,
            textColor=BLUE,
        )
    )
    styles.add(
        ParagraphStyle(
            name="SubTitle",
            fontName="Helvetica-Bold",
            fontSize=12,
            leading=16,
            spaceBefore=10,
            spaceAfter=5,
            textColor=NAVY,
        )
    )
    styles.add(
        ParagraphStyle(
            name="BodyJustify",
            fontName="Helvetica",
            fontSize=10.5,
            leading=15,
            alignment=TA_JUSTIFY,
            spaceAfter=6,
            textColor=colors.HexColor("#1E293B"),
        )
    )
    styles.add(
        ParagraphStyle(
            name="BulletItem",
            fontName="Helvetica",
            fontSize=10,
            leading=14.5,
            leftIndent=14,
            firstLineIndent=-10,
            spaceAfter=4,
            textColor=colors.HexColor("#1E293B"),
        )
    )
    styles.add(
        ParagraphStyle(
            name="Caption",
            fontName="Helvetica-Oblique",
            fontSize=9,
            leading=12,
            alignment=TA_CENTER,
            textColor=colors.HexColor("#475569"),
            spaceBefore=3,
            spaceAfter=10,
        )
    )
    styles.add(
        ParagraphStyle(
            name="CellText",
            fontName="Helvetica",
            fontSize=9,
            leading=12,
            textColor=colors.HexColor("#0F172A"),
        )
    )
    styles.add(
        ParagraphStyle(
            name="CellBold",
            fontName="Helvetica-Bold",
            fontSize=9,
            leading=12,
            textColor=colors.white,
        )
    )
    styles.add(
        ParagraphStyle(
            name="CodeBlock",
            fontName="Courier",
            fontSize=8.2,
            leading=11,
            backColor=colors.HexColor("#F1F5F9"),
            borderColor=BORDER,
            borderWidth=0.6,
            borderPadding=6,
            textColor=NAVY,
        )
    )
    return styles


def make_table(rows, col_widths, styles):
    data = []
    for idx, row in enumerate(rows):
        styled_row = []
        for val in row:
            st = styles["CellBold"] if idx == 0 else styles["CellText"]
            styled_row.append(Paragraph(str(val), st))
        data.append(styled_row)

    tbl = Table(data, colWidths=col_widths, repeatRows=1)
    tbl.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, 0), BLUE),
                ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
                ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, SLATE_BG]),
                ("GRID", (0, 0), (-1, -1), 0.5, BORDER),
                ("VALIGN", (0, 0), (-1, -1), "TOP"),
                ("LEFTPADDING", (0, 0), (-1, -1), 6),
                ("RIGHTPADDING", (0, 0), (-1, -1), 6),
                ("TOPPADDING", (0, 0), (-1, -1), 5),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
            ]
        )
    )
    return tbl


def make_figure(filename, caption_text, styles, max_w=16.2 * cm, max_h=12.5 * cm):
    path = os.path.join(DIAGRAM_DIR, filename)
    with PILImage.open(path) as im:
        w_px, h_px = im.size
    ratio = min(max_w / w_px, max_h / h_px)
    img = Image(path, width=w_px * ratio, height=h_px * ratio)
    img.hAlign = "CENTER"
    return KeepTogether([img, Paragraph(caption_text, styles["Caption"])])


def draw_header_footer(canvas, doc):
    if doc.page == 1:
        return
    canvas.saveState()
    canvas.setStrokeColor(BORDER)
    canvas.setLineWidth(0.6)
    canvas.line(2 * cm, A4[1] - 1.55 * cm, A4[0] - 2 * cm, A4[1] - 1.55 * cm)
    canvas.setFont("Helvetica-Bold", 8.5)
    canvas.setFillColor(colors.HexColor("#475569"))
    canvas.drawString(2 * cm, A4[1] - 1.35 * cm, "Laporan Project UAS PBO (2026) — Tema D16: FinSim")
    canvas.setFont("Helvetica", 8.5)
    canvas.drawRightString(A4[0] - 2 * cm, A4[1] - 1.35 * cm, "Kelas G | Informatika UNSIL")

    canvas.line(2 * cm, 1.5 * cm, A4[0] - 2 * cm, 1.5 * cm)
    canvas.drawRightString(A4[0] - 2 * cm, 1.1 * cm, f"Halaman {doc.page}")
    canvas.restoreState()


def generate():
    cfg = load_config()
    styles = build_styles()
    doc = SimpleDocTemplate(
        OUT_PDF,
        pagesize=A4,
        leftMargin=2 * cm,
        rightMargin=2 * cm,
        topMargin=2 * cm,
        bottomMargin=2 * cm,
        title="Laporan Project UAS PBO - FinSim (D16)",
    )

    story = []

    # ==================== HALAMAN JUDUL ====================
    story.append(Spacer(1, 0.8 * cm))
    story.append(Paragraph("LAPORAN PROJECT UJIAN AKHIR SEMESTER", styles["CoverTop"]))
    story.append(Paragraph(cfg["tahun_ajaran"].upper(), styles["CoverTop"]))
    story.append(Spacer(1, 1.1 * cm))

    banner = Table(
        [
            [
                Paragraph(
                    f"<b>{cfg['nama_aplikasi']}</b><br/>"
                    f"<font size='13'>Personal Finance and Investment Simulator</font><br/>"
                    f"<font size='10'>Tema {cfg['kode_tema']} — Penerapan OOA, OOD, dan OOP Berbasis Java</font>",
                    ParagraphStyle(
                        "BannerStyle",
                        fontName="Helvetica-Bold",
                        fontSize=20,
                        leading=26,
                        alignment=TA_CENTER,
                        textColor=colors.white,
                    ),
                )
            ]
        ],
        colWidths=[16.5 * cm],
    )
    banner.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, -1), NAVY),
                ("TOPPADDING", (0, 0), (-1, -1), 18),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 18),
                ("LEFTPADDING", (0, 0), (-1, -1), 14),
                ("RIGHTPADDING", (0, 0), (-1, -1), 14),
            ]
        )
    )
    story.append(banner)
    story.append(Spacer(1, 1.0 * cm))

    meta_rows = [
        ["Informasi Akademik", "Keterangan"],
        ["Mata Kuliah", f"{cfg['mata_kuliah']} (3 SKS)"],
        ["Dosen Pengampu", cfg["dosen_pengampu"]],
        ["Kelas / Tema Project", f"Kelas {cfg['kelas']} / {cfg['kode_tema']} ({cfg['nama_tema']})"],
        ["Bahasa & Platform", "Java SE 23 (Desktop Java Swing + Penyimpanan Lokal)"],
    ]
    story.append(make_table(meta_rows, [5.5 * cm, 11.0 * cm], styles))
    story.append(Spacer(1, 0.8 * cm))

    story.append(Paragraph("<b>Identitas Anggota Kelompok:</b>", styles["SubTitle"]))
    member_rows = [["No", "NIM", "Nama Lengkap", "Peran Utama"]]
    for i, m in enumerate(cfg["anggota"], 1):
        member_rows.append([str(i), m["nim"], m["nama"], m["peran"]])
    story.append(make_table(member_rows, [1.0 * cm, 3.3 * cm, 5.2 * cm, 7.0 * cm], styles))

    story.append(Spacer(1, 1.8 * cm))
    story.append(Paragraph("<b>PROGRAM STUDI INFORMATIKA</b>", styles["CoverTop"]))
    story.append(Paragraph("<b>FAKULTAS TEKNIK — UNIVERSITAS SILIWANGI</b>", styles["CoverTop"]))
    story.append(Paragraph("TASIKMALAYA<br/>2026", styles["CoverSub"]))
    story.append(PageBreak())

    # ==================== BAB I ====================
    story.append(Paragraph("BAB I — PENDAHULUAN", styles["BabTitle"]))
    story.append(Paragraph("1.1 Latar Belakang", styles["SubTitle"]))
    story.append(
        Paragraph(
            "Pengelolaan keuangan pribadi merupakan tantangan nyata bagi mahasiswa maupun pekerja muda. "
            "Tanpa pencatatan arus kas yang terstruktur, pengeluaran konsumtif sering kali menggerus dana "
            "yang seharusnya dialokasikan ke dana darurat atau investasi. Di sisi lain, banyak investor pemula "
            "membeli instrumen investasi tanpa memahami profil risiko pribadi maupun dampak fluktuasi pasar "
            "(untung maupun rugi) terhadap nilai aset mereka.",
            styles["BodyJustify"],
        )
    )
    story.append(
        Paragraph(
            "Berdasarkan tema D16 (<i>Personal Finance and Investment Simulator</i>), kelompok kami mengembangkan "
            "<b>FinSim</b>, sebuah aplikasi desktop berorientasi objek menggunakan bahasa pemrograman Java. "
            "Aplikasi ini dirancang secara sistematis melalui tahapan <i>Object-Oriented Analysis</i> (OOA), "
            "<i>Object-Oriented Design</i> (OOD), dan <i>Object-Oriented Programming</i> (OOP) agar memisahkan "
            "logika domain keuangan, aturan bisnis, simulasi investasi polimorfik, dan antarmuka pengguna secara modular.",
            styles["BodyJustify"],
        )
    )

    story.append(Paragraph("1.2 Rumusan Masalah & Tujuan Pengembangan", styles["SubTitle"]))
    for item in [
        "Bagaimana merancang model berorientasi objek yang merepresentasikan transaksi pemasukan/pengeluaran, target tabungan, profil risiko, serta instrumen investasi dengan karakter risiko berbeda?",
        "Bagaimana menerapkan aturan bisnis dan validasi otomatis (seperti pencegahan saldo negatif dan penentuan profil risiko) menggunakan mekanisme <i>Exception Handling</i>?",
        "Bagaimana membangun simulator skenario pasar (optimis, stabil, koreksi, krisis, dan custom) yang menghitung perubahan nilai portofolio secara polimorfik serta memberikan rekomendasi keuangan?",
    ]:
        story.append(Paragraph(f"• {item}", styles["BulletItem"]))

    story.append(Paragraph("1.3 Asumsi dan Batasan Sistem", styles["SubTitle"]))
    for item in [
        "Aplikasi beroperasi dalam mode single-user lokal dengan mata uang Rupiah (IDR) dan persistensi data ke berkas lokal (<code>data/finsim_data.dat</code>) serta ekspor ringkasan CSV.",
        "Simulasi investasi menggunakan model deterministik berbasis skenario pasar tahunan/periode dan karakteristik instrumen (bunga tetap pada Deposito, sensitivitas moderat 0,45 pada Reksa Dana, dan koefisien beta pada Saham).",
    ]:
        story.append(Paragraph(f"• {item}", styles["BulletItem"]))

    # ==================== BAB II (OOA) ====================
    story.append(PageBreak())
    story.append(Paragraph("BAB II — OBJECT-ORIENTED ANALYSIS (OOA)", styles["BabTitle"]))
    story.append(Paragraph("2.1 Identifikasi Aktor dan Aturan Bisnis", styles["SubTitle"]))
    story.append(
        Paragraph(
            "Sistem memiliki satu aktor utama yaitu <b>Pengguna</b> (pemilik akun keuangan pribadi & investor) "
            "serta satu aktor sistem sekunder yaitu <b>Penyimpanan Lokal (File System)</b> untuk persistensi data. "
            "Aturan bisnis yang ditetapkan pada tahap analisis adalah sebagai berikut:",
            styles["BodyJustify"],
        )
    )
    br_rows = [
        ["Kode", "Aturan Bisnis"],
        ["BR-01", "Setiap transaksi pemasukan, pengeluaran, target tabungan, atau modal aset wajib bernilai > 0."],
        ["BR-02", "Pengeluaran, alokasi tabungan, dan pembelian aset tidak boleh melebihi saldo utama tersedia."],
        ["BR-03", "Profil risiko (Konservatif, Moderat, Agresif) dihitung dari skor horison waktu, toleransi rugi, dan tujuan."],
        ["BR-04", "Target alokasi portofolio ideal: Konservatif (60/30/10), Moderat (30/45/25), Agresif (10/30/60) untuk Deposito/Reksa Dana/Saham."],
        ["BR-05", "Simulasi nilai berbeda tiap jenis aset: Deposito tetap pro-rata, Reksa Dana moderat, Saham mengikuti beta & dividen."],
        ["BR-06", "Pencairan aset investasi menghapus aset dari portofolio dan mengembalikan nilai terkini ke saldo utama."],
        ["BR-07", "Target tabungan otomatis berstatus TERCAPAI saat dana terkumpul >= target nominal."],
        ["BR-08", "Setiap perubahan data keuangan disimpan persisten ke penyimpanan lokal dan diekspor ke ringkasan CSV."],
    ]
    story.append(make_table(br_rows, [1.8 * cm, 14.7 * cm], styles))

    story.append(Paragraph("2.2 Kebutuhan Fungsional & Nonfungsional", styles["SubTitle"]))
    kf_rows = [
        ["ID", "Kebutuhan Fungsional (Min. 8)", "ID", "Kebutuhan Nonfungsional (Min. 3)"],
        ["KF-01", "Mengelola profil pengguna & kuesioner profil risiko.", "KNF-01", "Usability: GUI Swing responsif dengan kartu KPI & grafik visual."],
        ["KF-02", "Mencatat transaksi pemasukan dan pengeluaran.", "KNF-02", "Reliability: Validasi & Exception Handling mencegah aplikasi crash."],
        ["KF-03", "Menampilkan riwayat, filter, & ringkasan arus kas.", "KNF-03", "Portability: Berjalan di Java SE 17/23 tanpa server DB eksternal."],
        ["KF-04", "Membuat target tabungan & mengalokasikan dana.", "KNF-04", "Maintainability: Arsitektur modular berbasis paket model/service/ui."],
        ["KF-05", "Membeli aset investasi (Deposito, Reksa Dana, Saham).", "", ""],
        ["KF-06", "Mencairkan/menjual aset investasi ke saldo utama.", "", ""],
        ["KF-07", "Menghasilkan rekomendasi alokasi & dana darurat.", "", ""],
        ["KF-08", "Menjalankan simulasi skenario untung/rugi (preset & custom).", "", ""],
        ["KF-09", "Menghitung Total Kekayaan Bersih (Net Worth) real-time.", "", ""],
        ["KF-10", "Menyimpan, memuat ulang, & mengekspor data keuangan lokal.", "", ""],
    ]
    story.append(make_table(kf_rows, [1.3 * cm, 6.95 * cm, 1.45 * cm, 6.8 * cm], styles))
    story.append(Spacer(1, 0.3 * cm))

    story.append(Paragraph("2.3 Use Case Diagram & Use Case Scenario", styles["SubTitle"]))
    story.append(make_figure("01_UseCase_Diagram.png", "Gambar 2.1 Use Case Diagram Sistem FinSim (D16)", styles, max_h=13.0 * cm))

    uc_rows = [
        ["ID / Nama Use Case", "Aktor & Prakondisi", "Alur Utama & Eksepsi / Pascakondisi"],
        [
            "UC-01: Mengatur Profil & Profil Risiko",
            "Aktor: Pengguna.\nPrakondisi: Aplikasi terbuka pada menu Simulator & Profil Risiko.",
            "Utama: Pengguna mengisi usia, penghasilan, dan 3 pertanyaan kuesioner -> Sistem menghitung total skor (3-9) dan menetapkan Konservatif/Moderat/Agresif -> Rekomendasi Dashboard diperbarui.\nPascakondisi: Profil risiko tersimpan."
        ],
        [
            "UC-02: Mencatat Transaksi Keuangan",
            "Aktor: Pengguna.\nPrakondisi: Pengguna berada pada Tab Pemasukan & Pengeluaran.",
            "Utama: Pengguna memilih jenis, kategori, deskripsi, nominal -> Sistem memvalidasi nominal > 0 dan (untuk pengeluaran) saldo >= nominal -> Saldo diperbarui & transaksi dicatat.\nEksepsi: NominalTidakValidException / SaldoTidakCukupException ditampilkan via dialog."
        ],
        [
            "UC-04: Membeli Aset Investasi",
            "Aktor: Pengguna.\nPrakondisi: Saldo utama mencukupi modal aset.",
            "Utama: Pengguna memilih Deposito/Reksa Dana/Saham, mengisi nama, modal, dan parameter spesifik -> Saldo utama dipotong dan dicatat sebagai Pengeluaran Investasi -> Aset ditambahkan ke PortofolioInvestasi.\nEksepsi: SaldoTidakCukupException jika modal > saldo."
        ],
        [
            "UC-07: Menjalankan Simulasi Untung/Rugi",
            "Aktor: Pengguna.\nPrakondisi: Portofolio memiliki >= 1 aset.",
            "Utama: Pengguna memilih skenario pasar (Optimis/Stabil/Koreksi/Krisis/Custom), durasi bulan, dan opsi terapkan -> SimulatorInvestasi memanggil simulasi secara polimorfik ke tiap aset -> Tabel & grafik perbandingan ditampilkan.\nPascakondisi: Nilai aset diperbarui jika opsi terapkan aktif."
        ],
    ]
    story.append(make_table(uc_rows, [3.6 * cm, 4.3 * cm, 8.6 * cm], styles))

    story.append(Paragraph("2.4 Identifikasi Kelas Konseptual & Conceptual Class Diagram", styles["SubTitle"]))
    story.append(
        Paragraph(
            "Dari analisis domain D16, teridentifikasi kelas konseptual utama: <i>Pengguna</i>, <i>DompetKeuangan</i>, "
            "<i>Transaksi</i> (spesialisasi <i>Pemasukan</i> dan <i>Pengeluaran</i>), <i>TargetTabungan</i>, "
            "<i>PortofolioInvestasi</i>, <i>AsetInvestasi</i> (spesialisasi <i>Deposito</i>, <i>ReksaDana</i>, <i>Saham</i>), "
            "<i>PenasihatInvestasi</i>, dan <i>SimulatorInvestasi</i>.",
            styles["BodyJustify"],
        )
    )
    story.append(make_figure("02_Conceptual_Class_Diagram.png", "Gambar 2.2 Conceptual Class Diagram (OOA) FinSim", styles, max_h=12.5 * cm))

    # ==================== BAB III (OOD) ====================
    story.append(PageBreak())
    story.append(Paragraph("BAB III — OBJECT-ORIENTED DESIGN (OOD)", styles["BabTitle"]))
    story.append(Paragraph("3.1 Design Class Diagram", styles["SubTitle"]))
    story.append(
        Paragraph(
            "Tahap desain memperkaya model konseptual dengan menentukan paket, visibility (<code>+</code>, <code>-</code>, <code>#</code>), "
            "tipe data, konstruktor, method operasional, kelas abstrak, interface <code>Simulatable</code>, enum <code>ProfilRisiko</code> "
            "dan <code>SkenarioPasar</code>, layanan <code>DataStorage</code>, serta hierarki custom exception. Total dirancang "
            "<b>18 kelas/interface/enum</b> yang relevan (melebihi syarat minimal 6 kelas).",
            styles["BodyJustify"],
        )
    )
    story.append(make_figure("03_Design_Class_Diagram.png", "Gambar 3.1 Design Class Diagram (OOD) Aplikasi FinSim", styles, max_h=15.0 * cm))

    story.append(Paragraph("3.2 Spesifikasi Kelas Utama dan Relasi Antarkelas", styles["SubTitle"]))
    class_rows = [
        ["Kelas / Interface", "Atribut Utama & Visibility", "Method Utama & Hubungan"],
        ["Pengguna", "- nama, - usia, - penghasilanBulanan, - profilRisiko, - dompet, - portofolio", "+ beliAsetInvestasi(), + jualAsetInvestasi(), + getTotalKekayaanBersih(). Composition (1..1) dengan DompetKeuangan & PortofolioInvestasi."],
        ["DompetKeuangan", "- saldoUtama, - daftarTransaksi, - daftarTabungan", "+ tambahTransaksi(), + alokasiKeTabungan(), + getTotalTabungan(). Composition ke Transaksi, Aggregation ke TargetTabungan."],
        ["Transaksi (Abstract)", "# idTransaksi, # tanggal, # kategori, # deskripsi, # nominal", "+ abstract getJenis(), + abstract hitungDampakSaldo(). Diwarisi oleh Pemasukan & Pengeluaran."],
        ["PortofolioInvestasi", "- daftarAset : List<AsetInvestasi>", "+ tambahAset(), + cariAset(), + cairkanAset(), + getKomposisiPerJenis(). Aggregation ke AsetInvestasi."],
        ["AsetInvestasi (Abstract) & Simulatable", "# idAset, # namaAset, # modalAwal, # nilaiSekarang, # tanggalBeli", "+ simulasiPerubahanNilai(), + simulasiCustom(), # abstract hitungRasioReturn(). Diwarisi Deposito, ReksaDana, Saham."],
        ["PenasihatInvestasi & SimulatorInvestasi", "Stateless service layer", "+ evaluasiProfilRisiko(), + buatRekomendasi(), + jalankanSimulasi(). Dependency (uses) terhadap model."],
        ["DataStorage", "- filePath : Path, - csvSummaryPath : Path", "+ simpanPengguna(), + muatPengguna(), + eksporRingkasanCsv(). Serialisasi objek & ekspor CSV."],
    ]
    story.append(make_table(class_rows, [3.6 * cm, 5.4 * cm, 7.5 * cm], styles))

    story.append(PageBreak())
    story.append(Paragraph("3.3 Sequence Diagram (3 Skenario Utama)", styles["SubTitle"]))
    story.append(make_figure("04_Sequence_Transaksi_Keuangan.png", "Gambar 3.2 Sequence Diagram Pencatatan Transaksi & Validasi Saldo", styles, max_h=10.5 * cm))
    story.append(make_figure("05_Sequence_Beli_Aset_Investasi.png", "Gambar 3.3 Sequence Diagram Pembelian Aset Investasi", styles, max_h=10.5 * cm))
    story.append(make_figure("06_Sequence_Simulasi_Investasi.png", "Gambar 3.4 Sequence Diagram Simulasi Perubahan Nilai Investasi", styles, max_h=10.5 * cm))

    story.append(PageBreak())
    story.append(Paragraph("3.4 Activity Diagram (2 Alur Utama)", styles["SubTitle"]))
    story.append(make_figure("07_Activity_Pengelolaan_Keuangan_Tabungan.png", "Gambar 3.5 Activity Diagram Pengelolaan Transaksi & Target Tabungan", styles, max_h=10.8 * cm))
    story.append(make_figure("08_Activity_Profil_Risiko_dan_Simulasi.png", "Gambar 3.6 Activity Diagram Evaluasi Profil Risiko & Simulasi Investasi", styles, max_h=10.8 * cm))

    story.append(Paragraph("3.5 Perancangan Antarmuka & Penyimpanan Data", styles["SubTitle"]))
    story.append(
        Paragraph(
            "Antarmuka dirancang berbasis desktop Java Swing dengan tata letak <i>Header + 4 Kartu KPI + 5 Tab Navigasi</i> "
            "(1. Dashboard & Rekomendasi, 2. Pemasukan & Pengeluaran, 3. Target Tabungan, 4. Portofolio Investasi, "
            "5. Simulator & Profil Risiko). Untuk mekanisme penyimpanan data, kelas <code>DataStorage</code> menggunakan "
            "<i>Java Object Serialization</i> (<code>data/finsim_data.dat</code>) guna menyimpan seluruh graf objek <code>Pengguna</code> "
            "beserta koleksi transaksi, tabungan, dan portofolio, serta otomatis mengekspor laporan terbaca manusia ke "
            "<code>data/ringkasan_keuangan.csv</code>.",
            styles["BodyJustify"],
        )
    )

    # ==================== BAB IV (OOP) ====================
    story.append(PageBreak())
    story.append(Paragraph("BAB IV — OBJECT-ORIENTED PROGRAMMING (OOP)", styles["BabTitle"]))
    story.append(Paragraph("4.1 Struktur Paket dan Implementasi Pilar PBO", styles["SubTitle"]))
    story.append(
        Paragraph(
            "Implementasi menggunakan <b>Java SE 23</b> dengan enam paket terpisah: <code>finsim.model</code>, "
            "<code>finsim.exception</code>, <code>finsim.service</code>, <code>finsim.storage</code>, <code>finsim.ui</code>, "
            "<code>finsim.app</code>, serta paket pengujian <code>finsim.test</code>. Seluruh pilar OOP diterapkan sebagai berikut:",
            styles["BodyJustify"],
        )
    )
    for item in [
        "<b>Class, Object, Constructor & Encapsulation:</b> Atribut inti dideklarasikan <code>private</code>/<code>protected</code> dan divalidasi pada konstruktor maupun setter (contoh: <code>Transaksi</code> menolak nominal <= 0; <code>Pengguna</code> memvalidasi usia 15–100).",
        "<b>Abstraction & Inheritance:</b> <code>Transaksi</code> dan <code>AsetInvestasi</code> didefinisikan sebagai <code>abstract class</code>, sementara kontrak simulasi didefinisikan melalui interface <code>Simulatable</code>.",
        "<b>Polymorphism:</b> Method <code>hitungDampakSaldo()</code> mengembalikan nilai positif pada <code>Pemasukan</code> dan negatif pada <code>Pengeluaran</code>. Method <code>hitungRasioReturn()</code> berperilaku unik pada <code>Deposito</code> (bunga tetap), <code>ReksaDana</code> (sensitivitas pasar 0.45), dan <code>Saham</code> (koefisien beta + dividen).",
        "<b>Association, Aggregation & Composition:</b> <code>Pengguna</code> memiliki komposisi terhadap <code>DompetKeuangan</code> dan <code>PortofolioInvestasi</code>; <code>PortofolioInvestasi</code> mengagregasi daftar <code>AsetInvestasi</code>.",
        "<b>Exception Handling & Collection:</b> Menggunakan <code>ArrayList</code>, <code>LinkedHashMap</code>, <code>Collections.unmodifiableList</code>, serta hierarki <code>KeuanganException</code> (<code>NominalTidakValidException</code>, <code>SaldoTidakCukupException</code>, <code>AsetTidakDitemukanException</code>).",
    ]:
        story.append(Paragraph(f"• {item}", styles["BulletItem"]))

    story.append(Spacer(1, 0.2 * cm))
    snippet = (
        "// Polimorfisme pada AsetInvestasi (Deposito vs ReksaDana vs Saham)\n"
        "for (AsetInvestasi aset : portofolio.getDaftarAset()) {\n"
        "    HasilProyeksiAset hasil = aset.simulasiPerubahanNilai(skenario, jumlahBulan);\n"
        "    hasilList.add(hasil);\n"
        "    if (terapkanKePortofolio) {\n"
        "        aset.terapkanNilaiBaru(hasil.getNilaiProyeksi());\n"
        "    }\n"
        "}"
    )
    story.append(Preformatted(snippet, styles["CodeBlock"]))
    story.append(Spacer(1, 0.3 * cm))

    story.append(Paragraph("4.2 Implementasi Antarmuka Aplikasi Berjalan", styles["SubTitle"]))
    story.append(make_figure("ui_01_dashboard.png", "Gambar 4.1 Tab 1 — Dashboard KPI, Grafik Portofolio & Rekomendasi Penasihat", styles, max_h=9.6 * cm))
    story.append(make_figure("ui_02_transaksi.png", "Gambar 4.2 Tab 2 — Pencatatan Transaksi Pemasukan & Pengeluaran", styles, max_h=9.6 * cm))
    story.append(make_figure("ui_03_tabungan.png", "Gambar 4.3 Tab 3 — Target Tabungan & Progres Pencapaian", styles, max_h=9.6 * cm))
    story.append(make_figure("ui_04_portofolio.png", "Gambar 4.4 Tab 4 — Manajemen Portofolio Aset Investasi", styles, max_h=9.6 * cm))
    story.append(make_figure("ui_05_simulator.png", "Gambar 4.5 Tab 5 — Kuesioner Profil Risiko & Simulator Skenario Untung/Rugi", styles, max_h=9.6 * cm))

    # ==================== BAB V (PENGUJIAN) ====================
    story.append(PageBreak())
    story.append(Paragraph("BAB V — PENGUJIAN DAN PEMBAHASAN", styles["BabTitle"]))
    story.append(Paragraph("5.1 Skenario & Hasil Pengujian Aplikasi (12 Skenario)", styles["SubTitle"]))
    story.append(
        Paragraph(
            "Pengujian dilakukan secara otomatis melalui kelas <code>finsim.test.PengujianFinSim</code> yang menjalankan "
            "<b>12 skenario pengujian fungsional, validasi aturan bisnis, exception handling, simulasi polimorfik, "
            "dan persistensi penyimpanan</b> (melebihi batas minimal 10 skenario).",
            styles["BodyJustify"],
        )
    )

    test_rows = [
        ["Kode", "Skenario Pengujian", "Input / Aksi Uji", "Hasil yang Diharapkan", "Status"],
        ["T01", "Pemasukan valid", "Saldo 1 jt + Bonus 500 rb", "Saldo menjadi Rp1.500.000", "LULUS"],
        ["T02", "Pengeluaran valid", "Saldo 1 jt - Makan 250 rb", "Saldo berkurang menjadi Rp750.000", "LULUS"],
        ["T03", "Validasi nominal <= 0", "Buat Pemasukan -100.000", "Melempar NominalTidakValidException", "LULUS"],
        ["T04", "Saldo tidak cukup", "Saldo 500 rb, keluar 1 jt", "Melempar SaldoTidakCukupException; saldo tetap", "LULUS"],
        ["T05", "Target tabungan tercapai", "Target 2 jt, alokasi 2 jt", "Status TERCAPAI (100%), saldo berkurang", "LULUS"],
        ["T06", "Beli aset investasi", "Saldo 5 jt, beli Saham 2 jt", "Saldo 3 jt, aset masuk portofolio, Net Worth tetap", "LULUS"],
        ["T07", "Pencairan aset investasi", "Cairkan Deposito nilai 1,06 jt", "Aset dihapus, saldo bertambah Rp1.060.000", "LULUS"],
        ["T08", "ID aset tidak ditemukan", "Cairkan ID 'ID-TIDAK-ADA'", "Melempar AsetTidakDitemukanException", "LULUS"],
        ["T09", "Simulasi skenario OPTIMIS", "Deposito, Reksa Dana, Saham (+18%, 12 bln)", "Return Saham > Reksa Dana > Deposito", "LULUS"],
        ["T10", "Simulasi skenario KRISIS", "Deposito & Saham (-28%, 12 bln, apply=true)", "Deposito tetap tumbuh positif; Saham turun", "LULUS"],
        ["T11", "Profil risiko & rekomendasi", "Skor (1,1,1), (2,2,2), (3,3,3) + rekom", "Menghasilkan Konservatif/Moderat/Agresif & saran", "LULUS"],
        ["T12", "Simpan & muat DataStorage", "Simpan ke .dat lalu muat ulang", "Total Net Worth & jumlah aset identik", "LULUS"],
    ]
    story.append(make_table(test_rows, [1.2 * cm, 3.8 * cm, 4.2 * cm, 5.5 * cm, 1.8 * cm], styles))

    story.append(Paragraph("5.2 Pembahasan Hasil Pengujian", styles["SubTitle"]))
    story.append(
        Paragraph(
            "Dari eksekusi suite pengujian <code>PengujianFinSim</code> setelah kompilasi akhir, seluruh <b>12 dari 12 skenario "
            "berhasil lulus (100%)</b> tanpa kegagalan. Hasil ini membuktikan bahwa seluruh aturan bisnis berjalan akurat: "
            "transaksi tidak valid tertangkap oleh custom exception sebelum merusak konsistensi saldo, polimorfisme pada "
            "<code>SimulatorInvestasi</code> memperlihatkan ketahanan Deposito saat krisis dibanding volatilitas Saham, serta "
            "data dapat disimpan dan dipulihkan utuh melalui <code>DataStorage</code>.",
            styles["BodyJustify"],
        )
    )

    # ==================== BAB VI (KESIMPULAN & SARAN) ====================
    story.append(Paragraph("BAB VI — KESIMPULAN DAN SARAN", styles["BabTitle"]))
    story.append(Paragraph("6.1 Kesimpulan", styles["SubTitle"]))
    story.append(
        Paragraph(
            "Aplikasi <b>FinSim (Personal Finance and Investment Simulator)</b> berhasil dirancang dan diimplementasikan "
            "secara sistematis dari tahap OOA, OOD, hingga OOP berbasis Java Desktop (Swing). Penerapan pilar PBO "
            "(<i>Encapsulation, Inheritance, Polymorphism, Abstraction</i>), relasi komposisi/agregasi, koleksi, "
            "<i>Exception Handling</i>, serta logika pengambilan keputusan dan simulasi investasi berjalan sesuai seluruh "
            "kebutuhan fungsional dan lulus 12 skenario pengujian.",
            styles["BodyJustify"],
        )
    )
    story.append(Paragraph("6.2 Saran Pengembangan", styles["SubTitle"]))
    story.append(
        Paragraph(
            "Pada pengembangan berikutnya, FinSim dapat diintegrasikan dengan API data pasar saham/reksa dana real-time, "
            "penambahan grafik histori portofolio multi-tahun berbasis deret waktu, serta dukungan sinkronisasi basis data SQLite/cloud.",
            styles["BodyJustify"],
        )
    )

    # ==================== DAFTAR PUSTAKA ====================
    story.append(Paragraph("DAFTAR PUSTAKA", styles["BabTitle"]))
    for ref in [
        "Booch, G., Rumbaugh, J., & Jacobson, I. (2005). <i>The Unified Modeling Language User Guide</i> (2nd ed.). Addison-Wesley.",
        "Horstmann, C. S. (2022). <i>Core Java, Volume I: Fundamentals</i> (12th ed.). Pearson.",
        "Larman, C. (2004). <i>Applying UML and Patterns: An Introduction to Object-Oriented Analysis and Design and Iterative Development</i> (3rd ed.). Prentice Hall.",
        "Oracle Corporation. (2025). <i>The Java Tutorials: Object-Oriented Programming Concepts & Swing GUI</i>. https://docs.oracle.com/javase/tutorial/",
    ]:
        story.append(Paragraph(f"• {ref}", styles["BulletItem"]))

    # ==================== LAMPIRAN ====================
    story.append(Paragraph("LAMPIRAN", styles["BabTitle"]))
    story.append(Paragraph("<b>1. Tautan Repository Source Code & Video Demo</b>", styles["SubTitle"]))
    story.append(Paragraph(f"• Repository Source Code: <code>{html.escape(cfg['repo_url'])}</code>", styles["BulletItem"]))
    story.append(Paragraph(f"• Tautan Video Demonstrasi: <code>{html.escape(cfg['link_video'])}</code>", styles["BulletItem"]))

    story.append(Paragraph("<b>2. Pembagian Tugas Anggota Kelompok</b>", styles["SubTitle"]))
    story.append(make_table(member_rows, [1.0 * cm, 3.3 * cm, 5.2 * cm, 7.0 * cm], styles))

    doc.build(story, onFirstPage=draw_header_footer, onLaterPages=draw_header_footer)
    print(f"Generated PDF: {OUT_PDF}")


if __name__ == "__main__":
    generate()
