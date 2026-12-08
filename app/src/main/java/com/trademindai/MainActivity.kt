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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trademindai.analysis.Indicators
import com.trademindai.accessibility.ScreenReaderService
private val bg=Color(0xFF101827); private val panel=Color(0xFF1B2638); private val mint=Color(0xFF35D0A0); private val muted=Color(0xFF9AA9BC)
class MainActivity: ComponentActivity(){
 override fun onCreate(savedInstanceState: Bundle?){ super.onCreate(savedInstanceState); setContent { App { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } } }
}
@Composable fun App(openSettings:()->Unit){
 val a= remember { Indicators.analyze(Indicators.demo()) }; var q by remember{mutableStateOf("")}; var reply by remember{mutableStateOf("Tanya RSI, MACD, EMA atau manajemen risiko. Chat ini berjalan lokal.") }
 MaterialTheme(colorScheme=darkColorScheme(primary=mint,background=bg,surface=panel)){
  Surface(Modifier.fillMaxSize(),color=bg){
   Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
    Text("TRADEMIND AI",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.Black)
    Text("YOUR MARKET COMPANION",color=mint,fontSize=11.sp)
    Column(Modifier.fillMaxWidth().background(panel,RoundedCornerShape(18.dp)).padding(16.dp)){
     Text("BTC / USD",color=muted); Text("$66,300",color=Color.White,fontSize=32.sp,fontWeight=FontWeight.Bold); Text("DATA DEMO • BUKAN HARGA LIVE",color=muted,fontSize=10.sp)
    }
    Column(Modifier.fillMaxWidth().background(panel,RoundedCornerShape(18.dp)).padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
     Text("ANALISIS TEKNIKAL LOKAL",color=muted,fontSize=12.sp); Text(a.signal,color=mint,fontSize=23.sp,fontWeight=FontWeight.Bold)
     Text("Skor heuristik: "+a.score+"/100 (bukan probabilitas terkalibrasi)",color=muted,fontSize=11.sp)
     Text("RSI(14): "+String.format("%.1f",a.rsi),color=Color.White); Text("EMA20: "+String.format("%.2f",a.ema20)+" | EMA50: "+String.format("%.2f",a.ema50),color=Color.White); Text("MACD: "+String.format("%.2f",a.macd),color=Color.White)
     Text("Tunggu konfirmasi price action dan timeframe lebih tinggi. Jangan entry dari satu indikator saja.",color=Color.White,fontSize=13.sp)
    }
    Column(Modifier.fillMaxWidth().background(panel,RoundedCornerShape(18.dp)).padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
     Text("AI CHAT • MODE LOKAL",color=muted,fontSize=12.sp); Text(reply,color=Color.White)
     OutlinedTextField(q,{q=it},modifier=Modifier.fillMaxWidth(),label={Text("Pertanyaan trading")},singleLine=true)
     Button(onClick={ reply=when { q.isBlank()->"Tulis pertanyaan terlebih dahulu."; q.contains("rsi",true)->"RSI membaca momentum. Level 70/30 adalah referensi, bukan sinyal otomatis."; q.contains("macd",true)->"MACD membandingkan EMA cepat dan lambat. Konfirmasi dengan struktur harga."; q.contains("stop loss",true)->"Tentukan level invalidasi setup dan sesuaikan ukuran posisi dengan jarak stop-loss."; else->"MVP lokal menjelaskan RSI, MACD, EMA dan dasar manajemen risiko. AI cloud belum diatur." }; q="" },modifier=Modifier.fillMaxWidth()){Text("Kirim")}
    }
    Column(Modifier.fillMaxWidth().background(panel,RoundedCornerShape(18.dp)).padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
     Text("PEMBACA LAYAR OPSIONAL",color=muted,fontSize=12.sp)
     Text("Aktifkan sendiri melalui Pengaturan Android. Password diabaikan; teks tidak dikirim otomatis. Chart berbasis gambar mungkin tidak terbaca.",color=Color.White,fontSize=13.sp)
     Button(onClick=openSettings,modifier=Modifier.fillMaxWidth()){Text("Buka pengaturan aksesibilitas")}
     Text("Teks terbaca: "+ScreenReaderService.lastText.take(4).joinToString(" • ").ifBlank{"Belum ada"},color=muted,fontSize=11.sp)
    }
    Text("Belum ada feed harga live, AI vision, atau cloud AI. Sinyal tidak menjamin hasil. Saya bukan penasihat keuangan.",color=muted,fontSize=11.sp)
   }
  }
 }
}
