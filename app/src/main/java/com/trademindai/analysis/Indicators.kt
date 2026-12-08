package com.trademindai.analysis
import kotlin.math.abs
data class Candle(val close: Double)
data class Snapshot(val rsi: Double, val ema20: Double, val ema50: Double, val macd: Double, val signal: String, val score: Int)
object Indicators {
 fun ema(v: List<Double>, n: Int): Double { if (v.isEmpty()) return 0.0; val a=2.0/(n+1.0); return v.drop(1).fold(v.first()) { x,y -> a*y+(1-a)*x } }
 fun rsi(v: List<Double>): Double { val d=v.zipWithNext { a,b -> b-a }.takeLast(14); if(d.isEmpty()) return 50.0; val g=d.filter{it>0}.sum()/14; val l=d.filter{it<0}.sumOf{abs(it)}/14; if(l==0.0) return if(g==0.0) 50.0 else 100.0; return 100-100/(1+g/l) }
 fun analyze(c: List<Candle>): Snapshot { val v=c.map{it.close}; val fast=ema(v,12); val slow=ema(v,26); val e20=ema(v,20); val e50=ema(v,50); val r=rsi(v); val p=(if(fast>slow)1 else -1)+(if(e20>e50)1 else -1)+(if(r in 50.0..68.0)1 else if(r<42)-1 else 0); val s=if(p>=2)"BUY BIAS" else if(p<=-2)"SELL BIAS" else "WAIT / NEUTRAL"; return Snapshot(r,e20,e50,fast-slow,s,(50+abs(p)*12).coerceAtMost(86)) }
 fun demo() = listOf(64100.0,64220.0,64080.0,64400.0,64550.0,64480.0,64720.0,64600.0,64850.0,64920.0,64780.0,65010.0,65120.0,64980.0,65200.0,65350.0,65280.0,65500.0,65420.0,65610.0,65700.0,65580.0,65820.0,65900.0,65780.0,66020.0,66100.0,65980.0,66220.0,66300.0).map(::Candle)
}
