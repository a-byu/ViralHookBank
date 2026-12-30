# ViralHookBank

Aplikasi desktop Java Swing + JBDC + MySQL untuk mengelola ide hook konten

## Struktur Utama
- 'src/model' - model data & enum ('IdeKonten', 'Status Produksi', dll.)
- 'src/dao' - akses MySQL/JDBC ('IdeKontenDAO', 'JadwalBucket')
- 'src/ui' - antarmuka ('MainFrame', 'ShootNowDialog', 'StudioTheme')

## Setup Singkat
1. Buat Database MySQL dan tabel 'ide_konten'.
2. Pastikan driver JDBC MySQL tersedia di 'lib/'.
3. Buka di NetBeans lalu **Clean and Build**.
