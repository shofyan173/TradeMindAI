# TradeMind AI

Native Android Kotlin + Jetpack Compose. Minimum Android 8.0 (API 26).

## Fitur pada branch ini
- Dashboard teknikal lokal menggunakan data demo (bukan harga pasar live).
- Basis pengetahuan trading offline: chart reading, candlestick, market structure/BOS/CHoCH, support-resistance, RSI, MACD, EMA/SMA, Bollinger Bands, ATR, volume/order flow, pola grafik, Fibonacci, risk management, SL/TP, forex/crypto, multi-timeframe, strategi, psikologi, ICT/SMC, Elliott/Wyckoff, jurnal/backtest.
- Gemini Direct API (BYOK): API key terenkripsi Android Keystore AES/GCM, daftar model dari API, filter model Gemini >= 3.5, tes koneksi, pemilihan model, dan chat cloud.
- Accessibility Screen Reader opsional; pengguna harus mengaktifkannya manual.
- GitHub Actions membangun APK debug dan mengunggah artifact.

## Build
```bash
gradle :app:assembleDebug
```
Artifact: `app/build/outputs/apk/debug/app-debug.apk`.

## Gemini setup
1. Buat API key melalui Google AI Studio.
2. Buka aplikasi → Pengaturan AI.
3. Masukkan key langsung di perangkat (jangan kirim melalui chat, commit, atau hardcode).
4. Simpan → Test API Connection → pilih model Gemini >= 3.5.
5. Kembali ke AI Chat. Tanpa model terpilih, aplikasi memakai basis pengetahuan offline.

Direct mobile API key adalah BYOK untuk penggunaan pribadi/testing. Enkripsi Android Keystore melindungi key saat tersimpan, tetapi key tetap berisiko terekspos ketika aplikasi berjalan. Untuk produksi multi-pengguna, gunakan backend proxy, pembatasan key, kuota, dan monitoring biaya.

## Status dan batasan
- Harga BTC dan indikator dashboard masih data simulasi.
- Knowledge base offline adalah edukasi berbasis pencocokan topik, bukan model bahasa umum.
- Gemini chat memerlukan internet, API key valid, model tersedia pada project, dan kuota.
- Analisis chart gambar, feed harga live, multi-timeframe live, voice streaming, kamera, screen sharing, dan alert pasar belum diimplementasikan.
- Accessibility membaca teks UI yang tersedia melalui accessibility node; bukan pembaca piksel chart.
- Output trading bukan nasihat keuangan dan tidak menjamin hasil.

## Android 14
Jika muncul "Pengaturan terbatas": Info aplikasi → menu tiga titik → Izinkan pengaturan terbatas, lalu Aksesibilitas → Aplikasi terinstal → TradeMind AI Screen Reader. Aktifkan hanya jika memahami konsekuensi izin Accessibility.
