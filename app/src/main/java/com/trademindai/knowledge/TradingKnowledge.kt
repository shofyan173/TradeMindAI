package com.trademindai.knowledge

object TradingKnowledge {
    private data class Topic(val terms: List<String>, val materialIndex: Int)
    private val material = listOf(
        "CANDLESTICK" to "Candlestick merangkum open, high, low, close. Body besar menunjukkan dominasi; wick panjang menunjukkan penolakan; doji menandakan keraguan. Hammer, pin bar, dan engulfing perlu konfirmasi lokasi, tren, serta candle berikutnya.",
        "PRICE ACTION & MARKET STRUCTURE" to "HH/HL menunjukkan struktur naik; LH/LL menunjukkan struktur turun. BOS adalah penembusan swing penting searah struktur; CHoCH adalah indikasi awal perubahan karakter. Validasi dengan candle close dan konteks, bukan wick semata.",
        "SUPPORT & RESISTANCE" to "Support/resistance adalah zona reaksi harga, bukan garis presisi. Breakout perlu penutupan dan penerimaan harga di luar zona; retest menguji zona; fakeout adalah breakout gagal. Zona dapat ditembus.",
        "RSI" to "RSI mengukur momentum 0–100. Area >70 sering disebut overbought dan <30 oversold, tetapi tren kuat dapat bertahan lama di area ekstrem. Cari divergence dan konfirmasi price action; jangan otomatis sell di 70 atau buy di 30.",
        "MACD" to "MACD membandingkan EMA cepat dan lambat; signal adalah rata-rata MACD; histogram menunjukkan jarak keduanya. Persilangan dan divergence memberi petunjuk momentum, tetapi MACD lagging dan sering whipsaw di pasar sideways.",
        "EMA & SMA" to "SMA memberi bobot sama pada periode; EMA memberi bobot lebih besar pada data terbaru. EMA20/50/200 sering jadi referensi tren, bukan level pasti. Golden/death cross terlambat dan perlu konteks.",
        "BOLLINGER BANDS & ATR" to "Bollinger Bands melebar saat volatilitas naik dan menyempit saat turun; sentuhan pita bukan sinyal reversal otomatis. ATR mengukur volatilitas, bukan arah, dan dapat membantu menyesuaikan stop terhadap kondisi pasar.",
        "VOLUME & ORDER FLOW" to "Bandingkan volume dengan rata-rata dan pergerakan harga. Order book dapat berubah/dibatalkan. Likuiditas sering terkumpul di sekitar swing high/low. Klaim absorption atau imbalance membutuhkan data order-flow yang sesuai.",
        "POLA GRAFIK" to "Pola umum: head and shoulders, double top/bottom, triangle, flag, pennant, wedge. Tunggu breakout dan konfirmasi; target pola hanya estimasi dan pola bisa gagal.",
        "FIBONACCI" to "Retracement umum: 38,2%, 50%, 61,8%; extension dapat menjadi area target. Tarik konsisten dari swing ke swing. Level bukan support/resistance otomatis; cari confluence.",
        "RISK MANAGEMENT" to "Tentukan risiko uang sebelum entry. Ukuran posisi dihitung dari ekuitas, persentase risiko, jarak entry-stop, dan nilai per poin/kontrak. Perhitungkan spread, fee, slippage, funding, dan gap. Hindari revenge trading.",
        "STOP LOSS & TAKE PROFIT" to "Stop ditempatkan pada titik invalidasi dengan buffer sesuai volatilitas dan spread, bukan digeser menjauh karena takut rugi. Target dapat memakai level berikutnya atau rasio reward/risk. Rencanakan sebelum entry.",
        "FOREX & CRYPTO" to "Forex: pasangan mata uang, pip, lot, spread, swap, sesi, kalender ekonomi. Crypto spot berarti memiliki aset; futures/perpetual melibatkan kontrak, funding, leverage, dan liquidation. Leverage memperbesar untung maupun rugi.",
        "MULTI-TIMEFRAME" to "Timeframe tinggi (D1/H4) untuk tren dan zona; menengah (H1/M15) untuk struktur; rendah untuk timing. Sinyal kecil yang melawan tren besar perlu kehati-hatian. Tetapkan aturan yang konsisten.",
        "STRATEGI TRADING" to "Scalping: target kecil/frekuensi tinggi; day trading: intraday; swing: beberapa sesi; trend following mengikuti tren; mean reversion mencari kembali ke rata-rata. Setiap strategi butuh aturan entry/exit, risiko, dan pengujian.",
        "PSIKOLOGI TRADING" to "FOMO adalah entry karena takut tertinggal; revenge trading adalah transaksi untuk membalas loss. Gunakan checklist, batas rugi harian, jeda setelah loss, dan jurnal. Tidak entry juga keputusan valid.",
        "ICT / SMC" to "Istilah umum: liquidity sweep, order block, fair value gap, breaker, premium/discount, market structure shift. Definisi berbeda antar-pengajar; buat definisi operasional konsisten dan uji. Zona bukan jaminan reaksi.",
        "ELLIOTT WAVE & WYCKOFF" to "Elliott Wave memetakan gelombang impulsif/korektif dan dapat subjektif. Wyckoff membahas akumulasi, markup, distribusi, markdown serta relasi harga-volume. Gunakan skenario alternatif dan invalidasi.",
        "JURNAL & BACKTEST" to "Catat instrumen, timeframe, setup, entry/stop/target, risiko, hasil dalam R, biaya, screenshot, emosi. Backtest hindari look-ahead bias dan overfitting; evaluasi expectancy, drawdown, profit factor, dan out-of-sample.",
        "CHART READING" to "Mulai dari instrumen dan timeframe. Identifikasi tren/range, tandai zona support-resistance, baca struktur dan candle, periksa volume/indikator, lalu tentukan invalidasi, stop, target, dan ukuran posisi sebelum entry."
    )
    private val topics = listOf(
        Topic(listOf("rsi", "relative strength"), 3),
        Topic(listOf("macd"), 4),
        Topic(listOf("ema", "sma", "moving average", "golden cross", "death cross"), 5),
        Topic(listOf("support", "resistance", "breakout", "fakeout", "retest"), 2),
        Topic(listOf("candlestick", "candle", "doji", "engulfing", "pin bar", "hammer"), 0),
        Topic(listOf("bos", "choch", "hh", "hl", "lh", "ll", "price action", "market structure"), 1),
        Topic(listOf("bollinger", "atr", "volatilitas"), 6),
        Topic(listOf("volume", "order flow", "orderbook", "liquidity", "likuiditas"), 7),
        Topic(listOf("fibonacci", "retracement"), 9),
        Topic(listOf("stop loss", "stop-loss", "take profit", "take-profit", "sl", "tp"), 11),
        Topic(listOf("risiko", "risk", "position size", "position sizing", "risk reward", "rr", "drawdown"), 10),
        Topic(listOf("forex", "crypto", "bitcoin", "btc", "pip", "lot", "leverage", "margin", "futures", "spot"), 12),
        Topic(listOf("timeframe", "mtf", "m1", "m5", "m15", "h1", "h4", "daily", "weekly"), 13),
        Topic(listOf("scalping", "swing trading", "day trading", "strategi"), 14),
        Topic(listOf("fomo", "psikologi", "revenge trading", "emosi"), 15),
        Topic(listOf("ict", "smc", "order block", "fair value gap", "fvg"), 16),
        Topic(listOf("elliott", "wyckoff", "accumulation", "distribution"), 17),
        Topic(listOf("jurnal", "journal", "backtest", "expectancy", "win rate"), 18),
        Topic(listOf("chart", "grafik", "analisis"), 19)
    )

    fun answer(question: String): String {
        val q = question.lowercase().trim()
        if (q.isBlank()) return "Tulis pertanyaan trading terlebih dahulu."
        val ranked: List<Pair<Int, Int>> = topics.mapNotNull { topic ->
            val score: Int = topic.terms.fold(0) { total: Int, term: String ->
                total + if (q.contains(term)) { if (term.contains(' ')) 3 else 2 } else 0
            }
            if (score > 0) Pair(topic.materialIndex, score) else null
        }.sortedByDescending { it.second }
        val index = ranked.firstOrNull()?.first
            ?: return "Topik belum ditemukan di basis pengetahuan offline. Coba: RSI, MACD, candlestick, BOS/CHoCH, support-resistance, Fibonacci, leverage, stop-loss, atau risk/reward. Untuk membaca chart aktual diperlukan data harga atau gambar chart."
        return material[index].first + "\n\n" + material[index].second +
            "\n\nMateri edukasi offline, bukan sinyal live atau rekomendasi transaksi. Verifikasi dengan data pasar dan rencana risiko."
    }
}
