import json
import os
from PIL import Image as PILImage
from pptx import Presentation
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.util import Inches, Pt

BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CONFIG_PATH = os.path.join(BASE_DIR, "kelompok_config.json")
DIAGRAM_DIR = os.path.join(BASE_DIR, "diagrams")
OUT_PPTX = os.path.join(BASE_DIR, "02_Slide_Presentasi.pptx")

NAVY = RGBColor(15, 23, 42)
BLUE = RGBColor(37, 99, 235)
DARK_BLUE = RGBColor(30, 58, 138)
BG_LIGHT = RGBColor(241, 245, 249)
WHITE = RGBColor(255, 255, 255)
TEXT_DARK = RGBColor(15, 23, 42)
TEXT_MUTED = RGBColor(71, 85, 105)
GREEN = RGBColor(22, 163, 74)
BORDER = RGBColor(203, 213, 225)


def load_config():
    with open(CONFIG_PATH, "r", encoding="utf-8") as f:
        return json.load(f)


def set_slide_bg(slide, color):
    bg = slide.background
    fill = bg.fill
    fill.solid()
    fill.fore_color.rgb = color


def add_header(slide, title_text, subtitle_text, page_num):
    bar = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), Inches(13.333), Inches(1.05))
    bar.fill.solid()
    bar.fill.fore_color.rgb = NAVY
    bar.line.fill.background()

    accent = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0), Inches(1.05), Inches(13.333), Inches(0.06))
    accent.fill.solid()
    accent.fill.fore_color.rgb = BLUE
    accent.line.fill.background()

    tb = slide.shapes.add_textbox(Inches(0.55), Inches(0.14), Inches(11.0), Inches(0.85))
    tf = tb.text_frame
    tf.word_wrap = True
    p1 = tf.paragraphs[0]
    p1.text = title_text
    p1.font.name = "Calibri"
    p1.font.size = Pt(24)
    p1.font.bold = True
    p1.font.color.rgb = WHITE

    p2 = tf.add_paragraph()
    p2.text = subtitle_text
    p2.font.name = "Calibri"
    p2.font.size = Pt(12.5)
    p2.font.color.rgb = RGBColor(191, 219, 254)

    pg = slide.shapes.add_textbox(Inches(12.0), Inches(0.32), Inches(0.9), Inches(0.4))
    pgf = pg.text_frame
    pp = pgf.paragraphs[0]
    pp.alignment = PP_ALIGN.RIGHT
    pp.text = f"{page_num} / 13"
    pp.font.name = "Calibri"
    pp.font.size = Pt(12)
    pp.font.bold = True
    pp.font.color.rgb = RGBColor(148, 163, 184)


def add_card(slide, left, top, width, height, title=None, border_color=BORDER):
    card = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left, top, width, height)
    card.adjustments[0] = 0.03
    card.fill.solid()
    card.fill.fore_color.rgb = WHITE
    card.line.color.rgb = border_color
    card.line.width = Pt(1)

    if title:
        tb = slide.shapes.add_textbox(left + Inches(0.2), top + Inches(0.12), width - Inches(0.4), Inches(0.4))
        tf = tb.text_frame
        tf.word_wrap = True
        p = tf.paragraphs[0]
        p.text = title
        p.font.name = "Calibri"
        p.font.size = Pt(15)
        p.font.bold = True
        p.font.color.rgb = DARK_BLUE
    return card


def add_bullets(slide, left, top, width, height, items, font_size=13.5):
    tb = slide.shapes.add_textbox(left, top, width, height)
    tf = tb.text_frame
    tf.word_wrap = True
    for i, item in enumerate(items):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.text = f"• {item}"
        p.font.name = "Calibri"
        p.font.size = Pt(font_size)
        p.font.color.rgb = TEXT_DARK
        p.space_after = Pt(7)


def add_image_fit(slide, filename, left, top, max_w, max_h):
    path = os.path.join(DIAGRAM_DIR, filename)
    with PILImage.open(path) as im:
        w_px, h_px = im.size
    ratio = min(max_w / w_px, max_h / h_px)
    w = w_px * ratio
    h = h_px * ratio
    x = left + (max_w - w) / 2
    y = top + (max_h - h) / 2
    slide.shapes.add_picture(path, x, y, width=w, height=h)


def generate():
    cfg = load_config()
    prs = Presentation()
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)
    blank = prs.slide_layouts[6]

    # ==================== SLIDE 1: COVER ====================
    s1 = prs.slides.add_slide(blank)
    set_slide_bg(s1, NAVY)

    pill = s1.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(0.85), Inches(4.5), Inches(0.48))
    pill.adjustments[0] = 0.5
    pill.fill.solid()
    pill.fill.fore_color.rgb = BLUE
    pill.line.fill.background()
    ptf = pill.text_frame
    pp = ptf.paragraphs[0]
    pp.alignment = PP_ALIGN.CENTER
    pp.text = f"UAS PEMROGRAMAN BERORIENTASI OBJEK | KELAS {cfg['kelas']}"
    pp.font.name = "Calibri"
    pp.font.size = Pt(12)
    pp.font.bold = True
    pp.font.color.rgb = WHITE

    tb = s1.shapes.add_textbox(Inches(0.8), Inches(1.55), Inches(11.7), Inches(1.8))
    tf = tb.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = f"{cfg['nama_aplikasi']} — {cfg['nama_tema']}"
    p.font.name = "Calibri"
    p.font.size = Pt(38)
    p.font.bold = True
    p.font.color.rgb = WHITE

    p2 = tf.add_paragraph()
    p2.text = f"Tema {cfg['kode_tema']} | Pendekatan OOA, OOD & OOP Berbasis Java Desktop (Swing)"
    p2.font.name = "Calibri"
    p2.font.size = Pt(18)
    p2.font.color.rgb = RGBColor(147, 197, 253)

    # Identitas Kelompok Card
    card_id = s1.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(3.75), Inches(11.7), Inches(2.5))
    card_id.adjustments[0] = 0.04
    card_id.fill.solid()
    card_id.fill.fore_color.rgb = RGBColor(30, 41, 59)
    card_id.line.color.rgb = BLUE
    card_id.line.width = Pt(1.2)

    tb_id = s1.shapes.add_textbox(Inches(1.1), Inches(3.92), Inches(11.1), Inches(2.2))
    tf_id = tb_id.text_frame
    tf_id.word_wrap = True
    ph = tf_id.paragraphs[0]
    ph.text = f"Anggota Kelompok (Kelas {cfg['kelas']}) — Dosen Pengampu: {cfg['dosen_pengampu']}"
    ph.font.name = "Calibri"
    ph.font.size = Pt(15)
    ph.font.bold = True
    ph.font.color.rgb = RGBColor(191, 219, 254)
    ph.space_after = Pt(10)

    for m in cfg["anggota"]:
        pm = tf_id.add_paragraph()
        pm.text = f"• {m['nim']} — {m['nama']}"
        pm.font.name = "Calibri"
        pm.font.size = Pt(15)
        pm.font.color.rgb = WHITE
        pm.space_after = Pt(6)

    foot = s1.shapes.add_textbox(Inches(0.8), Inches(6.6), Inches(11.7), Inches(0.45))
    pf = foot.text_frame.paragraphs[0]
    pf.text = f"{cfg['institusi']} | {cfg['tahun_ajaran']}"
    pf.font.name = "Calibri"
    pf.font.size = Pt(13)
    pf.font.color.rgb = RGBColor(148, 163, 184)

    # ==================== SLIDE 2: PERMASALAHAN & TUJUAN ====================
    s2 = prs.slides.add_slide(blank)
    set_slide_bg(s2, BG_LIGHT)
    add_header(s2, "Latar Belakang, Permasalahan & Tujuan", "Tahap 1 — Object-Oriented Analysis (OOA)", 2)

    add_card(s2, Inches(0.55), Inches(1.4), Inches(5.9), Inches(5.6), "Permasalahan yang Dihadapi", RGBColor(220, 38, 38))
    add_bullets(s2, Inches(0.8), Inches(2.05), Inches(5.4), Inches(4.7), [
        "Arus kas pribadi (pemasukan vs pengeluaran) sering tidak tercatat terstruktur sehingga sulit dievaluasi.",
        "Dana darurat/tabungan sering tercampur dengan uang belanja harian dan tidak memiliki target progres yang jelas.",
        "Investor pemula belum memahami kesesuaian instrumen investasi (Deposito, Reksa Dana, Saham) dengan profil risiko masing-masing.",
        "Sulit memperkirakan dampak fluktuasi pasar (skenario untung maupun krisis/rugi) terhadap nilai total portofolio."
    ], font_size=15)

    add_card(s2, Inches(6.85), Inches(1.4), Inches(5.9), Inches(5.6), "Solusi & Tujuan Aplikasi FinSim", GREEN)
    add_bullets(s2, Inches(7.1), Inches(2.05), Inches(5.4), Inches(4.7), [
        "Membangun sistem keuangan terpadu berbasis OOP untuk mencatat pemasukan, pengeluaran, dan target tabungan.",
        "Menyediakan kuesioner penentuan Profil Risiko (Konservatif, Moderat, Agresif) beserta rekomendasi alokasi ideal.",
        "Menerapkan simulasi perubahan nilai aset secara polimorfik pada kondisi Optimis, Stabil, Koreksi, Krisis, maupun Custom.",
        "Menjamin keandalan data dengan validasi saldo/nominal (Exception Handling) serta penyimpanan lokal otomatis."
    ], font_size=15)

    # ==================== SLIDE 3: AKTOR, ATURAN BISNIS & KEBUTUHAN ====================
    s3 = prs.slides.add_slide(blank)
    set_slide_bg(s3, BG_LIGHT)
    add_header(s3, "Aktor, Aturan Bisnis & Spesifikasi Kebutuhan", "OOA — 8 Aturan Bisnis, 10 Kebutuhan Fungsional & 4 Nonfungsional", 3)

    add_card(s3, Inches(0.55), Inches(1.35), Inches(5.8), Inches(5.7), "Aktor & Aturan Bisnis Utama")
    add_bullets(s3, Inches(0.78), Inches(1.92), Inches(5.35), Inches(5.0), [
        "Aktor: Pengguna (Utama) & Penyimpanan Lokal File System (Sekunder).",
        "BR-01: Nominal transaksi, target, & modal harus > 0.",
        "BR-02: Pengeluaran/tabungan/beli aset tidak boleh melebihi saldo.",
        "BR-03: Profil risiko dihitung otomatis dari skor kuesioner (3-9).",
        "BR-04: Alokasi ideal: Konservatif (60/30/10), Moderat (30/45/25), Agresif (10/30/60).",
        "BR-05: Simulasi nilai bersifat polimorfik (Deposito tetap, Reksa Dana moderat, Saham ber-beta).",
        "BR-06/07: Pencairan mengembalikan dana ke saldo; target >=100% jadi TERCAPAI.",
    ], font_size=13)

    add_card(s3, Inches(6.6), Inches(1.35), Inches(6.15), Inches(3.4), "10 Kebutuhan Fungsional (Min. 8)")
    add_bullets(s3, Inches(6.82), Inches(1.88), Inches(5.7), Inches(2.75), [
        "KF-01..03: Kelola profil risiko, catat pemasukan/pengeluaran, filter arus kas.",
        "KF-04..06: Target & alokasi tabungan, beli aset investasi, cairkan aset.",
        "KF-07..10: Rekomendasi cerdas, simulasi untung/rugi, hitung Net Worth, simpan/muat data."
    ], font_size=13)

    add_card(s3, Inches(6.6), Inches(4.95), Inches(6.15), Inches(2.1), "4 Kebutuhan Nonfungsional (Min. 3)")
    add_bullets(s3, Inches(6.82), Inches(5.45), Inches(5.7), Inches(1.5), [
        "KNF-01 Usability: GUI Swing bersih dengan KPI card & grafik.",
        "KNF-02 Reliability: Validasi via Exception Handling anti-crash.",
        "KNF-03/04 Portability & Maintainability: Java SE 23 tanpa DB eksternal, arsitektur modular."
    ], font_size=12.5)

    # ==================== SLIDE 4: USE CASE DIAGRAM & SCENARIO ====================
    s4 = prs.slides.add_slide(blank)
    set_slide_bg(s4, BG_LIGHT)
    add_header(s4, "Use Case Diagram & Use Case Scenario", "OOA — 9 Use Case Utama & 4 Skenario Detail", 4)

    add_card(s4, Inches(0.55), Inches(1.35), Inches(6.4), Inches(5.75))
    add_image_fit(s4, "01_UseCase_Diagram.png", Inches(0.65), Inches(1.45), Inches(6.2), Inches(5.55))

    add_card(s4, Inches(7.2), Inches(1.35), Inches(5.55), Inches(5.75), "Ringkasan Use Case Scenario")
    add_bullets(s4, Inches(7.42), Inches(1.92), Inches(5.1), Inches(5.05), [
        "UC-01 Profil Risiko: Pengguna mengisi 3 pertanyaan kuesioner -> sistem menghitung skor & memperbarui target rekomendasi ideal.",
        "UC-02 Transaksi Keuangan: Input pemasukan/pengeluaran -> <<include>> validasi saldo/nominal -> update saldo atau lempar exception.",
        "UC-04 Beli Aset Investasi: Pilih Deposito/Reksa Dana/Saham -> validasi saldo -> catat pengeluaran investasi & tambah aset ke portofolio.",
        "UC-07 Simulasi Investasi: Pilih skenario pasar & durasi -> hitung proyeksi polimorfik tiap aset -> tampilkan tabel & grafik untung/rugi."
    ], font_size=13.5)

    # ==================== SLIDE 5: CONCEPTUAL CLASS DIAGRAM ====================
    s5 = prs.slides.add_slide(blank)
    set_slide_bg(s5, BG_LIGHT)
    add_header(s5, "Conceptual Class Diagram", "OOA — Identifikasi Objek & Kelas Domain Keuangan", 5)

    add_card(s5, Inches(0.55), Inches(1.35), Inches(8.1), Inches(5.75))
    add_image_fit(s5, "02_Conceptual_Class_Diagram.png", Inches(0.65), Inches(1.45), Inches(7.9), Inches(5.55))

    add_card(s5, Inches(8.9), Inches(1.35), Inches(3.85), Inches(5.75), "Entitas Domain Utama")
    add_bullets(s5, Inches(9.12), Inches(1.95), Inches(3.45), Inches(4.95), [
        "Pengguna sebagai pemilik DompetKeuangan & PortofolioInvestasi.",
        "Transaksi dispesialisasikan menjadi Pemasukan & Pengeluaran.",
        "TargetTabungan dikelola di dalam DompetKeuangan.",
        "AsetInvestasi dispesialisasikan menjadi Deposito, ReksaDana, dan Saham.",
        "PenasihatInvestasi & SimulatorInvestasi beroperasi pada portofolio."
    ], font_size=13.5)

    # ==================== SLIDE 6: DESIGN CLASS DIAGRAM ====================
    s6 = prs.slides.add_slide(blank)
    set_slide_bg(s6, BG_LIGHT)
    add_header(s6, "Design Class Diagram (OOD)", "OOD — 18 Kelas/Interface/Enum dengan Visibility & Relasi Lengkap", 6)

    add_card(s6, Inches(0.55), Inches(1.3), Inches(8.25), Inches(5.85))
    add_image_fit(s6, "03_Design_Class_Diagram.png", Inches(0.65), Inches(1.38), Inches(8.05), Inches(5.7))

    add_card(s6, Inches(9.0), Inches(1.3), Inches(3.75), Inches(5.85), "Highlight Desain (OOD)")
    add_bullets(s6, Inches(9.2), Inches(1.9), Inches(3.35), Inches(5.1), [
        "Visibility ketat (- private, # protected, + public).",
        "Interface Simulatable diimplementasikan oleh abstract class AsetInvestasi.",
        "Composition: Pengguna *-- DompetKeuangan & PortofolioInvestasi.",
        "Aggregation: PortofolioInvestasi o-- AsetInvestasi.",
        "Hierarki Exception: KeuanganException -> NominalTidakValid, SaldoTidakCukup, AsetTidakDitemukan."
    ], font_size=13)

    # ==================== SLIDE 7: SEQUENCE DIAGRAMS ====================
    s7 = prs.slides.add_slide(blank)
    set_slide_bg(s7, BG_LIGHT)
    add_header(s7, "Sequence Diagram (3 Skenario Interaksi)", "OOD — Alur Pesan Antar Objek pada Fitur Inti", 7)

    add_card(s7, Inches(0.45), Inches(1.35), Inches(4.0), Inches(5.75), "1. Transaksi & Validasi")
    add_image_fit(s7, "04_Sequence_Transaksi_Keuangan.png", Inches(0.55), Inches(1.85), Inches(3.8), Inches(5.15))

    add_card(s7, Inches(4.65), Inches(1.35), Inches(4.0), Inches(5.75), "2. Pembelian Aset")
    add_image_fit(s7, "05_Sequence_Beli_Aset_Investasi.png", Inches(4.75), Inches(1.85), Inches(3.8), Inches(5.15))

    add_card(s7, Inches(8.85), Inches(1.35), Inches(4.0), Inches(5.75), "3. Simulasi Polimorfik")
    add_image_fit(s7, "06_Sequence_Simulasi_Investasi.png", Inches(8.95), Inches(1.85), Inches(3.8), Inches(5.15))

    # ==================== SLIDE 8: ACTIVITY DIAGRAMS & STORAGE ====================
    s8 = prs.slides.add_slide(blank)
    set_slide_bg(s8, BG_LIGHT)
    add_header(s8, "Activity Diagram & Penyimpanan Data", "OOD — Alur Aktivitas Sistem & Persistensi Lokal", 8)

    add_card(s8, Inches(0.5), Inches(1.35), Inches(4.4), Inches(5.75), "Activity 1: Transaksi & Tabungan")
    add_image_fit(s8, "07_Activity_Pengelolaan_Keuangan_Tabungan.png", Inches(0.6), Inches(1.85), Inches(4.2), Inches(5.15))

    add_card(s8, Inches(5.1), Inches(1.35), Inches(4.4), Inches(5.75), "Activity 2: Profil Risiko & Simulasi")
    add_image_fit(s8, "08_Activity_Profil_Risiko_dan_Simulasi.png", Inches(5.2), Inches(1.85), Inches(4.2), Inches(5.15))

    add_card(s8, Inches(9.7), Inches(1.35), Inches(3.15), Inches(5.75), "Mekanisme Penyimpanan")
    add_bullets(s8, Inches(9.88), Inches(1.95), Inches(2.8), Inches(5.0), [
        "Serialisasi objek Java ke data/finsim_data.dat agar seluruh transaksi, tabungan, dan portofolio tetap utuh antar sesi.",
        "Ekspor otomatis ringkasan & histori ke data/ringkasan_keuangan.csv.",
        "Zero external DB setup: langsung jalan di JDK mana pun."
    ], font_size=12.5)

    # ==================== SLIDE 9: IMPLEMENTASI OOP (4 PILAR) ====================
    s9 = prs.slides.add_slide(blank)
    set_slide_bg(s9, BG_LIGHT)
    add_header(s9, "Implementasi OOP — Empat Pilar Utama", "OOP — Encapsulation, Inheritance, Polymorphism, Abstraction", 9)

    pillars = [
        ("1. Encapsulation", [
            "Atribut sensitif (saldoUtama, nominal, modalAwal, nilaiSekarang) bersifat private/protected.",
            "Validasi input di constructor & setter mencegah nilai <= 0 atau usia tidak valid."
        ]),
        ("2. Abstraction", [
            "abstract class Transaksi & abstract class AsetInvestasi mendefinisikan kontrak dasar.",
            "Interface Simulatable memisahkan kontrak simulasi pasar dari detail instrumen."
        ]),
        ("3. Inheritance", [
            "Pemasukan & Pengeluaran mewarisi Transaksi.",
            "Deposito, ReksaDana, & Saham mewarisi AsetInvestasi."
        ]),
        ("4. Polymorphism", [
            "hitungDampakSaldo() -> +nominal (Pemasukan) vs -nominal (Pengeluaran).",
            "hitungRasioReturn() -> Deposito tetap pro-rata, ReksaDana sensitivitas 0.45, Saham dikali Beta."
        ]),
    ]
    positions = [
        (Inches(0.55), Inches(1.4)),
        (Inches(6.85), Inches(1.4)),
        (Inches(0.55), Inches(4.35)),
        (Inches(6.85), Inches(4.35)),
    ]
    for (title, bullets), (lx, ty) in zip(pillars, positions):
        add_card(s9, lx, ty, Inches(5.9), Inches(2.65), title)
        add_bullets(s9, lx + Inches(0.22), ty + Inches(0.58), Inches(5.45), Inches(1.95), bullets, font_size=13.5)

    # ==================== SLIDE 10: EXCEPTION, COLLECTION & DECISION LOGIC ====================
    s10 = prs.slides.add_slide(blank)
    set_slide_bg(s10, BG_LIGHT)
    add_header(s10, "Exception, Collection & Decision Engine", "OOP — Penanganan Kesalahan, Struktur Data & Logika Simulasi", 10)

    add_card(s10, Inches(0.55), Inches(1.4), Inches(5.9), Inches(2.65), "Exception Handling (Custom Hierarchy)")
    add_bullets(s10, Inches(0.78), Inches(1.98), Inches(5.45), Inches(1.95), [
        "KeuanganException sebagai induk checked exception domain.",
        "NominalTidakValidException: menolak nominal <= 0 atau format salah.",
        "SaldoTidakCukupException & AsetTidakDitemukanException menjaga integritas saldo & portofolio."
    ], font_size=13)

    add_card(s10, Inches(0.55), Inches(4.3), Inches(5.9), Inches(2.75), "Collection Framework")
    add_bullets(s10, Inches(0.78), Inches(4.88), Inches(5.45), Inches(2.05), [
        "ArrayList<Transaksi>, ArrayList<TargetTabungan>, ArrayList<AsetInvestasi>.",
        "LinkedHashMap<String, Double> untuk agregasi pengeluaran per kategori & komposisi portofolio.",
        "Collections.unmodifiableList() untuk melindungi enkapsulasi daftar."
    ], font_size=13)

    add_card(s10, Inches(6.85), Inches(1.4), Inches(5.9), Inches(5.65), "Logika Pengambilan Keputusan & Simulasi")
    add_bullets(s10, Inches(7.08), Inches(2.0), Inches(5.45), Inches(4.9), [
        "PenasihatInvestasi mengevaluasi 3 faktor: rasio pengeluaran/pemasukan (>80% peringatan), kecukupan dana darurat (3x penghasilan), dan selisih alokasi aset terhadap target profil risiko (>12% menyarankan rebalancing).",
        "SimulatorInvestasi menjalankan simulasi serentak pada 5 skenario pasar (Optimis +18%, Moderat +8%, Stabil +3%, Koreksi -12%, Krisis -28%) serta Custom %.",
        "Mode Preview vs Terapkan: pengguna dapat membandingkan proyeksi sebelum mengubah nilai portofolio nyata."
    ], font_size=14)

    # ==================== SLIDE 11: UI SCREENSHOTS 1 ====================
    s11 = prs.slides.add_slide(blank)
    set_slide_bg(s11, BG_LIGHT)
    add_header(s11, "Tampilan Aplikasi — Dashboard, Transaksi & Tabungan", "Implementasi Java Swing GUI (Tab 1, Tab 2, dan Tab 3)", 11)

    add_card(s11, Inches(0.45), Inches(1.35), Inches(6.15), Inches(5.75), "Tab 1: Dashboard KPI, Grafik & Rekomendasi")
    add_image_fit(s11, "ui_01_dashboard.png", Inches(0.55), Inches(1.85), Inches(5.95), Inches(5.15))

    add_card(s11, Inches(6.8), Inches(1.35), Inches(6.05), Inches(2.78), "Tab 2: Pemasukan & Pengeluaran")
    add_image_fit(s11, "ui_02_transaksi.png", Inches(6.9), Inches(1.8), Inches(5.85), Inches(2.25))

    add_card(s11, Inches(6.8), Inches(4.32), Inches(6.05), Inches(2.78), "Tab 3: Target Tabungan & Progress Bar")
    add_image_fit(s11, "ui_03_tabungan.png", Inches(6.9), Inches(4.77), Inches(5.85), Inches(2.25))

    # ==================== SLIDE 12: UI SCREENSHOTS 2 ====================
    s12 = prs.slides.add_slide(blank)
    set_slide_bg(s12, BG_LIGHT)
    add_header(s12, "Tampilan Aplikasi — Portofolio & Simulator Investasi", "Implementasi Java Swing GUI (Tab 4 dan Tab 5)", 12)

    add_card(s12, Inches(0.45), Inches(1.35), Inches(6.1), Inches(5.75), "Tab 4: Portofolio Investasi & Pencairan")
    add_image_fit(s12, "ui_04_portofolio.png", Inches(0.55), Inches(1.85), Inches(5.9), Inches(5.15))

    add_card(s12, Inches(6.75), Inches(1.35), Inches(6.1), Inches(5.75), "Tab 5: Kuesioner Profil Risiko & Simulasi Untung/Rugi")
    add_image_fit(s12, "ui_05_simulator.png", Inches(6.85), Inches(1.85), Inches(5.9), Inches(5.15))

    # ==================== SLIDE 13: HASIL PENGUJIAN, PEMBAGIAN TUGAS & KESIMPULAN ====================
    s13 = prs.slides.add_slide(blank)
    set_slide_bg(s13, BG_LIGHT)
    add_header(s13, "Hasil Pengujian, Pembagian Tugas & Kesimpulan", "12/12 Skenario Pengujian Lulus | Siap Demo Aplikasi", 13)

    add_card(s13, Inches(0.55), Inches(1.35), Inches(6.15), Inches(3.2), "Hasil Pengujian Otomatis (12 Skenario - 100% LULUS)", GREEN)
    add_bullets(s13, Inches(0.75), Inches(1.88), Inches(5.75), Inches(2.55), [
        "T01–T04: Transaksi pemasukan/pengeluaran & validasi exception (LULUS).",
        "T05–T08: Target tabungan, beli aset, cairkan aset, & error ID (LULUS).",
        "T09–T10: Simulasi polimorfik skenario OPTIMIS & KRISIS (LULUS).",
        "T11–T12: Evaluasi profil risiko, rekomendasi, & persistensi DataStorage (LULUS)."
    ], font_size=12.5)

    add_card(s13, Inches(0.55), Inches(4.75), Inches(6.15), Inches(2.35), "Kesimpulan")
    add_bullets(s13, Inches(0.75), Inches(5.28), Inches(5.75), Inches(1.7), [
        "FinSim menerapkan OOA, OOD, dan seluruh pilar OOP Java secara konsisten.",
        "Logika simulasi polimorfik & penasihat keuangan berjalan akurat serta mudah digunakan."
    ], font_size=13)

    add_card(s13, Inches(6.95), Inches(1.35), Inches(5.8), Inches(5.75), "Pembagian Tugas Anggota Kelompok")
    task_bullets = [f"{m['nim']} ({m['nama']}): {m['peran']}" for m in cfg["anggota"]]
    task_bullets.append(f"Source Code Repo: {cfg['repo_url']}")
    add_bullets(s13, Inches(7.15), Inches(1.98), Inches(5.4), Inches(4.9), task_bullets, font_size=13.5)

    prs.save(OUT_PPTX)
    print(f"Generated PPTX: {OUT_PPTX} ({len(prs.slides)} slides)")


if __name__ == "__main__":
    generate()
