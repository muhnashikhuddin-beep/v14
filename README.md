# Kalender Falak v85

Proyek Android *Kalender Falak* siap build otomatis melalui **GitHub Actions** (tanpa perlu install Android Studio).

## Pembaruan Utama (v85)
- **Default Adzan Subuh Baru:** Audio Adzan Subuh (*Ash-shalatu khairum minan-naum*) ditanam langsung di `res/raw/adzan_subuh_default.mp3` sebagai nada default khusus waktu Subuh, sementara waktu sholat lainnya default menggunakan nada dering sederhana (saklar aktif/nonaktif utama & per waktu tetap tersedia).
- **3 Pilihan Widget Layar Utama:**
  - *Kalender Falak* (lengkap: jam, sholat berikutnya, sisa waktu, 5 waktu, lokasi desa, tanggal, agenda).
  - *Jam & Tanggal (Tengah)* (jam sangat besar rata tengah + lencana WIB/WIS adaptif tema + tanggal Masehi/Pasaran/Hijriyah).
  - *Jam & Tanggal (Ringkas)* (dua sisi hemat tinggi: jam besar kiri + tanggal lengkap kanan).
- **Menu Gerhana 3 Metode:** Ephemeris (Versi Markaz toposentris & Versi Global), Qath'i Al Anwar (Hal. 48–64), dan Taqribi Al Anwar, dengan navigasi tombol *Back* berjenjang.
- **Perbaikan Audit Menyeluruh:** Memperbaiki referensi `DayData` (`hijriStr`/`masehiStr`) dan sinkronisasi payload JSON pada kedua widget jam baru, koordinasi watchdog multi-widget, auto-refresh & pembersihan cache Gerhana saat ubah markaz/WIB-WIS/ΔT, reset notifikasi sholat di tombol Reset Awal, serta pembaruan Pedoman.

## Cara Build APK di GitHub Actions
1. Ekstrak seluruh isi arsip ini ke repositori GitHub Anda.
2. Push ke branch `main` atau jalankan workflow **Build Kalender Falak APK** secara manual di tab **Actions**.
3. Unduh artefak **`Kalender-Falak-v85.apk`** setelah build selesai.
