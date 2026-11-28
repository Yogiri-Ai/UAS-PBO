import json
import os
from PIL import Image as PILImage
from pptx import Presentation
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE
from pptx.enum.text import PP_ALIGN
from pptx.util import Inches, Pt

BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CONFIG_PATH = os.path.join(BASE_DIR, "kelompok_config.json")
DIAGRAM_DIR = os.path.join(BASE_DIR, "diagrams")
OUT_PPTX = os.path.join(BASE_DIR, "02_Slide_Presentasi.pptx")

# Palet Editorial Akademik (Bersih, Kontras Tinggi, Tidak Monoton)
DEEP_NAVY = RGBColor(15, 41, 66)
EMERALD = RGBColor(5, 150, 105)
BLUE = RGBColor(37, 99, 235)
AMBER = RGBColor(217, 119, 6)
CRIMSON = RGBColor(220, 38, 38)
CANVAS = RGBColor(248, 250, 252)
WHITE = RGBColor(255, 255, 255)
INK = RGBColor(15, 23, 42)
MUTED = RGBColor(100, 116, 139)
BORDER = RGBColor(226, 232, 240)
CODE_BG = RGBColor(17, 24, 39)
CODE_FG = RGBColor(226, 232, 240)

TOTAL_SLIDES = 14


def load_config():
    with open(CONFIG_PATH, "r", encoding="utf-8") as f:
        return json.load(f)


def set_bg(slide, color):
    fill = slide.background.fill
    fill.solid()
    fill.fore_color.rgb = color


def add_top_strip(slide, tag, title, page_num):
    # Minimalist white editorial top bar with thin bottom rule (not heavy dark banner on every slide!)
    tag_tb = slide.shapes.add_textbox(Inches(0.6), Inches(0.32), Inches(6.0), Inches(0.28))
    p_tag = tag_tb.text_frame.paragraphs[0]
    p_tag.text = tag.upper()
    p_tag.font.name = "Segoe UI"
    p_tag.font.size = Pt(10.5)
    p_tag.font.bold = True
    p_tag.font.color.rgb = EMERALD

    title_tb = slide.shapes.add_textbox(Inches(0.6), Inches(0.56), Inches(10.8), Inches(0.52))
    p_t = title_tb.text_frame.paragraphs[0]
    p_t.text = title
    p_t.font.name = "Segoe UI"
    p_t.font.size = Pt(24)
    p_t.font.bold = True
    p_t.font.color.rgb = INK

    pg_tb = slide.shapes.add_textbox(Inches(11.7), Inches(0.45), Inches(1.0), Inches(0.4))
    p_pg = pg_tb.text_frame.paragraphs[0]
    p_pg.alignment = PP_ALIGN.RIGHT
    p_pg.text = f"{page_num:02d} / {TOTAL_SLIDES}"
    p_pg.font.name = "Segoe UI"
    p_pg.font.size = Pt(12)
    p_pg.font.bold = True
    p_pg.font.color.rgb = MUTED

    line = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0.6), Inches(1.16), Inches(12.13), Inches(0.02))
    line.fill.solid()
    line.fill.fore_color.rgb = BORDER
    line.line.fill.background()


def add_rect(slide, left, top, w, h, fill_rgb=WHITE, border_rgb=BORDER, rounded=True):
    shape_type = MSO_SHAPE.ROUNDED_RECTANGLE if rounded else MSO_SHAPE.RECTANGLE
    sh = slide.shapes.add_shape(shape_type, left, top, w, h)
    if rounded:
        sh.adjustments[0] = 0.04
    sh.fill.solid()
    sh.fill.fore_color.rgb = fill_rgb
    if border_rgb:
        sh.line.color.rgb = border_rgb
        sh.line.width = Pt(1)
    else:
        sh.line.fill.background()
    return sh


def add_text(slide, left, top, w, h, text, size=13, bold=False, color=INK, align=PP_ALIGN.LEFT, font="Segoe UI"):
    tb = slide.shapes.add_textbox(left, top, w, h)
    tf = tb.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.alignment = align
    p.text = text
    p.font.name = font
    p.font.size = Pt(size)
    p.font.bold = bold
    p.font.color.rgb = color
    return tb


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


def add_list(slide, left, top, w, h, items, size=12.5, space=6, color=INK):
    tb = slide.shapes.add_textbox(left, top, w, h)
    tf = tb.text_frame
    tf.word_wrap = True
    for i, item in enumerate(items):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.text = f"•  {item}"
        p.font.name = "Segoe UI"
        p.font.size = Pt(size)
        p.font.color.rgb = color
        p.space_after = Pt(space)


def generate():
    cfg = load_config()
    prs = Presentation()
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)
    blank = prs.slide_layouts[6]

    # ==================== SLIDE 1: ASYMMETRIC SPLIT COVER ====================
    s1 = prs.slides.add_slide(blank)
    set_bg(s1, WHITE)

    # Panel kiri solid deep navy
    left_pane = add_rect(s1, Inches(0), Inches(0), Inches(4.35), Inches(7.5), DEEP_NAVY, None, rounded=False)
    stripe = add_rect(s1, Inches(4.35), Inches(0), Inches(0.1), Inches(7.5), EMERALD, None, rounded=False)

    logo_path = os.path.join(DIAGRAM_DIR, "logo_unsil.png")
    if os.path.exists(logo_path):
        s1.shapes.add_picture(logo_path, Inches(1.22), Inches(1.35), width=Inches(1.9), height=Inches(1.9))

    add_text(s1, Inches(0.4), Inches(3.55), Inches(3.55), Inches(0.9),
             "UNIVERSITAS SILIWANGI\nFAKULTAS TEKNIK\nPROGRAM STUDI INFORMATIKA",
             size=13, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
    add_text(s1, Inches(0.4), Inches(4.85), Inches(3.55), Inches(0.8),
             f"UAS Pemrograman Berorientasi Objek\n{cfg['tahun_ajaran']}\nDosen: {cfg['dosen_pengampu']}",
             size=11, color=RGBColor(191, 219, 254), align=PP_ALIGN.CENTER)

    # Panel kanan judul + identitas
    add_text(s1, Inches(5.05), Inches(1.05), Inches(7.6), Inches(0.38),
             f"KELAS {cfg['kelas']}  |  TEMA {cfg['kode_tema']}",
             size=13, bold=True, color=EMERALD)
    add_text(s1, Inches(5.05), Inches(1.48), Inches(7.7), Inches(1.45),
             "FinSim", size=46, bold=True, color=DEEP_NAVY)
    add_text(s1, Inches(5.05), Inches(2.45), Inches(7.7), Inches(0.9),
             "Personal Finance and Investment Simulator",
             size=22, bold=True, color=INK)
    add_text(s1, Inches(5.05), Inches(3.05), Inches(7.7), Inches(0.75),
             "Aplikasi pengelolaan arus kas, target tabungan, evaluasi profil risiko, dan simulasi nilai investasi berbasis Java Desktop (OOA, OOD, OOP).",
             size=13.5, color=MUTED)

    rule1 = add_rect(s1, Inches(5.05), Inches(4.05), Inches(7.4), Inches(0.025), BORDER, None, rounded=False)
    add_text(s1, Inches(5.05), Inches(4.25), Inches(7.4), Inches(0.35),
             "ANGGOTA KELOMPOK", size=11, bold=True, color=MUTED)

    for idx, m in enumerate(cfg["anggota"]):
        y_row = Inches(4.7 + idx * 0.68)
        badge = add_rect(s1, Inches(5.05), y_row, Inches(2.15), Inches(0.46), CANVAS, BORDER)
        add_text(s1, Inches(5.12), y_row + Inches(0.08), Inches(2.0), Inches(0.3),
                 m["nim"], size=12, bold=True, color=DEEP_NAVY, align=PP_ALIGN.CENTER)
        add_text(s1, Inches(7.4), y_row + Inches(0.06), Inches(5.2), Inches(0.35),
                 m["nama"], size=14.5, bold=True, color=INK)

    # ==================== SLIDE 2: PERMASALAHAN & SOLUSI ====================
    s2 = prs.slides.add_slide(blank)
    set_bg(s2, CANVAS)
    add_top_strip(s2, "Pendahuluan & Analisis Masalah", "Mengapa FinSim Dibangun?", 2)

    problems = [
        ("01", "Arus Kas Tidak Terpisah", "Belanja rutin sering bercampur dengan dana tabungan dan modal investasi, sehingga sulit menilai apakah pola konsumsi masih sehat.", CRIMSON),
        ("02", "Investasi Tanpa Profil Risiko", "Investor pemula kerap membeli instrumen tanpa mengetahui porsi ideal antara Deposito, Reksa Dana, dan Saham sesuai toleransi risikonya.", AMBER),
        ("03", "Dampak Fluktuasi Sulit Diukur", "Tanpa simulasi skenario untung dan rugi, pemilik dana tidak dapat memperkirakan ketahanan portofolio ketika pasar mengalami koreksi atau krisis.", BLUE),
    ]
    for i, (num, title, desc, col) in enumerate(problems):
        lx = Inches(0.6 + i * 4.15)
        add_rect(s2, lx, Inches(1.48), Inches(3.88), Inches(3.15), WHITE, BORDER)
        add_rect(s2, lx, Inches(1.48), Inches(3.88), Inches(0.08), col, None, rounded=False)
        add_text(s2, lx + Inches(0.24), Inches(1.72), Inches(0.9), Inches(0.55), num, size=26, bold=True, color=col)
        add_text(s2, lx + Inches(0.24), Inches(2.35), Inches(3.4), Inches(0.45), title, size=15, bold=True, color=INK)
        add_text(s2, lx + Inches(0.24), Inches(2.86), Inches(3.4), Inches(1.6), desc, size=12.5, color=MUTED)

    # Bottom Solution Banner
    add_rect(s2, Inches(0.6), Inches(4.92), Inches(12.13), Inches(2.05), DEEP_NAVY, None)
    add_text(s2, Inches(0.95), Inches(5.15), Inches(3.2), Inches(0.4), "SOLUSI FINSIM (D16)", size=12, bold=True, color=EMERALD)
    add_text(s2, Inches(0.95), Inches(5.52), Inches(11.4), Inches(1.25),
             "Menyatukan pencatatan arus kas (pemasukan vs konsumsi riil), progres target tabungan, kuesioner profil risiko, rekomendasi penyeimbangan aset, serta simulator pasar polimorfik dalam satu aplikasi desktop Java dengan penyimpanan lokal otomatis.",
             size=14.5, color=WHITE)

    # ==================== SLIDE 3: OOA ATURAN BISNIS & KEBUTUHAN ====================
    s3 = prs.slides.add_slide(blank)
    set_bg(s3, CANVAS)
    add_top_strip(s3, "Object-Oriented Analysis (OOA)", "Aktor, Aturan Bisnis, dan Spesifikasi Kebutuhan", 3)

    # Kiri: Tabel ringkas aturan bisnis
    add_rect(s3, Inches(0.6), Inches(1.42), Inches(7.2), Inches(5.6), WHITE, BORDER)
    add_text(s3, Inches(0.85), Inches(1.6), Inches(6.7), Inches(0.35), "Aturan Bisnis Utama (BR-01 s.d. BR-08)", size=14, bold=True, color=DEEP_NAVY)

    br_items = [
        "BR-01: Nominal transaksi, target tabungan, dan modal aset wajib > 0.",
        "BR-02: Pengeluaran, alokasi tabungan, & beli aset tidak boleh melebihi saldo.",
        "BR-03: Profil risiko (Konservatif/Moderat/Agresif) dihitung dari skor kuesioner.",
        "BR-04: Target ideal Deposito/RD/Saham: 60/30/10, 30/45/25, dan 10/30/60.",
        "BR-05: Rumus simulasi berbeda per instrumen (bunga tetap, sensitivitas RD, beta Saham).",
        "BR-06: Pencairan aset mengembalikan nilai terkini ke saldo utama.",
        "BR-07: Target tabungan otomatis berstatus TERCAPAI saat progres >= 100%.",
        "BR-08: Perubahan data tersimpan otomatis ke berkas .dat & ekspor .csv.",
    ]
    add_list(s3, Inches(0.85), Inches(2.05), Inches(6.7), Inches(4.8), br_items, size=12, space=7)

    # Kanan: 3 Stat boxes + Ringkasan KF/KNF
    stats = [("2", "Aktor Sistem", DEEP_NAVY), ("10", "Kebutuhan Fungsional", EMERALD), ("4", "Nonfungsional", BLUE)]
    for i, (val, lbl, col) in enumerate(stats):
        sx = Inches(8.1 + i * 1.6)
        add_rect(s3, sx, Inches(1.42), Inches(1.48), Inches(1.22), WHITE, BORDER)
        add_text(s3, sx, Inches(1.55), Inches(1.48), Inches(0.55), val, size=26, bold=True, color=col, align=PP_ALIGN.CENTER)
        add_text(s3, sx + Inches(0.05), Inches(2.12), Inches(1.38), Inches(0.45), lbl, size=10, bold=True, color=MUTED, align=PP_ALIGN.CENTER)

    add_rect(s3, Inches(8.1), Inches(2.85), Inches(4.65), Inches(2.05), WHITE, BORDER)
    add_text(s3, Inches(8.3), Inches(2.98), Inches(4.2), Inches(0.32), "Cakupan Kebutuhan Fungsional", size=13, bold=True, color=EMERALD)
    add_list(s3, Inches(8.3), Inches(3.35), Inches(4.25), Inches(1.45), [
        "Profil risiko, pencatatan, filter & pencarian transaksi.",
        "Target & alokasi tabungan, beli/cairkan aset investasi.",
        "Rekomendasi keuangan, simulasi pasar, Net Worth & simpan data."
    ], size=11.5, space=5)

    add_rect(s3, Inches(8.1), Inches(5.1), Inches(4.65), Inches(1.92), WHITE, BORDER)
    add_text(s3, Inches(8.3), Inches(5.23), Inches(4.2), Inches(0.32), "Kebutuhan Nonfungsional", size=13, bold=True, color=BLUE)
    add_list(s3, Inches(8.3), Inches(5.6), Inches(4.25), Inches(1.35), [
        "Usability (GUI modern), Reliability (Exception Handling).",
        "Portability (Java SE tanpa DB server) & Modularitas paket."
    ], size=11.5, space=5)

    # ==================== SLIDE 4: USE CASE DIAGRAM & SCENARIOS ====================
    s4 = prs.slides.add_slide(blank)
    set_bg(s4, CANVAS)
    add_top_strip(s4, "Object-Oriented Analysis (OOA)", "Use Case Diagram & Skenario Utama", 4)

    add_rect(s4, Inches(0.6), Inches(1.38), Inches(6.75), Inches(5.7), WHITE, BORDER)
    add_image_fit(s4, "01_UseCase_Diagram.png", Inches(0.7), Inches(1.48), Inches(6.55), Inches(5.5))

    scenarios = [
        ("UC-01  Profil Risiko", "Pengguna mengisi 3 pertanyaan kuesioner. Sistem menghitung skor (3-9) lalu memperbarui target rekomendasi portofolio.", DEEP_NAVY),
        ("UC-02  Catat Transaksi", "Input pemasukan atau pengeluaran melewati validasi nominal > 0 dan kecukupan saldo sebelum mengubah DompetKeuangan.", BLUE),
        ("UC-04  Beli Aset Investasi", "Memilih Deposito, Reksa Dana, atau Saham. Saldo terpotong sebagai mutasi Investasi dan aset masuk PortofolioInvestasi.", EMERALD),
        ("UC-07  Simulasi Untung/Rugi", "Memilih skenario pasar dan durasi bulan. Sistem menghitung proyeksi polimorfik tiap aset serta opsi penerapan nilai.", AMBER),
    ]
    for i, (head, desc, col) in enumerate(scenarios):
        sy = Inches(1.38 + i * 1.46)
        add_rect(s4, Inches(7.6), sy, Inches(5.13), Inches(1.32), WHITE, BORDER)
        add_rect(s4, Inches(7.6), sy, Inches(0.08), Inches(1.32), col, None, rounded=False)
        add_text(s4, Inches(7.85), sy + Inches(0.12), Inches(4.7), Inches(0.32), head, size=13, bold=True, color=col)
        add_text(s4, Inches(7.85), sy + Inches(0.46), Inches(4.7), Inches(0.8), desc, size=11.5, color=INK)

    # ==================== SLIDE 5: CONCEPTUAL CLASS DIAGRAM ====================
    s5 = prs.slides.add_slide(blank)
    set_bg(s5, CANVAS)
    add_top_strip(s5, "Object-Oriented Analysis (OOA)", "Conceptual Class Diagram", 5)

    add_rect(s5, Inches(0.6), Inches(1.38), Inches(12.13), Inches(4.55), WHITE, BORDER)
    add_image_fit(s5, "02_Conceptual_Class_Diagram.png", Inches(0.75), Inches(1.46), Inches(11.83), Inches(4.38))

    notes = [
        ("Hierarki Transaksi", "Transaksi dispesialisasikan menjadi Pemasukan dan Pengeluaran dalam DompetKeuangan."),
        ("Hierarki Investasi", "AsetInvestasi diturunkan menjadi Deposito, ReksaDana, dan Saham di dalam PortofolioInvestasi."),
        ("Layanan Domain", "PenasihatInvestasi mengevaluasi portofolio; SimulatorInvestasi memproyeksikan skenario pasar."),
    ]
    for i, (h, d) in enumerate(notes):
        nx = Inches(0.6 + i * 4.15)
        add_rect(s5, nx, Inches(6.08), Inches(3.88), Inches(1.05), WHITE, BORDER)
        add_text(s5, nx + Inches(0.18), Inches(6.16), Inches(3.52), Inches(0.28), h, size=12, bold=True, color=DEEP_NAVY)
        add_text(s5, nx + Inches(0.18), Inches(6.46), Inches(3.52), Inches(0.6), d, size=10.5, color=MUTED)

    # ==================== SLIDE 6: DESIGN CLASS DIAGRAM ====================
    s6 = prs.slides.add_slide(blank)
    set_bg(s6, CANVAS)
    add_top_strip(s6, "Object-Oriented Design (OOD)", "Design Class Diagram (18 Kelas, Interface & Enum)", 6)

    add_rect(s6, Inches(0.6), Inches(1.36), Inches(8.35), Inches(5.76), WHITE, BORDER)
    add_image_fit(s6, "03_Design_Class_Diagram.png", Inches(0.7), Inches(1.44), Inches(8.15), Inches(5.6))

    pkgs = [
        ("finsim.model", "Pengguna, DompetKeuangan, Transaksi, Pemasukan, Pengeluaran, TargetTabungan, PortofolioInvestasi, AsetInvestasi, Deposito, ReksaDana, Saham, Simulatable, Enum.", BLUE),
        ("finsim.service", "PenasihatInvestasi (evaluasi profil & rekomendasi) dan SimulatorInvestasi (proyeksi polimorfik).", EMERALD),
        ("finsim.storage", "DataStorage untuk serialisasi berkas lokal (.dat) dan ekspor otomatis ringkasan CSV.", DEEP_NAVY),
        ("finsim.exception", "Hierarki KeuanganException: NominalTidakValid, SaldoTidakCukup, AsetTidakDitemukan.", CRIMSON),
    ]
    for i, (pname, pdesc, col) in enumerate(pkgs):
        py = Inches(1.36 + i * 1.47)
        add_rect(s6, Inches(9.18), py, Inches(3.55), Inches(1.33), WHITE, BORDER)
        add_rect(s6, Inches(9.18), py, Inches(3.55), Inches(0.06), col, None, rounded=False)
        add_text(s6, Inches(9.35), py + Inches(0.14), Inches(3.2), Inches(0.3), pname, size=12.5, bold=True, color=col, font="Consolas")
        add_text(s6, Inches(9.35), py + Inches(0.46), Inches(3.22), Inches(0.82), pdesc, size=10.5, color=INK)

    # ==================== SLIDE 7: SEQUENCE DIAGRAM 1 & 2 ====================
    s7 = prs.slides.add_slide(blank)
    set_bg(s7, CANVAS)
    add_top_strip(s7, "Object-Oriented Design (OOD)", "Sequence Diagram — Transaksi & Pembelian Aset", 7)

    add_rect(s7, Inches(0.6), Inches(1.38), Inches(5.92), Inches(5.72), WHITE, BORDER)
    add_text(s7, Inches(0.8), Inches(1.5), Inches(5.5), Inches(0.32), "1. Pencatatan Transaksi & Validasi Saldo", size=13, bold=True, color=DEEP_NAVY)
    add_image_fit(s7, "04_Sequence_Transaksi_Keuangan.png", Inches(0.7), Inches(1.88), Inches(5.72), Inches(5.12))

    add_rect(s7, Inches(6.81), Inches(1.38), Inches(5.92), Inches(5.72), WHITE, BORDER)
    add_text(s7, Inches(7.01), Inches(1.5), Inches(5.5), Inches(0.32), "2. Pembelian Aset Investasi & Update Portofolio", size=13, bold=True, color=DEEP_NAVY)
    add_image_fit(s7, "05_Sequence_Beli_Aset_Investasi.png", Inches(6.91), Inches(1.88), Inches(5.72), Inches(5.12))

    # ==================== SLIDE 8: SEQUENCE 3 & PENYIMPANAN DATA ====================
    s8 = prs.slides.add_slide(blank)
    set_bg(s8, CANVAS)
    add_top_strip(s8, "Object-Oriented Design (OOD)", "Sequence Simulasi Polimorfik & Mekanisme Penyimpanan", 8)

    add_rect(s8, Inches(0.6), Inches(1.38), Inches(8.45), Inches(5.72), WHITE, BORDER)
    add_text(s8, Inches(0.8), Inches(1.5), Inches(8.0), Inches(0.32), "3. Simulasi Perubahan Nilai Investasi (Loop Polimorfik)", size=13, bold=True, color=DEEP_NAVY)
    add_image_fit(s8, "06_Sequence_Simulasi_Investasi.png", Inches(0.72), Inches(1.88), Inches(8.2), Inches(5.12))

    add_rect(s8, Inches(9.28), Inches(1.38), Inches(3.45), Inches(5.72), DEEP_NAVY, None)
    add_text(s8, Inches(9.52), Inches(1.62), Inches(3.0), Inches(0.4), "Mekanisme Penyimpanan Data", size=14.5, bold=True, color=WHITE)
    add_list(s8, Inches(9.52), Inches(2.15), Inches(2.98), Inches(4.7), [
        "Serialisasi objek Java ke data/finsim_data.dat agar profil, transaksi, tabungan, dan portofolio tetap tersimpan saat aplikasi ditutup.",
        "Ekspor otomatis ke data/ringkasan_keuangan.csv agar mudah dibuka lewat Excel.",
        "Berjalan mandiri di semua sistem dengan JDK tanpa server database tambahan."
    ], size=12, space=12, color=RGBColor(226, 232, 240))

    # ==================== SLIDE 9: ACTIVITY DIAGRAMS ====================
    s9 = prs.slides.add_slide(blank)
    set_bg(s9, CANVAS)
    add_top_strip(s9, "Object-Oriented Design (OOD)", "Activity Diagram — Alur Operasional Utama", 9)

    add_rect(s9, Inches(0.6), Inches(1.38), Inches(5.92), Inches(5.72), WHITE, BORDER)
    add_text(s9, Inches(0.8), Inches(1.5), Inches(5.5), Inches(0.32), "Activity 1: Transaksi Keuangan & Alokasi Tabungan", size=13, bold=True, color=DEEP_NAVY)
    add_image_fit(s9, "07_Activity_Pengelolaan_Keuangan_Tabungan.png", Inches(0.7), Inches(1.88), Inches(5.72), Inches(5.12))

    add_rect(s9, Inches(6.81), Inches(1.38), Inches(5.92), Inches(5.72), WHITE, BORDER)
    add_text(s9, Inches(7.01), Inches(1.5), Inches(5.5), Inches(0.32), "Activity 2: Profil Risiko, Rekomendasi & Simulasi", size=13, bold=True, color=DEEP_NAVY)
    add_image_fit(s9, "08_Activity_Profil_Risiko_dan_Simulasi.png", Inches(6.91), Inches(1.88), Inches(5.72), Inches(5.12))

    # ==================== SLIDE 10: IMPLEMENTASI OOP (CODE SHOWCASE) ====================
    s10 = prs.slides.add_slide(blank)
    set_bg(s10, CANVAS)
    add_top_strip(s10, "Object-Oriented Programming (OOP)", "Implementasi Konsep PBO pada Kode Sumber Java", 10)

    blocks = [
        (
            "Encapsulation & Validasi",
            "Transaksi.java — atribut protected & validasi di constructor",
            "if (nominal <= 0 || Double.isNaN(nominal)) {\n"
            "    throw new NominalTidakValidException(\n"
            "        \"Nominal transaksi harus lebih dari 0.\");\n"
            "}",
            BLUE,
        ),
        (
            "Abstraction & Inheritance",
            "AsetInvestasi.java mengimplementasikan interface Simulatable",
            "public abstract class AsetInvestasi\n"
            "        implements Simulatable, Serializable {\n"
            "    protected abstract double hitungRasioReturn(\n"
            "        double perubahanPasar, int jumlahBulan);\n"
            "}",
            DEEP_NAVY,
        ),
        (
            "Polymorphism",
            "Deposito.java vs Saham.java — rumus return sesuai risiko",
            "// Deposito (bunga tetap pro-rata)\n"
            "return bungaTahunan * (jumlahBulan / 12.0);\n"
            "// Saham (sensitif beta pasar + dividen)\n"
            "return (koefisienBeta * pasar) + dividen;",
            EMERALD,
        ),
        (
            "Exception Handling & Collection",
            "DompetKeuangan.java & PortofolioInvestasi.java",
            "if (dampak < 0 && (saldoUtama + dampak) < 0)\n"
            "    throw new SaldoTidakCukupException(saldoUtama, -dampak);\n"
            "// ArrayList<AsetInvestasi> & LinkedHashMap<String, Double>\n"
            "komposisi.merge(aset.getJenisAset(), nilai, Double::sum);",
            AMBER,
        ),
    ]
    coords = [
        (Inches(0.6), Inches(1.4)),
        (Inches(6.82), Inches(1.4)),
        (Inches(0.6), Inches(4.35)),
        (Inches(6.82), Inches(4.35)),
    ]
    for (title, sub, code, col), (lx, ty) in zip(blocks, coords):
        add_rect(s10, lx, ty, Inches(5.9), Inches(2.72), WHITE, BORDER)
        add_rect(s10, lx, ty, Inches(5.9), Inches(0.06), col, None, rounded=False)
        add_text(s10, lx + Inches(0.22), ty + Inches(0.14), Inches(5.4), Inches(0.32), title, size=14, bold=True, color=col)
        add_text(s10, lx + Inches(0.22), ty + Inches(0.45), Inches(5.4), Inches(0.28), sub, size=10.5, color=MUTED)
        add_rect(s10, lx + Inches(0.22), ty + Inches(0.78), Inches(5.46), Inches(1.78), CODE_BG, None)
        add_text(s10, lx + Inches(0.36), ty + Inches(0.9), Inches(5.2), Inches(1.55), code, size=10.5, color=CODE_FG, font="Consolas")

    # ==================== SLIDE 11: DEMO UI 1 ====================
    s11 = prs.slides.add_slide(blank)
    set_bg(s11, CANVAS)
    add_top_strip(s11, "Tampilan Aplikasi Berjalan", "Dashboard, Transaksi & Target Tabungan", 11)

    add_rect(s11, Inches(0.55), Inches(1.38), Inches(7.35), Inches(5.72), WHITE, BORDER)
    add_text(s11, Inches(0.75), Inches(1.48), Inches(6.9), Inches(0.3), "Halaman Dashboard — Kartu KPI, Donut Chart & Rekomendasi Keuangan", size=12, bold=True, color=DEEP_NAVY)
    add_image_fit(s11, "ui_01_dashboard.png", Inches(0.65), Inches(1.82), Inches(7.15), Inches(5.18))

    add_rect(s11, Inches(8.12), Inches(1.38), Inches(4.65), Inches(2.76), WHITE, BORDER)
    add_text(s11, Inches(8.28), Inches(1.46), Inches(4.3), Inches(0.26), "Transaksi, Filter & Pencarian", size=11, bold=True, color=DEEP_NAVY)
    add_image_fit(s11, "ui_02_transaksi.png", Inches(8.2), Inches(1.75), Inches(4.48), Inches(2.32))

    add_rect(s11, Inches(8.12), Inches(4.34), Inches(4.65), Inches(2.76), WHITE, BORDER)
    add_text(s11, Inches(8.28), Inches(4.42), Inches(4.3), Inches(0.26), "Target Tabungan & Progres", size=11, bold=True, color=DEEP_NAVY)
    add_image_fit(s11, "ui_03_tabungan.png", Inches(8.2), Inches(4.71), Inches(4.48), Inches(2.32))

    # ==================== SLIDE 12: DEMO UI 2 ====================
    s12 = prs.slides.add_slide(blank)
    set_bg(s12, CANVAS)
    add_top_strip(s12, "Tampilan Aplikasi Berjalan", "Portofolio Investasi & Simulator Skenario Untung/Rugi", 12)

    add_rect(s12, Inches(0.55), Inches(1.38), Inches(5.98), Inches(4.85), WHITE, BORDER)
    add_text(s12, Inches(0.75), Inches(1.48), Inches(5.6), Inches(0.3), "Manajemen Portofolio (Deposito, Reksa Dana, Saham)", size=12, bold=True, color=DEEP_NAVY)
    add_image_fit(s12, "ui_04_portofolio.png", Inches(0.65), Inches(1.82), Inches(5.78), Inches(4.3))

    add_rect(s12, Inches(6.78), Inches(1.38), Inches(5.98), Inches(4.85), WHITE, BORDER)
    add_text(s12, Inches(6.98), Inches(1.48), Inches(5.6), Inches(0.3), "Kuesioner Profil Risiko & Simulasi Pasar", size=12, bold=True, color=DEEP_NAVY)
    add_image_fit(s12, "ui_05_simulator.png", Inches(6.88), Inches(1.82), Inches(5.78), Inches(4.3))

    add_rect(s12, Inches(0.55), Inches(6.38), Inches(12.21), Inches(0.72), DEEP_NAVY, None)
    add_text(s12, Inches(0.8), Inches(6.54), Inches(11.7), Inches(0.4),
             "Hasil Simulasi Optimis (+18% / 12 bln):  Deposito +5,25% (Stabil)   |   Reksa Dana +15,30% (Moderat)   |   Saham BBCA +23,20% (Agresif)",
             size=12.5, bold=True, color=WHITE, align=PP_ALIGN.CENTER)

    # ==================== SLIDE 13: HASIL PENGUJIAN ====================
    s13 = prs.slides.add_slide(blank)
    set_bg(s13, CANVAS)
    add_top_strip(s13, "Pengujian & Verifikasi", "Hasil Eksekusi 12 Skenario Pengujian Otomatis", 13)

    # Kiri: Big Score Card
    add_rect(s13, Inches(0.6), Inches(1.42), Inches(3.55), Inches(5.65), EMERALD, None)
    add_text(s13, Inches(0.8), Inches(2.05), Inches(3.15), Inches(1.1), "12 / 12", size=54, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
    add_text(s13, Inches(0.8), Inches(3.2), Inches(3.15), Inches(0.45), "SKENARIO LULUS (100%)", size=15, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
    add_text(s13, Inches(0.85), Inches(3.9), Inches(3.05), Inches(2.6),
             "Dieksekusi melalui kelas finsim.test.PengujianFinSim.\n\nSeluruh validasi aturan bisnis, custom exception, simulasi polimorfik untung/rugi, evaluasi profil risiko, dan persistensi berkas lokal berjalan tanpa kegagalan.",
             size=12, color=RGBColor(236, 253, 245), align=PP_ALIGN.CENTER)

    # Kanan: Tabel 4 kelompok pengujian
    groups = [
        ("T01 – T04  |  Transaksi & Exception", "Pemasukan valid, pengeluaran valid, penolakan nominal <= 0 (NominalTidakValidException), dan penolakan pengeluaran melebihi saldo (SaldoTidakCukupException)."),
        ("T05 – T08  |  Tabungan & Portofolio", "Alokasi target tabungan hingga status TERCAPAI (100%), pembelian aset memotong saldo dengan Net Worth konsisten, pencairan aset, serta AsetTidakDitemukanException."),
        ("T09 – T10  |  Simulasi Polimorfik", "Skenario OPTIMIS menghasilkan return Saham > Reksa Dana > Deposito; skenario KRISIS membuktikan Deposito tetap tumbuh positif sementara Saham terkoreksi."),
        ("T11 – T12  |  Rekomendasi & Persistensi", "Kuesioner menghasilkan Konservatif/Moderat/Agresif dengan pemisahan konsumsi riil; simpan & muat DataStorage menjaga keutuhan Net Worth dan seluruh aset."),
    ]
    for i, (ghead, gdesc) in enumerate(groups):
        gy = Inches(1.42 + i * 1.44)
        add_rect(s13, Inches(4.42), gy, Inches(8.3), Inches(1.3), WHITE, BORDER)
        add_text(s13, Inches(4.65), gy + Inches(0.14), Inches(6.6), Inches(0.32), ghead, size=13, bold=True, color=DEEP_NAVY)
        pill = add_rect(s13, Inches(11.45), gy + Inches(0.14), Inches(1.05), Inches(0.3), RGBColor(220, 252, 231), None)
        add_text(s13, Inches(11.45), gy + Inches(0.16), Inches(1.05), Inches(0.26), "LULUS", size=10, bold=True, color=EMERALD, align=PP_ALIGN.CENTER)
        add_text(s13, Inches(4.65), gy + Inches(0.5), Inches(7.85), Inches(0.74), gdesc, size=11.5, color=MUTED)

    # ==================== SLIDE 14: PEMBAGIAN TUGAS & KESIMPULAN ====================
    s14 = prs.slides.add_slide(blank)
    set_bg(s14, CANVAS)
    add_top_strip(s14, "Penutup", "Pembagian Tugas Kelompok & Kesimpulan", 14)

    role_colors = [DEEP_NAVY, BLUE, EMERALD]
    for i, m in enumerate(cfg["anggota"]):
        mx = Inches(0.6 + i * 4.15)
        add_rect(s14, mx, Inches(1.45), Inches(3.88), Inches(2.95), WHITE, BORDER)
        add_rect(s14, mx, Inches(1.45), Inches(3.88), Inches(0.1), role_colors[i], None, rounded=False)
        add_text(s14, mx + Inches(0.22), Inches(1.7), Inches(3.44), Inches(0.3), f"NPM {m['nim']}", size=11.5, bold=True, color=role_colors[i])
        add_text(s14, mx + Inches(0.22), Inches(2.02), Inches(3.44), Inches(0.45), m["nama"], size=15.5, bold=True, color=INK)
        add_text(s14, mx + Inches(0.22), Inches(2.6), Inches(3.44), Inches(1.6), m["peran"], size=12, color=MUTED)

    # Kesimpulan + Repo Footer
    add_rect(s14, Inches(0.6), Inches(4.7), Inches(12.13), Inches(2.35), DEEP_NAVY, None)
    add_text(s14, Inches(0.95), Inches(4.92), Inches(11.4), Inches(0.35), "KESIMPULAN", size=12, bold=True, color=EMERALD)
    add_text(s14, Inches(0.95), Inches(5.3), Inches(11.4), Inches(0.9),
             "Aplikasi FinSim berhasil menerapkan tahapan OOA, OOD, dan seluruh pilar OOP Java untuk membantu pengelolaan keuangan pribadi, evaluasi profil risiko, serta simulasi skenario untung dan rugi portofolio investasi.",
             size=13.5, color=WHITE)
    add_text(s14, Inches(0.95), Inches(6.35), Inches(11.4), Inches(0.4),
             f"Repository Source Code:  {cfg['repo_url']}    |    Terima Kasih",
             size=12, bold=True, color=RGBColor(147, 197, 253))

    prs.save(OUT_PPTX)
    print(f"Generated redesigned PPTX: {OUT_PPTX} ({len(prs.slides)} slides)")


if __name__ == "__main__":
    generate()
