package com.trademindai

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.trademindai.accessibility.ScreenReaderService
import com.trademindai.analysis.Indicators
import com.trademindai.knowledge.TradingKnowledge
import com.trademindai.settings.GeminiApiSettingsScreen
import com.trademindai.settings.GeminiDirectClient
import com.trademindai.settings.SecureApiKeyStore
import kotlinx.coroutines.launch

private val bg = Color(0xFF101827)
private val panel = Color(0xFF1B2638)
private val mint = Color(0xFF35D0A0)
private val muted = Color(0xFF9AA9BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = SecureApiKeyStore(this)
        val gemini = GeminiDirectClient(store)
        setContent {
            App(
                openSettings = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                keyStore = store,
                gemini = gemini
            )
        }
    }
}

@Composable
fun App(openSettings: () -> Unit, keyStore: SecureApiKeyStore, gemini: GeminiDirectClient) {
    val analysis = remember { Indicators.analyze(Indicators.demo()) }
    val scope = rememberCoroutineScope()
    var question by remember { mutableStateOf("") }
    var reply by remember { mutableStateOf("Tanyakan konsep trading atau hubungkan Gemini melalui Pengaturan AI.") }
    var selectedModel by remember { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = darkColorScheme(primary = mint, background = bg, surface = panel)) {
        Surface(Modifier.fillMaxSize(), color = bg) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("TRADEMIND AI", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                Text("YOUR MARKET COMPANION", color = mint, fontSize = 11.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick={ showSettings=false }, modifier=Modifier.weight(1f)) { Text("AI Chat") }
                    OutlinedButton(onClick={ showSettings=true }, modifier=Modifier.weight(1f)) { Text("Pengaturan AI") }
                }
                if (showSettings) {
                    Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp))) {
                        GeminiApiSettingsScreen(keyStore, gemini) { selectedModel=it }
                    }
                } else {
                    Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).padding(16.dp)) {
                        Text("BTC / USD", color=muted)
                        Text("$66,300", color=Color.White, fontSize=32.sp, fontWeight=FontWeight.Bold)
                        Text("DATA DEMO • BUKAN HARGA LIVE", color=muted, fontSize=10.sp)
                    }
                    Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).padding(16.dp),
                        verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text("ANALISIS TEKNIKAL LOKAL", color=muted, fontSize=12.sp)
                        Text(analysis.signal, color=mint, fontSize=23.sp, fontWeight=FontWeight.Bold)
                        Text("Skor heuristik: ${analysis.score}/100 (bukan probabilitas terkalibrasi)", color=muted, fontSize=11.sp)
                        Text("RSI(14): ${"%.1f".format(analysis.rsi)}", color=Color.White)
                        Text("EMA20: ${"%.2f".format(analysis.ema20)} | EMA50: ${"%.2f".format(analysis.ema50)}", color=Color.White)
                        Text("MACD: ${"%.2f".format(analysis.macd)}", color=Color.White)
                        Text("Data indikator berasal dari simulasi lokal. Jangan gunakan sebagai dasar entry.", color=Color.White, fontSize=13.sp)
                    }
                    Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).padding(16.dp),
                        verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        Text(if(selectedModel.isBlank()) "TRADING KNOWLEDGE • OFFLINE" else "GEMINI AI • $selectedModel", color=muted, fontSize=12.sp)
                        Text(reply, color=Color.White, fontSize=14.sp, lineHeight=21.sp)
                        OutlinedTextField(question, { question=it }, Modifier.fillMaxWidth(),
                            label={ Text("Pertanyaan trading") },
                            placeholder={ Text("Contoh: jelaskan RSI divergence dan risikonya") },
                            minLines=2, maxLines=5,
                            keyboardOptions=KeyboardOptions(capitalization=KeyboardCapitalization.Sentences, keyboardType=KeyboardType.Text))
                        Button(onClick={
                            val prompt=question.trim()
                            if(prompt.isNotEmpty() && !busy) {
                                question=""
                                scope.launch {
                                    busy=true
                                    reply="Sedang menganalisis pertanyaan..."
                                    reply=try {
                                        if(selectedModel.isNotBlank()) gemini.generateText(
                                            selectedModel,
                                            "Kamu adalah asisten edukasi trading TradeMind AI. Jawab dalam bahasa Indonesia dengan jelas. Jelaskan asumsi, risiko, invalidasi, dan jangan menjanjikan profit. Jangan mengarang harga live. Pertanyaan: $prompt"
                                        ) else TradingKnowledge.answer(prompt)
                                    } catch(e: Exception) {
                                        "Gemini gagal: ${e.message}\n\nJawaban offline:\n${TradingKnowledge.answer(prompt)}"
                                    }
                                    busy=false
                                }
                            }
                        }, enabled=question.isNotBlank() && !busy, modifier=Modifier.fillMaxWidth()) {
                            Text(if(busy) "Memproses..." else "Kirim")
                        }
                        Text("Chat offline tersedia tanpa API. Gemini memerlukan API key, internet, kuota, dan model yang tersedia.", color=muted, fontSize=11.sp)
                    }
                    Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).padding(16.dp),
                        verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text("PEMBACA LAYAR OPSIONAL", color=muted, fontSize=12.sp)
                        Text("Izinkan pengaturan terbatas pada info aplikasi, lalu aktifkan TradeMind AI Screen Reader di Aksesibilitas → Aplikasi terinstal. Aktifkan hanya jika kamu memahami izin yang diberikan.", color=Color.White, fontSize=13.sp)
                        Button(onClick=openSettings, modifier=Modifier.fillMaxWidth()) { Text("Buka pengaturan aksesibilitas") }
                        Text("Teks terbaca: ${ScreenReaderService.lastText.take(4).joinToString(" • ").ifBlank { "Belum ada" }}", color=muted, fontSize=11.sp)
                    }
                    Text("Belum ada feed harga live, analisis chart gambar, voice live, atau notifikasi pasar. Harga dan indikator di layar adalah data simulasi.", color=muted, fontSize=11.sp)
                }
            }
        }
    }
}
