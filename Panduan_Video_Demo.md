# Panduan & Naskah Video Demonstrasi Aplikasi (Maksimal 5 Menit)

Sesuai ketentuan `Soal UAS PBO (2026).pdf`, video berdurasi **maksimal 5 menit** dan mencakup 5 bagian berikut:

---

## 0:00 – 0:35 | 1. Identitas Kelompok & Judul Project
- **Tampilan layar:** Slide 1 (Cover `02_Slide_Presentasi.pptx`).
- **Narasi singkat:**
  > "Assalamualaikum warahmatullahi wabarakatuh. Kami dari kelompok Kelas G, mengambil tema **D16: Personal Finance and Investment Simulator** dengan aplikasi berjudul **FinSim**. Anggota kelompok kami adalah Fazwan Fauzul Ulum (257006111189), Ryan Abiella Azhari (257006111192), dan Fakhri Dinal Maulana Putra (257006111205)."

## 0:35 – 1:15 | 2. Penjelasan Singkat Permasalahan & Solusi
- **Tampilan layar:** Slide 2 & Slide 3.
- **Narasi singkat:**
  > "Banyak individu kesulitan memantau arus kas, memisahkan dana tabungan dengan dana investasi, serta tidak mengetahui dampak skenario naik-turunnya pasar terhadap profil risiko mereka. Solusinya adalah **FinSim**, aplikasi desktop berbasis Java yang menggabungkan pencatatan pemasukan/pengeluaran, target tabungan, evaluasi profil risiko, rekomendasi alokasi aset, dan simulator untung/rugi portofolio."

## 1:15 – 2:25 | 3. Penerapan Konsep PBO (OOA, OOD, OOP)
- **Tampilan layar:** Slide 7 (Design Class Diagram) & Slide 10 (Implementasi OOP) atau buka kode Java (`Transaksi.java`, `AsetInvestasi.java`, `DompetKeuangan.java`).
- **Narasi singkat:**
  > "Kami merancang FinSim dari tahap OOA hingga OOP dengan seluruh pilar PBO:
  > - **Encapsulation & Abstraction:** Kelas abstrak `Transaksi` dan `AsetInvestasi` menjaga validasi atribut sensitif seperti nominal dan modal.
  > - **Inheritance & Polymorphism:** `Pemasukan` dan `Pengeluaran` mewarisi `Transaksi` dengan override `hitungDampakSaldo()`. `Deposito`, `ReksaDana`, dan `Saham` mewarisi `AsetInvestasi` dan mengimplementasikan interface `Simulatable` dengan rumus simulasi risiko yang berbeda.
  > - **Composition & Aggregation:** `Pengguna` memiliki `DompetKeuangan` dan `PortofolioInvestasi`.
  > - **Collection & Exception Handling:** Menggunakan `ArrayList`, `LinkedHashMap`, serta custom exception seperti `SaldoTidakCukupException` dan `NominalTidakValidException`."

## 2:25 – 4:30 | 4. Demonstrasi Fungsionalitas Aplikasi (Live App)
Jalankan `run_app.bat` lalu tunjukkan secara urut:
1. **Tab 1 (Dashboard):** Tunjukkan 4 kartu KPI, grafik alokasi portofolio aktual vs target ideal, dan panel **Rekomendasi Penasihat Keuangan**.
2. **Tab 2 (Pemasukan & Pengeluaran):**
   - Tambah 1 Pemasukan (misal Bonus Rp 1.000.000) -> saldo bertambah.
   - Uji validasi gagal: input pengeluaran melebihi saldo -> muncul pop-up `SaldoTidakCukupException`!
3. **Tab 3 (Target Tabungan):**
   - Alokasikan dana Rp 500.000 ke salah satu target -> progress bar bergerak naik.
4. **Tab 4 (Portofolio Investasi):**
   - Tunjukkan 3 jenis aset (`Deposito`, `ReksaDana`, `Saham`), coba beli atau cairkan aset.
5. **Tab 5 (Simulator & Profil Risiko):**
   - Jalankan kuesioner profil risiko (misal pilih agresif) -> lihat rekomendasi di Dashboard berubah.
   - Pilih skenario **Optimis (+18%)** -> klik *Jalankan Simulasi* -> tunjukkan Saham naik paling tinggi, Deposito stabil.
   - Ganti ke skenario **Krisis (-28%)** -> klik *Jalankan Simulasi* -> tunjukkan **Polimorfisme**: Deposito tetap positif (+5%), Reksa Dana turun moderat, Saham turun tajam!
   - Klik **Simpan Data** -> tunjukkan file tersimpan di `data/finsim_data.dat` & `data/ringkasan_keuangan.csv`.

## 4:30 – 5:00 | 5. Pengujian & Kesimpulan
- **Tampilan layar:** Output terminal `PengujianFinSim` (12/12 PASS) & Slide 14 (Kesimpulan).
- **Narasi singkat:**
  > "Seluruh 12 skenario pengujian otomatis lulus 100%, mencakup validasi transaksi, exception handling, simulasi polimorfik, rekomendasi, dan persistensi file. Kesimpulannya, FinSim membuktikan penerapan paradigma PBO yang modular untuk mengelola keuangan pribadi dan simulasi investasi. Terima kasih."

---
**Catatan Upload:** Upload video MP4 ke YouTube (Unlisted/Public) atau Google Drive (*Anyone with the link can view*), lalu tempelkan URL-nya ke dalam file `03_Link_Video.txt`.
