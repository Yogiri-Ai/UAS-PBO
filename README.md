# FinSim — Personal Finance and Investment Simulator (Tema D16)

Proyek Ujian Akhir Semester (UAS) Mata Kuliah **Pemrograman Berorientasi Objek**  
Program Studi Informatika, Fakultas Teknik, Universitas Siliwangi (Semester Ganjil 2026/2027)  
**Dosen Pengampu:** Rohmat Gunawan, M.T.

## Anggota Kelompok (Kelas G)
| No | NIM | Nama Lengkap | Peran Utama |
| :-: | :--- | :--- | :--- |
| 1 | 257006111189 | Fazwan Fauzul Ulum | OOA, Use Case & Conceptual Model, Laporan BAB I–II |
| 2 | 257006111192 | Ryan Abiella Azhari | OOD, Class/Sequence/Activity Diagram, Slide & Video |
| 3 | 257006111205 | Fakhri Dinal Maulana Putra | Implementasi Java OOP & Swing UI, Pengujian, Laporan BAB IV–VI |

---

## Ringkasan Aplikasi
**FinSim** adalah aplikasi desktop berbasis **Java SE (Swing)** untuk mengelola keuangan pribadi dan mensimulasikan perubahan nilai portofolio investasi:
- **Manajemen Arus Kas:** Pencatatan pemasukan & pengeluaran dengan validasi saldo otomatis.
- **Target Tabungan:** Pembuatan target tabungan, alokasi dana dari dompet utama, dan pemantauan progres (%).
- **Portofolio Investasi Polimorfik:** Pengelolaan `Deposito`, `ReksaDana`, dan `Saham` lengkap dengan pencairan aset.
- **Profil Risiko & Rekomendasi Cerdas:** Kuesioner penentu profil (`KONSERVATIF`, `MODERAT`, `AGRESIF`) dan `PenasihatInvestasi` untuk saran dana darurat & *rebalancing*.
- **Simulator Skenario Untung/Rugi:** Simulasi nilai portofolio (`OPTIMIS`, `MODERAT_NAIK`, `STABIL`, `KOREKSI`, `KRISIS`, maupun `Custom %`).
- **Penyimpanan Lokal Persisten:** Serialisasi objek otomatis ke `data/finsim_data.dat` serta ekspor ringkasan CSV ke `data/ringkasan_keuangan.csv`.

---

## Struktur Direktori
```text
src/
└── finsim/
    ├── app/        # MainApp.java (entry point)
    ├── exception/  # KeuanganException, NominalTidakValidException, SaldoTidakCukupException, AsetTidakDitemukanException
    ├── model/      # Pengguna, DompetKeuangan, Transaksi, Pemasukan, Pengeluaran, TargetTabungan,
    │               # PortofolioInvestasi, AsetInvestasi, Deposito, ReksaDana, Saham, Simulatable, Enum
    ├── service/    # PenasihatInvestasi, SimulatorInvestasi
    ├── storage/    # DataStorage (serialisasi & ekspor CSV)
    ├── ui/         # FinSimFrame (Swing GUI 5 tab + grafik visual)
    └── test/       # PengujianFinSim (12 skenario uji otomatis), CaptureUIScreenshots
diagrams/           # Sumber PlantUML & hasil render PNG (OOA, OOD, dan tangkapan layar UI)
scripts/            # Generator otomatis Laporan PDF & Slide PPTX
```

---

## Cara Kompilasi & Menjalankan

### 1. Menjalankan Aplikasi GUI (Windows)
Klik dua kali `run_app.bat`, atau jalankan lewat terminal PowerShell/CMD:
```powershell
mkdir out -ErrorAction SilentlyContinue
$files = Get-ChildItem -Path src -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out finsim.app.MainApp
```

### 2. Menjalankan 12 Skenario Pengujian Otomatis
```powershell
java -cp out finsim.test.PengujianFinSim
```
Seluruh 12 skenario pengujian (`T01`–`T12`) memverifikasi transaksi, target tabungan, transaksi aset investasi, simulasi polimorfik untung/rugi, profil risiko & rekomendasi, custom exception handling, serta persistensi `DataStorage`.
