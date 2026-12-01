package com.example.diariviatges.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.diariviatges.model.RouteEntry

/**
 * EMMAGATZEMATGE EXTERN (Storage Access Framework, SAF).
 *
 * Dos botons per a la PostalScreen:
 *  1) "Exportar Crònica (.md / .txt)": obre el selector de carpetes del sistema
 *     (ActivityResultContracts.CreateDocument) perquè l'usuari triï ON desar el
 *     fitxer (Documents, Descàrregues...). NO cal cap permís d'emmagatzematge:
 *     és l'usuari qui concedeix l'accés a aquell fitxer concret.
 *  2) "Compartir": Intent.ACTION_SEND per enviar el text per WhatsApp, correu...
 */
@Composable
fun ExportActions(route: RouteEntry) {
    val context = LocalContext.current

    // Registrem el "contracte" CreateDocument("text/plain"):
    //  - launch(nomSuggerit) obre el selector del sistema ("Desar com a...").
    //  - quan l'usuari tria carpeta/nom, torna aquí amb un Uri (o null si cancel·la).
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        if (uri == null) {
            Toast.makeText(context, "Exportació cancel·lada", Toast.LENGTH_SHORT).show()
        } else {
            val ok = writeTextToUri(context, uri, route.toChronicleText())
            Toast.makeText(
                context,
                if (ok) "Crònica exportada correctament" else "Error en exportar la crònica",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = { exportLauncher.launch(suggestedFileName(route)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.FileDownload, contentDescription = null)
            Text("  Exportar Crònica (.md / .txt)")
        }
        OutlinedButton(
            onClick = { shareText(context, route) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Text("  Compartir")
        }
    }
}

/** Nom de fitxer proposat: "cronica_<nom-de-la-ruta>.txt" sense caràcters estranys. */
fun suggestedFileName(route: RouteEntry): String {
    val slug = route.routeName.trim().lowercase()
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
        .ifEmpty { "ruta" }
    return "cronica_$slug.txt"
}

/**
 * Escriu el text a l'Uri que ha triat l'usuari amb el ContentResolver.
 * Retorna true si s'ha pogut escriure. "use" tanca el flux automàticament.
 */
private fun writeTextToUri(context: Context, uri: Uri, text: String): Boolean =
    try {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(text.toByteArray(Charsets.UTF_8))
        } != null
    } catch (e: java.io.IOException) {
        false
    }

/** Obre el selector d'apps del sistema (WhatsApp, correu...) amb el text de la crònica. */
private fun shareText(context: Context, route: RouteEntry) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, route.routeName)
        putExtra(Intent.EXTRA_TEXT, route.toChronicleText())
    }
    context.startActivity(Intent.createChooser(intent, "Compartir crònica"))
}
