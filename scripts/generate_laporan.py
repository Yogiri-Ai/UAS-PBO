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
    HRFlowable,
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

INK = colors.HexColor("#111827")
SLATE_HEAD = colors.HexColor("#1E293B")
ACCENT = colors.HexColor("#0F3D5E")
ROW_ALT = colors.HexColor("#F8FAFC")
BORDER = colors.HexColor("#CBD5E1")
MUTED = colors.HexColor("#475569")
CODE_BG = colors.HexColor("#F3F4F6")


def load_config():
    with open(CONFIG_PATH, "r", encoding="utf-8") as f:
        return json.load(f)


def build_styles():
    styles = getSampleStyleSheet()
    styles.add(
        ParagraphStyle(
            name="CoverLabel",
            fontName="Times-Bold",
            fontSize=14,
            leading=19,
            alignment=TA_CENTER,
            textColor=INK,
        )
    )
    styles.add(
        ParagraphStyle(
            name="CoverTitle",
            fontName="Times-Bold",
            fontSize=16.5,
            leading=23,
            alignment=TA_CENTER,
            textColor=ACCENT,
        )
    )
    styles.add(
        ParagraphStyle(
            name="CoverSub",
            fontName="Times-Roman",
            fontSize=12,
            leading=17,
            alignment=TA_CENTER,
            textColor=INK,
        )
    )
    styles.add(
        ParagraphStyle(
            name="BabNum",
            fontName="Times-Bold",
            fontSize=13,
            leading=16,
            alignment=TA_CENTER,
            textColor=INK,
            spaceBefore=4,
            spaceAfter=2,
        )
    )
    styles.add(
        ParagraphStyle(
            name="BabHeading",
            fontName="Times-Bold",
            fontSize=14,
            leading=18,
            alignment=TA_CENTER,
            textColor=ACCENT,
            spaceAfter=12,
        )
    )
    styles.add(
        ParagraphStyle(
            name="SubHeading",
            fontName="Times-Bold",
            fontSize=11.5,
            leading=16,
            spaceBefore=10,
            spaceAfter=5,
            textColor=INK,
        )
    )
    styles.add(
        ParagraphStyle(
            name="Body",
            fontName="Times-Roman",
            fontSize=11,
            leading=16,
            alignment=TA_JUSTIFY,
            spaceAfter=6,
            textColor=INK,
        )
    )
    styles.add(
        ParagraphStyle(
            name="BulletBody",
            fontName="Times-Roman",
            fontSize=10.5,
            leading=15,
            alignment=TA_JUSTIFY,
            leftIndent=16,
            firstLineIndent=-10,
            spaceAfter=4,
            textColor=INK,
        )
    )
    styles.add(
        ParagraphStyle(
            name="Caption",
            fontName="Times-Italic",
            fontSize=9.5,
            leading=13,
            alignment=TA_CENTER,
            textColor=MUTED,
            spaceBefore=4,
            spaceAfter=10,
        )
    )
    styles.add(
        ParagraphStyle(
            name="TblHead",
            fontName="Times-Bold",
            fontSize=9.5,
            leading=12.5,
            textColor=colors.white,
        )
    )
    styles.add(
        ParagraphStyle(
            name="TblCell",
            fontName="Times-Roman",
            fontSize=9.5,
            leading=13,
            textColor=INK,
        )
    )
    styles.add(
        ParagraphStyle(
            name="CodeStyle",
            fontName="Courier",
            fontSize=8.3,
            leading=11.2,
            backColor=CODE_BG,
            borderColor=BORDER,
            borderWidth=0.6,
            borderPadding=7,
            textColor=INK,
        )
    )
    return styles


def make_table(rows, col_widths, styles):
    data = []
    for idx, row in enumerate(rows):
        st = styles["TblHead"] if idx == 0 else styles["TblCell"]
        data.append([Paragraph(str(val), st) for val in row])

    tbl = Table(data, colWidths=col_widths, repeatRows=1)
    tbl.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, 0), SLATE_HEAD),
                ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, ROW_ALT]),
                ("GRID", (0, 0), (-1, -1), 0.45, BORDER),
                ("VALIGN", (0, 0), (-1, -1), "TOP"),
                ("LEFTPADDING", (0, 0), (-1, -1), 6),
                ("RIGHTPADDING", (0, 0), (-1, -1), 6),
                ("TOPPADDING", (0, 0), (-1, -1), 5),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
            ]
        )
    )
    return tbl


def make_figure(filename, caption_text, styles, max_w=15.3 * cm, max_h=12.0 * cm):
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
    canvas.setLineWidth(0.5)
    canvas.line(3.0 * cm, A4[1] - 1.75 * cm, A4[0] - 2.5 * cm, A4[1] - 1.75 * cm)
    canvas.setFont("Times-Italic", 9)
    canvas.setFillColor(MUTED)
    canvas.drawString(3.0 * cm, A4[1] - 1.55 * cm, "Laporan Project UAS Pemrograman Berorientasi Objek (Tema D16 - FinSim)")
    canvas.drawRightString(A4[0] - 2.5 * cm, A4[1] - 1.55 * cm, "Kelas G")

    canvas.line(3.0 * cm, 1.8 * cm, A4[0] - 2.5 * cm, 1.8 * cm)
    canvas.setFont("Times-Roman", 9.5)
    canvas.drawCentredString((A4[0] + 0.5 * cm) / 2.0, 1.3 * cm, str(doc.page))
    canvas.restoreState()


def generate():
    cfg = load_config()
    styles = build_styles()
    doc = SimpleDocTemplate(
        OUT_PDF,
        pagesize=A4,
        leftMargin=3.0 * cm,
        rightMargin=2.5 * cm,
        topMargin=2.3 * cm,
        bottomMargin=2.3 * cm,
        title="Laporan Project UAS PBO - FinSim (D16)",
    )

    W = 15.5 * cm
    story = []

    # ==================== HALAMAN JUDUL (GAYA AKADEMIK UNSIL) ====================
    story.append(Spacer(1, 0.5 * cm))
    story.append(Paragraph("LAPORAN PROJECT UJIAN AKHIR SEMESTER", styles["CoverLabel"]))
    story.append(Paragraph("MATA KULIAH PEMROGRAMAN BERORIENTASI OBJEK", styles["CoverLabel"]))
    story.append(Spacer(1, 0.35 * cm))
    story.append(HRFlowable(width="72%", thickness=1.2, color=ACCENT, spaceBefore=2, spaceAfter=14))

    story.append(
        Paragraph(
            "PENGEMBANGAN APLIKASI FINSIM<br/>"
            "(PERSONAL FINANCE AND INVESTMENT SIMULATOR)<br/>"
            "MENGGUNAKAN PENDEKATAN OOA, OOD, DAN OOP BERBASIS JAVA",
            styles["CoverTitle"],
        )
    )
    story.append(Spacer(1, 0.25 * cm))
    story.append(
        Paragraph(
            f"Tema Project: {cfg['kode_tema']} ({cfg['nama_tema']})<br/>"
            f"Dosen Pengampu: {cfg['dosen_pengampu']}",
            styles["CoverSub"],
        )
    )
    story.append(Spacer(1, 1.0 * cm))

    logo_path = os.path.join(DIAGRAM_DIR, "logo_unsil.png")
    if os.path.exists(logo_path):
        logo = Image(logo_path, width=4.3 * cm, height=4.3 * cm)
        logo.hAlign = "CENTER"
        story.append(logo)
        story.append(Spacer(1, 1.0 * cm))

    story.append(Paragraph(f"<b>Disusun Oleh (Kelompok Kelas {cfg['kelas']}):</b>", styles["CoverSub"]))
    story.append(Spacer(1, 0.35 * cm))

    cover_members = []
    for m in cfg["anggota"]:
        cover_members.append(
            [
                Paragraph(m["nama"], ParagraphStyle("CMN", fontName="Times-Bold", fontSize=11.5, leading=16)),
                Paragraph(f"NPM. {m['nim']}", ParagraphStyle("CMI", fontName="Times-Roman", fontSize=11.5, leading=16)),
            ]
        )
    tbl_cover = Table(cover_members, colWidths=[6.8 * cm, 4.4 * cm])
    tbl_cover.setStyle(
        TableStyle(
            [
                ("ALIGN", (0, 0), (0, -1), "LEFT"),
                ("ALIGN", (1, 0), (1, -1), "RIGHT"),
                ("TOPPADDING", (0, 0), (-1, -1), 3),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 3),
                ("LINEBELOW", (0, -1), (-1, -1), 0.5, BORDER),
                ("LINEABOVE", (0, 0), (-1, 0), 0.5, BORDER),
            ]
        )
    )
    story.append(tbl_cover)
    story.append(Spacer(1, 1.8 * cm))

    story.append(Paragraph("<b>PROGRAM STUDI INFORMATIKA</b>", styles["CoverLabel"]))
    story.append(Paragraph("<b>FAKULTAS TEKNIK</b>", styles["CoverLabel"]))
    story.append(Paragraph("<b>UNIVERSITAS SILIWANGI</b>", styles["CoverLabel"]))
    story.append(Paragraph("<b>TASIKMALAYA</b>", styles["CoverLabel"]))
    story.append(Paragraph(f"<b>{cfg['tahun_ajaran']}</b>", styles["CoverSub"]))
    story.append(PageBreak())

    # ==================== DAFTAR ISI ====================
    story.append(Paragraph("DAFTAR ISI", styles["BabHeading"]))
    toc_rows = [
        ["Bagian", "Judul Bab / Subbagian", "Halaman"],
        ["Halaman Judul", "Identitas Kelompok dan Informasi Mata Kuliah", "1"],
        ["Daftar Isi", "Susunan Bab dan Lampiran Laporan", "2"],
        ["BAB I", "Pendahuluan (Latar Belakang, Rumusan Masalah, Tujuan, Batasan)", "3"],
        ["BAB II", "Object-Oriented Analysis (OOA): Aktor, Aturan Bisnis, Kebutuhan, Use Case, Conceptual Class", "4"],
        ["BAB III", "Object-Oriented Design (OOD): Design Class, Sequence, Activity, UI & Penyimpanan Data", "9"],
        ["BAB IV", "Object-Oriented Programming (OOP): Struktur Paket, Implementasi Pilar PBO & Tampilan Aplikasi", "15"],
        ["BAB V", "Pengujian dan Pembahasan (12 Skenario Pengujian Otomatis)", "19"],
        ["BAB VI", "Kesimpulan dan Saran", "20"],
        ["Daftar Pustaka", "Referensi Perancangan UML dan Pemrograman Java", "20"],
        ["Lampiran", "Tautan Repository Source Code dan Pembagian Tugas Kelompok", "21"],
    ]
    story.append(make_table(toc_rows, [3.0 * cm, 10.8 * cm, 1.7 * cm], styles))
    story.append(PageBreak())

    # ==================== BAB I ====================
    story.append(Paragraph("BAB I", styles["BabNum"]))
    story.append(Paragraph("PENDAHULUAN", styles["BabHeading"]))

    story.append(Paragraph("1.1 Latar Belakang", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Pengelolaan keuangan pribadi sering kali hanya dilakukan secara informal tanpa pemisahan yang jelas "
            "antara uang belanja rutin, dana tabungan berjangka, dan modal investasi. Kondisi tersebut menyulitkan "
            "pengguna dalam memantau proporsi pengeluaran konsumsi terhadap penghasilan maupun mengukur seberapa "
            "siap dana darurat yang dimiliki. Selain itu, banyak pengguna yang mulai berinvestasi pada instrumen "
            "seperti deposito, reksa dana, dan saham belum memahami bagaimana perbedaan tingkat risiko tiap instrumen "
            "memengaruhi nilai portofolio ketika kondisi pasar sedang naik ataupun turun.",
            styles["Body"],
        )
    )
    story.append(
        Paragraph(
            "Menjawab kebutuhan pada tema D16 (<i>Personal Finance and Investment Simulator</i>), kelompok kami "
            "merancang dan mengimplementasikan aplikasi desktop berbasis Java bernama <b>FinSim</b>. Pengembangan "
            "dilakukan mengikuti alur <i>Object-Oriented Analysis</i> (OOA), <i>Object-Oriented Design</i> (OOD), "
            "hingga <i>Object-Oriented Programming</i> (OOP). Dengan pendekatan berorientasi objek, setiap entitas "
            "domain seperti transaksi, target tabungan, profil risiko, dan instrumen investasi dimodelkan secara "
            "terpisah sehingga mudah diuji serta dikembangkan kembali.",
            styles["Body"],
        )
    )

    story.append(Paragraph("1.2 Rumusan Masalah dan Tujuan", styles["SubHeading"]))
    for idx, item in enumerate(
        [
            "Merancang model objek yang memisahkan pengelolaan arus kas harian, target tabungan, dan portofolio investasi yang memiliki perilaku simulasi berbeda pada tiap instrumen.",
            "Menerapkan validasi aturan bisnis melalui <i>Exception Handling</i> agar transaksi dengan nominal tidak valid atau saldo tidak mencukupi tertangani dengan aman.",
            "Mengimplementasikan mekanisme evaluasi profil risiko, rekomendasi penyeimbangan portofolio, serta simulasi skenario untung dan rugi yang dapat dijalankan langsung melalui antarmuka desktop.",
        ],
        1,
    ):
        story.append(Paragraph(f"{idx}. {item}", styles["BulletBody"]))

    story.append(Paragraph("1.3 Batasan dan Asumsi Sistem", styles["SubHeading"]))
    for item in [
        "Aplikasi ditujukan untuk pengguna tunggal (<i>single-user</i>) pada platform desktop dengan mata uang Rupiah (IDR) dan penyimpanan data lokal pada folder <code>data/</code>.",
        "Pengeluaran konsumsi dibedakan dari mutasi alokasi tabungan dan pembelian investasi agar perhitungan rasio kesehatan arus kas tetap akurat.",
        "Simulasi investasi menggunakan perhitungan deterministik berbasis skenario pasar tahunan (Optimis, Moderat Naik, Stabil, Koreksi, Krisis) serta input persentase custom.",
    ]:
        story.append(Paragraph(f"• {item}", styles["BulletBody"]))

    # ==================== BAB II (OOA) ====================
    story.append(PageBreak())
    story.append(Paragraph("BAB II", styles["BabNum"]))
    story.append(Paragraph("OBJECT-ORIENTED ANALYSIS (OOA)", styles["BabHeading"]))

    story.append(Paragraph("2.1 Analisis Permasalahan dan Tujuan Pengembangan Aplikasi", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Permasalahan utama pada pengelolaan keuangan pribadi meliputi tidak terpisahnya catatan pengeluaran "
            "konsumsi dari dana tabungan maupun investasi, belum adanya evaluasi profil risiko sebelum memilih "
            "instrumen investasi, serta kesulitan melihat proyeksi keuntungan dan kerugian saat kondisi pasar berubah. "
            "Tujuan pengembangan FinSim adalah menyediakan aplikasi terstruktur yang mencatat arus kas, memantau "
            "target tabungan, menentukan profil risiko beserta rekomendasi alokasi, serta mensimulasikan perubahan "
            "nilai portofolio berdasarkan skenario pasar.",
            styles["Body"],
        )
    )

    story.append(Paragraph("2.2 Identifikasi Aktor dan Aturan Bisnis", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Berdasarkan analisis kebutuhan tema D16, terdapat satu aktor utama yaitu <b>Pengguna</b> (pemilik akun "
            "keuangan pribadi yang mencatat transaksi, mengatur target tabungan, berinvestasi, dan menjalankan simulasi) "
            "serta satu aktor sekunder yaitu <b>Penyimpanan Lokal (File System)</b> yang menangani penyimpanan dan "
            "pemuatan berkas data. Aturan bisnis yang berlaku dalam sistem dirangkum pada Tabel 2.1.",
            styles["Body"],
        )
    )
    br_rows = [
        ["Kode", "Aturan Bisnis"],
        ["BR-01", "Seluruh nominal transaksi, target tabungan, alokasi tabungan, dan modal investasi harus bernilai lebih dari 0."],
        ["BR-02", "Pengeluaran, alokasi tabungan, dan pembelian aset tidak diperbolehkan melebihi saldo utama yang tersedia."],
        ["BR-03", "Profil risiko (Konservatif, Moderat, Agresif) dihitung dari akumulasi skor kuesioner horison waktu, toleransi penurunan, dan tujuan investasi."],
        ["BR-04", "Acuan alokasi ideal portofolio: Konservatif (60% Deposito, 30% Reksa Dana, 10% Saham), Moderat (30%, 45%, 25%), dan Agresif (10%, 30%, 60%)."],
        ["BR-05", "Simulasi nilai aset berbeda menurut instrumen: Deposito memberi bunga tetap pro-rata, Reksa Dana mengikuti 45% fluktuasi pasar ditambah return bersih, dan Saham mengikuti koefisien beta dikali pasar ditambah dividen."],
        ["BR-06", "Pencairan aset investasi menghapus aset dari portofolio dan mengembalikan nilai terkini sebagai pemasukan ke saldo utama."],
        ["BR-07", "Target tabungan otomatis berubah status menjadi TERCAPAI ketika dana terkumpul sama dengan atau melebihi target nominal."],
        ["BR-08", "Setiap perubahan data disimpan otomatis ke berkas serialisasi lokal serta diekspor ke ringkasan CSV."],
    ]
    story.append(make_table(br_rows, [1.8 * cm, 13.7 * cm], styles))
    story.append(Paragraph("Tabel 2.1 Daftar Aturan Bisnis Aplikasi FinSim", styles["Caption"]))

    story.append(Paragraph("2.3 Kebutuhan Fungsional dan Nonfungsional", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Dari aturan bisnis di atas, ditetapkan 10 kebutuhan fungsional (melebihi batas minimal 8) dan "
            "4 kebutuhan nonfungsional (melebihi batas minimal 3) sebagaimana disajikan pada Tabel 2.2 dan Tabel 2.3.",
            styles["Body"],
        )
    )
    kf_rows = [
        ["Kode", "Kebutuhan Fungsional"],
        ["KF-01", "Sistem dapat mengelola data profil pengguna serta mengevaluasi profil risiko melalui kuesioner."],
        ["KF-02", "Sistem dapat mencatat transaksi pemasukan dan pengeluaran beserta kategori, deskripsi, dan metode."],
        ["KF-03", "Sistem dapat menampilkan riwayat transaksi, memfilter berdasarkan jenis, serta mencari berdasarkan kata kunci."],
        ["KF-04", "Sistem dapat membuat target tabungan baru, mengalokasikan saldo ke target, dan menampilkan progres persentase."],
        ["KF-05", "Sistem dapat membeli dan menyimpan aset investasi berupa Deposito, Reksa Dana, dan Saham."],
        ["KF-06", "Sistem dapat mencairkan aset investasi terpilih sehingga nilai terkininya kembali ke saldo utama."],
        ["KF-07", "Sistem dapat menganalisis rasio konsumsi, dana darurat, dan kesesuaian portofolio untuk menghasilkan rekomendasi."],
        ["KF-08", "Sistem dapat mensimulasikan perubahan nilai investasi pada skenario untung, stabil, rugi, krisis, maupun custom."],
        ["KF-09", "Sistem dapat menghitung Total Kekayaan Bersih (saldo utama + total tabungan + nilai investasi) secara real-time."],
        ["KF-10", "Sistem dapat menyimpan dan memuat kembali seluruh data keuangan ke penyimpanan lokal serta mengekspor CSV."],
    ]
    story.append(make_table(kf_rows, [1.8 * cm, 13.7 * cm], styles))
    story.append(Paragraph("Tabel 2.2 Daftar Kebutuhan Fungsional", styles["Caption"]))

    knf_rows = [
        ["Kode", "Kategori", "Kebutuhan Nonfungsional"],
        ["KNF-01", "Usability", "Antarmuka desktop berbasis Swing dilengkapi navigasi sidebar, kartu KPI, grafik donut, dan grafik perbandingan simulasi."],
        ["KNF-02", "Reliability", "Validasi angka, saldo, dan keberadaan data ditangani melalui custom exception sehingga aplikasi tidak mengalami crash."],
        ["KNF-03", "Portability", "Berjalan pada lingkungan Java SE (JDK 17/23) tanpa memerlukan instalasi server basis data terpisah."],
        ["KNF-04", "Maintainability", "Kode sumber dipecah ke paket model, exception, service, storage, ui, dan test sesuai tanggung jawab masing-masing."],
    ]
    story.append(make_table(knf_rows, [1.8 * cm, 2.8 * cm, 10.9 * cm], styles))
    story.append(Paragraph("Tabel 2.3 Daftar Kebutuhan Nonfungsional", styles["Caption"]))

    story.append(PageBreak())
    story.append(Paragraph("2.4 Use Case Diagram dan Use Case Scenario", styles["SubHeading"]))
    story.append(make_figure("01_UseCase_Diagram.png", "Gambar 2.1 Use Case Diagram Sistem FinSim", styles, max_h=12.5 * cm))

    uc_rows = [
        ["Use Case", "Aktor & Prakondisi", "Alur Utama, Eksepsi, dan Pascakondisi"],
        [
            "UC-01\nMengatur Profil & Profil Risiko",
            "Aktor: Pengguna.\nPrakondisi: Pengguna membuka halaman Simulator & Risiko.",
            "1. Pengguna memilih jawaban pada 3 pertanyaan kuesioner (horison waktu, toleransi turun, tujuan).\n"
            "2. Pengguna menekan tombol Hitung & Terapkan Profil Risiko.\n"
            "3. Sistem menjumlahkan skor (3 sampai 9) dan menetapkan Konservatif, Moderat, atau Agresif.\n"
            "Pascakondisi: Profil risiko tersimpan dan daftar rekomendasi pada Dashboard diperbarui."
        ],
        [
            "UC-02\nMencatat Transaksi Keuangan",
            "Aktor: Pengguna.\nPrakondisi: Pengguna berada pada halaman Transaksi.",
            "1. Pengguna memilih Pemasukan atau Pengeluaran lalu mengisi kategori, deskripsi, nominal, dan detail.\n"
            "2. Sistem memvalidasi format angka dan memastikan nominal lebih dari 0.\n"
            "3. Khusus pengeluaran, sistem memastikan saldo utama mencukupi.\n"
            "4. Sistem memperbarui saldo, menambah riwayat transaksi, dan menyimpan ke berkas lokal.\n"
            "Alternatif: Jika nominal <= 0 dilempar NominalTidakValidException; jika saldo kurang dilempar SaldoTidakCukupException."
        ],
        [
            "UC-04\nMembeli Aset Investasi",
            "Aktor: Pengguna.\nPrakondisi: Saldo utama mencukupi modal pembelian.",
            "1. Pengguna memilih jenis instrumen (Deposito, Reksa Dana, atau Saham) pada halaman Portofolio.\n"
            "2. Pengguna mengisi nama aset, modal awal, dan parameter spesifik instrumen.\n"
            "3. Sistem mencatat pengeluaran kategori Investasi, memotong saldo utama, dan menambah aset ke portofolio.\n"
            "Alternatif: Jika modal melebihi saldo, transaksi ditolak dengan peringatan SaldoTidakCukupException."
        ],
        [
            "UC-07\nMenjalankan Simulasi Untung/Rugi",
            "Aktor: Pengguna.\nPrakondisi: Portofolio memiliki minimal satu aset investasi.",
            "1. Pengguna memilih skenario pasar (Optimis, Moderat Naik, Stabil, Koreksi, Krisis, atau Custom %) dan durasi bulan.\n"
            "2. Pengguna menentukan apakah hasil simulasi sekadar ditampilkan atau diterapkan ke nilai portofolio.\n"
            "3. Sistem menghitung proyeksi tiap aset secara polimorfik lalu menampilkan tabel dan grafik perbandingan.\n"
            "Pascakondisi: Jika opsi terapkan aktif, nilaiSekarang setiap aset diperbarui dan disimpan."
        ],
    ]
    story.append(make_table(uc_rows, [3.1 * cm, 3.8 * cm, 8.6 * cm], styles))
    story.append(Paragraph("Tabel 2.4 Spesifikasi Empat Use Case Scenario Utama", styles["Caption"]))

    story.append(Paragraph("2.5 Identifikasi Objek dan Conceptual Class Diagram", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Dari skenario penggunaan di atas, objek domain yang teridentifikasi adalah <i>Pengguna</i>, "
            "<i>DompetKeuangan</i>, <i>Transaksi</i> (dengan spesialisasi <i>Pemasukan</i> dan <i>Pengeluaran</i>), "
            "<i>TargetTabungan</i>, <i>PortofolioInvestasi</i>, <i>AsetInvestasi</i> (dengan spesialisasi "
            "<i>Deposito</i>, <i>ReksaDana</i>, dan <i>Saham</i>), <i>PenasihatInvestasi</i>, serta <i>SimulatorInvestasi</i>. "
            "Hubungan antar kelas konseptual tersebut digambarkan pada Gambar 2.2.",
            styles["Body"],
        )
    )
    story.append(make_figure("02_Conceptual_Class_Diagram.png", "Gambar 2.2 Conceptual Class Diagram (OOA) FinSim", styles, max_h=12.0 * cm))

    # ==================== BAB III (OOD) ====================
    story.append(PageBreak())
    story.append(Paragraph("BAB III", styles["BabNum"]))
    story.append(Paragraph("OBJECT-ORIENTED DESIGN (OOD)", styles["BabHeading"]))

    story.append(Paragraph("3.1 Design Class Diagram", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Pada tahap desain, kelas konseptual diturunkan menjadi rancangan teknis lengkap dengan struktur paket, "
            "modifier akses (<code>+</code> public, <code>-</code> private, <code>#</code> protected), tipe data, "
            "method operasional, interface <code>Simulatable</code>, enum <code>ProfilRisiko</code> dan "
            "<code>SkenarioPasar</code>, kelas persistensi <code>DataStorage</code>, serta hierarki custom exception. "
            "Rancangan ini mencakup 18 kelas, interface, dan enum yang saling berelasi seperti tampak pada Gambar 3.1.",
            styles["Body"],
        )
    )
    story.append(make_figure("03_Design_Class_Diagram.png", "Gambar 3.1 Design Class Diagram (OOD) Aplikasi FinSim", styles, max_h=14.2 * cm))

    story.append(Paragraph("3.2 Perancangan Atribut, Method, Visibility, dan Relasi", styles["SubHeading"]))
    class_rows = [
        ["Kelas / Interface", "Atribut & Visibility", "Method Utama & Hubungan Antarkelas"],
        ["Pengguna", "- nama, - usia, - penghasilanBulanan, - profilRisiko, - dompet, - portofolio", "+ beliAsetInvestasi(), + jualAsetInvestasi(), + getTotalKekayaanBersih(). Komposisi (1..1) terhadap DompetKeuangan dan PortofolioInvestasi; asosiasi ke ProfilRisiko."],
        ["DompetKeuangan", "- saldoUtama, - daftarTransaksi, - daftarTabungan", "+ tambahTransaksi(), + alokasiKeTabungan(), + getTotalPengeluaranKonsumsi(), + getTotalTabungan(). Komposisi terhadap Transaksi dan agregasi terhadap TargetTabungan."],
        ["Transaksi (Abstract)", "# idTransaksi, # tanggal, # kategori, # deskripsi, # nominal", "+ abstract getJenis(), + abstract hitungDampakSaldo(). Diwarisi oleh Pemasukan dan Pengeluaran."],
        ["PortofolioInvestasi", "- daftarAset : List<AsetInvestasi>", "+ tambahAset(), + cariAset(), + cairkanAset(), + getKomposisiPerJenis(). Agregasi terhadap AsetInvestasi."],
        ["AsetInvestasi (Abstract) & Simulatable", "# idAset, # namaAset, # modalAwal, # nilaiSekarang, # tanggalBeli", "+ simulasiPerubahanNilai(), + simulasiCustom(), # abstract hitungRasioReturn(). Diwarisi oleh Deposito, ReksaDana, dan Saham."],
        ["PenasihatInvestasi & SimulatorInvestasi", "Kelas layanan (stateless service)", "+ evaluasiProfilRisiko(), + buatRekomendasiDetail(), + jalankanSimulasi(). Dependensi terhadap Pengguna dan PortofolioInvestasi."],
        ["DataStorage", "- filePath : Path, - csvSummaryPath : Path", "+ simpanPengguna(), + muatPengguna(), + eksporRingkasanCsv(). Menyimpan objek pengguna secara persisten."],
    ]
    story.append(make_table(class_rows, [3.4 * cm, 5.1 * cm, 7.0 * cm], styles))
    story.append(Paragraph("Tabel 3.1 Ringkasan Spesifikasi Kelas dan Relasi", styles["Caption"]))

    story.append(PageBreak())
    story.append(Paragraph("3.3 Sequence Diagram", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Untuk memodelkan interaksi antar objek berdasarkan urutan waktu, dirancang tiga Sequence Diagram yang "
            "mewakili fitur pencatatan transaksi, pembelian aset investasi, dan simulasi proyeksi untung/rugi.",
            styles["Body"],
        )
    )
    story.append(make_figure("04_Sequence_Transaksi_Keuangan.png", "Gambar 3.2 Sequence Diagram Pencatatan Transaksi dan Validasi Saldo", styles, max_h=10.0 * cm))
    story.append(make_figure("05_Sequence_Beli_Aset_Investasi.png", "Gambar 3.3 Sequence Diagram Pembelian Aset Investasi", styles, max_h=10.0 * cm))
    story.append(make_figure("06_Sequence_Simulasi_Investasi.png", "Gambar 3.4 Sequence Diagram Simulasi Perubahan Nilai Investasi", styles, max_h=10.0 * cm))

    story.append(PageBreak())
    story.append(Paragraph("3.4 Activity Diagram", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Alur kerja sistem antara pengguna dan aplikasi digambarkan melalui dua Activity Diagram berikut: "
            "alur pengelolaan transaksi beserta alokasi target tabungan (Gambar 3.5) serta alur penentuan profil "
            "risiko dan simulasi investasi (Gambar 3.6).",
            styles["Body"],
        )
    )
    story.append(make_figure("07_Activity_Pengelolaan_Keuangan_Tabungan.png", "Gambar 3.5 Activity Diagram Transaksi Keuangan dan Target Tabungan", styles, max_h=10.2 * cm))
    story.append(make_figure("08_Activity_Profil_Risiko_dan_Simulasi.png", "Gambar 3.6 Activity Diagram Evaluasi Profil Risiko dan Simulasi Investasi", styles, max_h=10.2 * cm))

    story.append(Paragraph("3.5 Perancangan Antarmuka dan Penyimpanan Data", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Antarmuka dirancang dengan pola navigasi sidebar di sisi kiri dan area kerja dinamis di sisi kanan "
            "(berbasis <code>CardLayout</code>) yang memuat empat kartu KPI ringkas di bagian atas serta lima halaman "
            "utama: Dashboard, Transaksi, Target Tabungan, Portofolio, dan Simulator & Risiko. Visualisasi grafik "
            "menggunakan <code>Graphics2D</code> (grafik donut portofolio, bar alokasi aktual terhadap target ideal, "
            "dan grafik batang perbandingan simulasi).",
            styles["Body"],
        )
    )
    story.append(
        Paragraph(
            "Untuk persistensi data, kelas <code>DataStorage</code> menyimpan seluruh graf objek <code>Pengguna</code> "
            "(termasuk koleksi transaksi, target tabungan, dan portofolio aset) ke berkas biner "
            "<code>data/finsim_data.dat</code> menggunakan <i>Java Object Serialization</i>. Setiap kali penyimpanan "
            "dijalankan, sistem juga mengekspor salinan terbaca manusia ke berkas <code>data/ringkasan_keuangan.csv</code>.",
            styles["Body"],
        )
    )

    # ==================== BAB IV (OOP) ====================
    story.append(PageBreak())
    story.append(Paragraph("BAB IV", styles["BabNum"]))
    story.append(Paragraph("OBJECT-ORIENTED PROGRAMMING (OOP)", styles["BabHeading"]))

    story.append(Paragraph("4.1 Struktur Paket dan Implementasi Pilar PBO", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Aplikasi diimplementasikan menggunakan <b>Java SE 23</b> dan dibagi ke dalam tujuh paket: "
            "<code>finsim.model</code>, <code>finsim.exception</code>, <code>finsim.service</code>, "
            "<code>finsim.storage</code>, <code>finsim.ui</code>, <code>finsim.app</code>, serta "
            "<code>finsim.test</code>. Penerapan seluruh konsep pemrograman berorientasi objek meliputi:",
            styles["Body"],
        )
    )
    for item in [
        "<b>Class, Object, Constructor, dan Encapsulation:</b> Atribut penting seperti <code>saldoUtama</code>, <code>nominal</code>, dan <code>modalAwal</code> disembunyikan dengan modifier <code>private</code>/<code>protected</code> serta divalidasi pada constructor dan setter.",
        "<b>Abstraction dan Inheritance:</b> Kelas abstrak <code>Transaksi</code> diturunkan menjadi <code>Pemasukan</code> dan <code>Pengeluaran</code>; kelas abstrak <code>AsetInvestasi</code> mengimplementasikan interface <code>Simulatable</code> lalu diturunkan menjadi <code>Deposito</code>, <code>ReksaDana</code>, dan <code>Saham</code>.",
        "<b>Polymorphism:</b> Method <code>hitungDampakSaldo()</code> mengembalikan nilai positif pada <code>Pemasukan</code> dan negatif pada <code>Pengeluaran</code>. Sementara itu, method <code>hitungRasioReturn()</code> di-override pada masing-masing subclass investasi untuk menghasilkan proyeksi sesuai profil risikonya.",
        "<b>Association, Aggregation, dan Composition:</b> <code>Pengguna</code> memiliki relasi komposisi terhadap <code>DompetKeuangan</code> dan <code>PortofolioInvestasi</code>, sedangkan <code>PortofolioInvestasi</code> mengagregasi koleksi <code>AsetInvestasi</code>.",
        "<b>Exception Handling dan Collection:</b> Menggunakan <code>ArrayList</code>, <code>LinkedHashMap</code>, <code>Collections.unmodifiableList()</code>, serta empat kelas exception turunan <code>KeuanganException</code>.",
    ]:
        story.append(Paragraph(f"• {item}", styles["BulletBody"]))

    story.append(Spacer(1, 0.2 * cm))
    story.append(Paragraph("<b>Cuplikan 1 — Penerapan Polymorphism pada AsetInvestasi (Deposito & Saham):</b>", styles["Body"]))
    code1 = (
        "// Pada kelas Deposito.java (risiko rendah, bunga tetap pro-rata)\n"
        "@Override\n"
        "protected double hitungRasioReturn(double perubahanPasarDesimal, int jumlahBulan) {\n"
        "    return bungaTahunan * (jumlahBulan / 12.0);\n"
        "}\n\n"
        "// Pada kelas Saham.java (risiko tinggi, dipengaruhi koefisien beta + dividen)\n"
        "@Override\n"
        "protected double hitungRasioReturn(double perubahanPasarDesimal, int jumlahBulan) {\n"
        "    double dampakPasar = koefisienBeta * perubahanPasarDesimal;\n"
        "    double dividen = dividenYieldTahunan * (jumlahBulan / 12.0);\n"
        "    return dampakPasar + dividen;\n"
        "}"
    )
    story.append(Preformatted(code1, styles["CodeStyle"]))
    story.append(Spacer(1, 0.25 * cm))

    story.append(Paragraph("<b>Cuplikan 2 — Validasi Saldo dan Custom Exception pada DompetKeuangan:</b>", styles["Body"]))
    code2 = (
        "public void tambahTransaksi(Transaksi transaksi)\n"
        "        throws SaldoTidakCukupException, NominalTidakValidException {\n"
        "    if (transaksi == null) {\n"
        "        throw new NominalTidakValidException(\"Objek transaksi tidak boleh null.\");\n"
        "    }\n"
        "    double dampak = transaksi.hitungDampakSaldo();\n"
        "    if (dampak < 0 && (saldoUtama + dampak) < 0) {\n"
        "        throw new SaldoTidakCukupException(saldoUtama, -dampak);\n"
        "    }\n"
        "    saldoUtama += dampak;\n"
        "    daftarTransaksi.add(transaksi);\n"
        "}"
    )
    story.append(Preformatted(code2, styles["CodeStyle"]))

    story.append(PageBreak())
    story.append(Paragraph("4.2 Hasil Implementasi Antarmuka Aplikasi", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Berikut merupakan tangkapan layar lima halaman utama aplikasi FinSim saat dijalankan pada Java SE 23.",
            styles["Body"],
        )
    )
    story.append(make_figure("ui_01_dashboard.png", "Gambar 4.1 Halaman Dashboard: Kartu KPI, Grafik Donut Portofolio & Analisis Keuangan", styles, max_h=9.3 * cm))
    story.append(make_figure("ui_02_transaksi.png", "Gambar 4.2 Halaman Transaksi: Form Pencatatan, Filter Jenis, dan Pencarian Riwayat", styles, max_h=9.3 * cm))
    story.append(make_figure("ui_03_tabungan.png", "Gambar 4.3 Halaman Target Tabungan: Alokasi Saldo dan Progres Pencapaian", styles, max_h=9.3 * cm))
    story.append(make_figure("ui_04_portofolio.png", "Gambar 4.4 Halaman Portofolio Investasi: Pembelian dan Pencairan Aset", styles, max_h=9.3 * cm))
    story.append(make_figure("ui_05_simulator.png", "Gambar 4.5 Halaman Simulator & Risiko: Kuesioner Profil Risiko dan Grafik Proyeksi", styles, max_h=9.3 * cm))

    # ==================== BAB V (PENGUJIAN) ====================
    story.append(PageBreak())
    story.append(Paragraph("BAB V", styles["BabNum"]))
    story.append(Paragraph("PENGUJIAN DAN PEMBAHASAN", styles["BabHeading"]))

    story.append(Paragraph("5.1 Skenario dan Hasil Pengujian", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Pengujian fungsional dan validasi aturan bisnis dijalankan melalui program pengujian otomatis "
            "<code>finsim.test.PengujianFinSim</code> yang mencakup 12 skenario uji (melebihi batas minimal 10 skenario). "
            "Rincian skenario beserta hasil pengujian disajikan pada Tabel 5.1.",
            styles["Body"],
        )
    )

    test_rows = [
        ["Kode", "Skenario Pengujian", "Input / Langkah Uji", "Hasil yang Diharapkan", "Status"],
        ["T01", "Pemasukan valid", "Saldo 1 jt + Bonus 500 rb", "Saldo bertambah menjadi Rp1.500.000", "LULUS"],
        ["T02", "Pengeluaran valid", "Saldo 1 jt - Makan 250 rb", "Saldo berkurang menjadi Rp750.000", "LULUS"],
        ["T03", "Validasi nominal <= 0", "Buat Pemasukan Rp-100.000", "Melempar NominalTidakValidException", "LULUS"],
        ["T04", "Saldo tidak mencukupi", "Saldo 500 rb, keluar 1 jt", "Melempar SaldoTidakCukupException; saldo tetap", "LULUS"],
        ["T05", "Target tabungan tercapai", "Target 2 jt, alokasi 2 jt", "Status menjadi TERCAPAI (100%)", "LULUS"],
        ["T06", "Pembelian aset investasi", "Saldo 5 jt, beli Saham 2 jt", "Saldo 3 jt, 1 aset tercatat, Net Worth tetap 5 jt", "LULUS"],
        ["T07", "Pencairan aset investasi", "Cairkan Deposito Rp1.060.000", "Aset dihapus, saldo bertambah Rp1.060.000", "LULUS"],
        ["T08", "ID aset tidak ada", "Cairkan ID 'ID-TIDAK-ADA'", "Melempar AsetTidakDitemukanException", "LULUS"],
        ["T09", "Simulasi skenario OPTIMIS", "Deposito, RD, Saham (+18%, 12 bln)", "Proyeksi Saham > Reksa Dana > Deposito", "LULUS"],
        ["T10", "Simulasi skenario KRISIS", "Deposito & Saham (-28%, 12 bln, apply)", "Deposito tetap tumbuh; Saham turun & tersimpan", "LULUS"],
        ["T11", "Profil risiko & rekomendasi", "Skor (1,1,1), (2,2,2), (3,3,3) + cek konsumsi", "Profil tepat, konsumsi terpisah dari mutasi aset", "LULUS"],
        ["T12", "Persistensi DataStorage", "Simpan ke berkas .dat lalu muat ulang", "Total Net Worth dan jumlah aset identik", "LULUS"],
    ]
    story.append(make_table(test_rows, [1.2 * cm, 3.6 * cm, 4.0 * cm, 5.1 * cm, 1.6 * cm], styles))
    story.append(Paragraph("Tabel 5.1 Hasil Eksekusi 12 Skenario Pengujian Otomatis", styles["Caption"]))

    story.append(Paragraph("5.2 Pembahasan Hasil Pengujian", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Seluruh 12 skenario pengujian yang dijalankan setelah kompilasi akhir berhasil lulus 100% (12 LULUS, 0 GAGAL). "
            "Pada skenario T03, T04, dan T08 terbukti bahwa mekanisme custom exception berhasil menolak input tidak valid "
            "sebelum memodifikasi saldo ataupun koleksi aset. Pada pengujian polimorfisme T09 dan T10 terlihat perbedaan "
            "karakter risiko instrumen secara nyata: saat pasar optimis (+18%/tahun), saham memberikan imbal hasil tertinggi "
            "diikuti reksa dana dan deposito; sebaliknya saat krisis (-28%/tahun), deposito tetap memberi imbal hasil positif "
            "sementara saham mengalami koreksi tajam. Pemisahan perhitungan pengeluaran konsumsi dari mutasi investasi pada "
            "T11 juga memastikan rekomendasi arus kas tetap akurat.",
            styles["Body"],
        )
    )

    # ==================== BAB VI ====================
    story.append(Paragraph("BAB VI", styles["BabNum"]))
    story.append(Paragraph("KESIMPULAN DAN SARAN", styles["BabHeading"]))

    story.append(Paragraph("6.1 Kesimpulan", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Berdasarkan tahapan analisis, perancangan, implementasi, dan pengujian yang telah dilakukan, aplikasi "
            "<b>FinSim (Personal Finance and Investment Simulator)</b> berhasil dibangun menggunakan bahasa Java dan "
            "antarmuka Swing. Seluruh konsep PBO mulai dari <i>Encapsulation</i>, <i>Abstraction</i>, <i>Inheritance</i>, "
            "<i>Polymorphism</i>, relasi komposisi dan agregasi, <i>Collection</i>, hingga <i>Exception Handling</i> "
            "telah diterapkan secara konsisten dan terverifikasi lulus pada 12 skenario pengujian.",
            styles["Body"],
        )
    )
    story.append(Paragraph("6.2 Saran", styles["SubHeading"]))
    story.append(
        Paragraph(
            "Untuk pengembangan lebih lanjut, aplikasi dapat dilengkapi integrasi data harga pasar saham/reksa dana "
            "secara langsung melalui API publik, penambahan fitur ekspor laporan PDF dari dalam aplikasi, serta "
            "dukungan basis data relasional (SQLite) untuk pencatatan transaksi jangka panjang multi-tahun.",
            styles["Body"],
        )
    )

    # ==================== DAFTAR PUSTAKA ====================
    story.append(Spacer(1, 0.3 * cm))
    story.append(Paragraph("DAFTAR PUSTAKA", styles["BabHeading"]))
    for ref in [
        "Booch, G., Rumbaugh, J., & Jacobson, I. (2005). <i>The Unified Modeling Language User Guide</i> (2nd ed.). Boston: Addison-Wesley.",
        "Horstmann, C. S. (2022). <i>Core Java, Volume I: Fundamentals</i> (12th ed.). Hoboken: Pearson Education.",
        "Larman, C. (2004). <i>Applying UML and Patterns: An Introduction to Object-Oriented Analysis and Design and Iterative Development</i> (3rd ed.). Upper Saddle River: Prentice Hall.",
        "Oracle Corporation. (2025). <i>The Java Tutorials: Object-Oriented Programming Concepts and Creating a GUI With Swing</i>. https://docs.oracle.com/javase/tutorial/",
    ]:
        story.append(Paragraph(f"• {ref}", styles["BulletBody"]))

    # ==================== LAMPIRAN ====================
    story.append(PageBreak())
    story.append(Paragraph("LAMPIRAN", styles["BabHeading"]))

    story.append(Paragraph("1. Tautan Repository Source Code", styles["SubHeading"]))
    story.append(Paragraph(f"• Repository Source Code (GitHub): <code>{html.escape(cfg['repo_url'])}</code>", styles["BulletBody"]))

    story.append(Paragraph("2. Pembagian Tugas Anggota Kelompok", styles["SubHeading"]))
    member_rows = [["No", "NPM", "Nama Lengkap", "Pembagian Tugas"]]
    for i, m in enumerate(cfg["anggota"], 1):
        member_rows.append([str(i), m["nim"], m["nama"], m["peran"]])
    story.append(make_table(member_rows, [1.0 * cm, 3.2 * cm, 4.6 * cm, 6.7 * cm], styles))
    story.append(Paragraph("Tabel L.1 Pembagian Tugas Kelompok Kelas G (Tema D16)", styles["Caption"]))

    doc.build(story, onFirstPage=draw_header_footer, onLaterPages=draw_header_footer)
    print(f"Generated academic PDF: {OUT_PDF}")


if __name__ == "__main__":
    generate()
