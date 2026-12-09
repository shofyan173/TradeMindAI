package com.trademindai.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun GeminiApiSettingsScreen(
    keyStore: SecureApiKeyStore,
    client: GeminiDirectClient,
    onModelSelected: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var apiKey by remember { mutableStateOf("") }
    var models by remember { mutableStateOf(emptyList<GeminiModel>()) }
    var selected by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Masukkan API key Gemini milikmu.") }
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { apiKey = keyStore.read().orEmpty() }
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("GEMINI DIRECT API", style = MaterialTheme.typography.titleMedium)
        Text("API key disimpan terenkripsi di perangkat. Minimum model Gemini 3.5.")
        OutlinedTextField(apiKey, { apiKey=it }, Modifier.fillMaxWidth(),
            label={ Text("Gemini API key") }, singleLine=true, visualTransformation=PasswordVisualTransformation())
        Button(onClick={
            runCatching { keyStore.save(apiKey.trim()) }
                .onSuccess { status="API key tersimpan di perangkat." }
                .onFailure { status="Gagal menyimpan: ${it.message}" }
        }, enabled=apiKey.isNotBlank() && !busy, modifier=Modifier.fillMaxWidth()) { Text("Simpan API Key") }
        Button(onClick={
            scope.launch {
                busy=true; status="Menguji koneksi dan mengambil daftar model..."
                runCatching { keyStore.save(apiKey.trim()); client.listEligibleModels() }
                    .onSuccess { found ->
                        models=found; selected=found.firstOrNull()?.name.orEmpty()
                        if(selected.isNotBlank()) onModelSelected(selected)
                        status=if(found.isEmpty()) "Tidak ada model >=3.5 tersedia untuk key ini." else "Koneksi berhasil: ${found.size} model tersedia."
                    }.onFailure { status="Tes gagal: ${it.message}" }
                busy=false
            }
        }, enabled=apiKey.isNotBlank() && !busy, modifier=Modifier.fillMaxWidth()) {
            Text(if(busy) "Memeriksa..." else "Test API Connection")
        }
        TextButton(onClick={ expanded=true }, enabled=models.isNotEmpty()) {
            Text(if(selected.isBlank()) "Pilih model" else selected)
        }
        DropdownMenu(expanded, { expanded=false }) {
            models.forEach { model -> DropdownMenuItem(
                text={ Text("${model.name} — ${model.displayName}") },
                onClick={ selected=model.name; expanded=false; onModelSelected(model.name) }
            ) }
        }
        Text(status)
        TextButton(onClick={ keyStore.delete(); apiKey=""; models=emptyList(); selected=""; status="API key dihapus." }) {
            Text("Hapus API Key")
        }
        Text("Catatan keamanan: enkripsi melindungi key saat tersimpan, tetapi key masih dapat diekspos saat aplikasi berjalan. Batasi key dan pantau kuota/tagihan. Untuk produksi, backend proxy lebih aman daripada menyimpan key di aplikasi.")
    }
}
