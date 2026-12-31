# ViralHookBank

Aplikasi desktop Java Swing + JDBC + MySQL untuk mengelola ide hook konten kreator, jadwal produksi, dan mode teleprompter saat syuting. Dikembangkan di Apache NetBeans untuk proyek Pemrograman Berbasis Objek.

## Fitur Utama
- Creator Desk UI: Tema gelap berbasis Slate dengan indikator status fungsional (Amber untuk Syuting, Mint untuk Selesai).
- Workspace 2-Zona (JSplitPane): Navigasi daftar ide dan editor inline tanpa dialog modal yang terpecah, dilengkapi filter platform, pencarian, penanda favorit, dan bucket jadwal (JadwalBucket).
- Manajemen Varian & Status: Tambah, ubah, duplikasi varian hook, dan perbarui status produksi melalui IdeKontenDAO.
- Mode Syuting (ShootNowDialog): Tampilan teleprompter fokus dengan estimasi durasi baca hook, pintasan Esc untuk menutup dialog, serta sinkronisasi status ke tabel utama.

## Struktur Proyek
ViralHookBank/
├── build.xml
├── manifest.mf
├── nbproject/
├── lib/
└── src/
    ├── dao/        # Akses MySQL/JDBC (IdeKontenDAO, JadwalBucket)
    ├── model/      # Model data & enum (IdeKonten, Platform, StatusProduksi)
    └── ui/         # Antarmuka (MainFrame, ShootNowDialog, StudioTheme)

## Prasyarat & Setup Lokal
1. Lingkungan: JDK, Apache NetBeans (Ant), dan MySQL Server.
2. Database: Buat database viralHookBank dan tabel ide_konten (sesuaikan kolom judul, hook, catatan, platform, status_produksi, jadwal_posting, dan favorit dengan IdeKontenDAO).
3. JDBC Driver: Letakkan driver MySQL Connector/J di folder lib/ dan pastikan terdaftar di Libraries proyek NetBeans.
4. Konfigurasi Koneksi: Sesuaikan kredensial koneksi JDBC di kelas DAO/koneksi sebelum menjalankan aplikasi.

## Build & Jalankan
1. Buka folder ViralHookBank di NetBeans.
2. Jalankan Clean and Build (Shift + F11).
3. Jalankan kelas utama yang membuka MainFrame.

## Lesson Learned
- Pemisahan persistence dan UI: menaruh seluruh query SQL dan koneksi JDBC di `IdeKontenDAO` menjaga `MainFrame` dan `ShootNowDialog` tetap fokus ke alur kerja, sehingga perubahan skema atau bug query tidak merembet ke komponen Swing.
- Alur kerja lebih penting daripada sekadar CRUD: mengganti dialog terpisah (`FormIdeDialog`) dengan editor *inline* pada `JSplitPane` serta `ShootNowDialog` membuat aplikasi terasa seperti alat bantu produksi nyata, bukan sekadar tabel tambah-edit-hapus.
- Konsistensi state & validasi: menyatukan pembaruan status produksi, duplikasi varian, dan estimasi durasi baca mencegah data di layar keluar dari kondisi aktual di MySQL.
- Kebersihan rilis & versi: menyaring artefak build (`build/`, `dist/`, `nbproject/private/`) lewat `.gitignore` dan memverifikasi remote/autentikasi sebelum push menjaga riwayat repo tetap rapi.
