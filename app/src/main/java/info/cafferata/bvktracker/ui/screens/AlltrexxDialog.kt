package info.cafferata.bvktracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import info.cafferata.bvktracker.alltrexx.AlltrexxKoppeling
import kotlinx.coroutines.launch

private const val UITLEG =
    "Als dit aan staat, wordt je positie ongeveer elke 15 seconden gedeeld op alltrexx.live, " +
        "zichtbaar voor iedereen die de kaart bekijkt. Uit = er wordt niets verstuurd."

private const val PRIVACY_URL = "https://cafferata.info/bvk-tracker/privacy.html"

private const val ONTKOPPEL_UITLEG =
    "Je kunt alleen het delen stoppen of ook al je gegevens op alltrexx.live laten verwijderen.\n\n" +
        "Alleen ontkoppelen: je positie wordt niet meer gedeeld. Je eerder gedeelde route en bootnaam blijven " +
        "bewaard volgens ons privacybeleid (maximaal 7 jaar) en je kunt later opnieuw koppelen.\n\n" +
        "Alle gegevens wissen: we verwijderen direct en definitief je tracker, bootnaam en alle opgeslagen " +
        "posities van alltrexx.live. Dit is je recht op gegevenswissing (artikel 17 AVG). Dit kan niet ongedaan " +
        "worden gemaakt. De GPX-bestanden op je telefoon blijven bestaan."

/** Koppelen, aan/uit en ontkoppelen van live meevaren op alltrexx.live (zelfde opzet als iOS Voorkeuren). */
@Composable
fun AlltrexxDialog(onOpenLiveMap: () -> Unit, onDismiss: () -> Unit) {
    val status by AlltrexxKoppeling.status.collectAsState()
    val scope = rememberCoroutineScope()
    var naam by remember { mutableStateOf("") }
    var bezig by remember { mutableStateOf(false) }
    var fout by remember { mutableStateOf<String?>(null) }
    var keuze by remember { mutableStateOf(false) }
    var bevestig by remember { mutableStateOf(false) }
    var wisBezig by remember { mutableStateOf(false) }
    var melding by remember { mutableStateOf<String?>(null) }
    val uri = LocalUriHandler.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Live delen op Alltrexx.live") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (status.gekoppeld) {
                    Text("Gekoppeld als: ${status.naam ?: "—"}")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Live delen")
                        Switch(checked = status.actief, onCheckedChange = { AlltrexxKoppeling.zetActief(it) })
                    }
                } else {
                    Text("Onder deze naam verschijn je op de live kaart van alltrexx.live.")
                    OutlinedTextField(
                        value = naam,
                        onValueChange = { naam = it.take(40); fout = null },
                        label = { Text("Naam van je boot") },
                        placeholder = { Text("Bijv. Zeezwaluw") },
                        singleLine = true,
                        enabled = !bezig,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    )
                }
                fout?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text(UITLEG, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onOpenLiveMap) { Text("Bekijk live kaart") }
            }
        },
        confirmButton = {
            if (status.gekoppeld) {
                TextButton(onClick = onDismiss) { Text("Klaar") }
            } else if (bezig) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                TextButton(
                    enabled = naam.isNotBlank(),
                    onClick = {
                        bezig = true
                        scope.launch {
                            AlltrexxKoppeling.koppel(naam.trim())
                                .onFailure { fout = it.message ?: AlltrexxKoppeling.Fout.Server.message }
                            bezig = false
                        }
                    },
                ) { Text("Koppelen") }
            }
        },
        dismissButton = {
            if (status.gekoppeld) {
                TextButton(onClick = { keuze = true }) {
                    Text("Ontkoppelen", color = MaterialTheme.colorScheme.error)
                }
            } else {
                TextButton(onClick = onDismiss, enabled = !bezig) { Text("Annuleer") }
            }
        },
    )

    if (keuze) {
        AlertDialog(
            onDismissRequest = { if (!wisBezig) keuze = false },
            title = { Text("Ontkoppelen van alltrexx.live") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ONTKOPPEL_UITLEG, fontSize = 14.sp)
                    TextButton(onClick = { uri.openUri(PRIVACY_URL) }) { Text("Meer informatie: privacybeleid") }
                    fout?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    if (wisBezig) CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            },
            confirmButton = {
                Column(horizontalAlignment = Alignment.End) {
                    TextButton(
                        enabled = !wisBezig,
                        onClick = { AlltrexxKoppeling.ontkoppel(); keuze = false; fout = null },
                    ) { Text("Alleen ontkoppelen") }
                    TextButton(enabled = !wisBezig, onClick = { bevestig = true }) {
                        Text(
                            if (fout != null) "Opnieuw proberen" else "Ontkoppelen en alle gegevens wissen",
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    TextButton(enabled = !wisBezig, onClick = { keuze = false; fout = null }) { Text("Annuleer") }
                }
            },
        )
    }

    if (bevestig) {
        AlertDialog(
            onDismissRequest = { bevestig = false },
            text = { Text("Alle gegevens op alltrexx.live definitief verwijderen? Dit kan niet ongedaan worden gemaakt.") },
            confirmButton = {
                TextButton(onClick = {
                    bevestig = false
                    wisBezig = true
                    fout = null
                    scope.launch {
                        AlltrexxKoppeling.wisAlles()
                            .onSuccess { n ->
                                keuze = false
                                melding = if (n > 0) "Je gegevens op alltrexx.live zijn verwijderd ($n posities)."
                                else "Je gegevens op alltrexx.live zijn verwijderd."
                            }
                            .onFailure { fout = it.message ?: AlltrexxKoppeling.Fout.Server.message }
                        wisBezig = false
                    }
                }) { Text("Verwijderen", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { bevestig = false }) { Text("Annuleer") } },
        )
    }

    melding?.let { tekst ->
        AlertDialog(
            onDismissRequest = { melding = null },
            text = { Text(tekst) },
            confirmButton = { TextButton(onClick = { melding = null }) { Text("OK") } },
        )
    }
}
