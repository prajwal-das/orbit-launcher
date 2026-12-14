// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.applist

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.curiouspace.orbit_launcher.OrbitApp
import com.curiouspace.orbit_launcher.R
import com.curiouspace.orbit_launcher.data.SystemSetting
import com.curiouspace.orbit_launcher.data.evalExpression
import com.curiouspace.orbit_launcher.data.formatCalcResult
import com.curiouspace.orbit_launcher.data.rankMatches
import com.curiouspace.orbit_launcher.ui.settings.labelRes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Most results of one kind: search is for finding one thing fast, not for browsing a source. */
private const val MAX_PER_SOURCE = 4

private class ContactHit(val name: String, val uri: Uri)

/** A sum typed into the search box, answered under it; tapping copies the result. */
@Composable
fun CalculatorResult(term: String, contentColor: Color, labelSizeSp: Int) {
    val context = LocalContext.current
    val prefs = (context.applicationContext as OrbitApp).prefs
    val enabled by prefs.searchCalculator.collectAsState(initial = true)
    if (!enabled) return
    val value = remember(term) { evalExpression(term) } ?: return
    val shown = formatCalcResult(value)
    Column(Modifier.fillMaxWidth().clickable { copy(context, shown) }.padding(horizontal = 24.dp, vertical = 12.dp)) {
        SourceLabel(stringResource(R.string.search_section_calculator), contentColor)
        Text("= $shown", color = contentColor, fontSize = (labelSizeSp + 6).sp)
    }
}

/**
 * System screens and contacts that match [term], under the apps. Contacts are queried live as
 * the term changes and held only for as long as the results are on screen.
 */
@Composable
fun SearchExtras(term: String, contentColor: Color, labelSizeSp: Int) {
    val context = LocalContext.current
    val prefs = (context.applicationContext as OrbitApp).prefs
    val settingsOn by prefs.searchSettings.collectAsState(initial = true)
    val contactsOn by prefs.searchContacts.collectAsState(initial = false)

    val labels = SystemSetting.entries.associateWith { stringResource(it.labelRes()) }
    val settingHits = if (settingsOn) {
        remember(term, labels) {
            rankMatches(term, SystemSetting.entries, { labels.getValue(it) }, { it.keywords }, MAX_PER_SOURCE)
                .map { it.item }
        }
    } else {
        emptyList()
    }

    // Typing quickly would otherwise start a query per letter; only the one that survives the
    // pause is run. The permission is checked each time, not once: it can be revoked in Settings
    // while the list is open, and then this must go quiet instead of throwing.
    val contactHits by produceState(emptyList<ContactHit>(), term, contactsOn) {
        value = emptyList()
        if (!contactsOn || term.isBlank()) return@produceState
        delay(150)
        value = withContext(Dispatchers.IO) { queryContacts(context, term.trim()) }
    }

    if (settingHits.isNotEmpty()) {
        Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            SourceLabel(stringResource(R.string.search_section_settings), contentColor, Modifier.padding(horizontal = 24.dp))
            settingHits.forEach { setting ->
                ResultRow(labels.getValue(setting), contentColor, labelSizeSp) { openSetting(context, setting) }
            }
        }
    }
    if (contactHits.isNotEmpty()) {
        Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            SourceLabel(stringResource(R.string.search_section_contacts), contentColor, Modifier.padding(horizontal = 24.dp))
            contactHits.forEach { hit ->
                ResultRow(hit.name, contentColor, labelSizeSp) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, hit.uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceLabel(text: String, contentColor: Color, modifier: Modifier = Modifier) {
    // No style of its own: the ambient one carries the theme's font and the text shadow.
    Text(text, color = contentColor.copy(alpha = 0.6f), fontSize = 12.sp, modifier = modifier)
}

@Composable
private fun ResultRow(text: String, contentColor: Color, labelSizeSp: Int, onClick: () -> Unit) {
    Text(
        text,
        color = contentColor,
        fontSize = labelSizeSp.sp,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 24.dp, vertical = 12.dp),
    )
}

private fun queryContacts(context: Context, term: String): List<ContactHit> {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
        return emptyList()
    }
    return runCatching {
        val uri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_FILTER_URI, Uri.encode(term))
        val projection = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.LOOKUP_KEY,
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
        )
        context.contentResolver.query(uri, projection, null, null, ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
            ?.use { c ->
                buildList {
                    while (c.moveToNext() && size < MAX_PER_SOURCE) {
                        val name = c.getString(2) ?: continue
                        add(ContactHit(name, ContactsContract.Contacts.getLookupUri(c.getLong(0), c.getString(1))))
                    }
                }
            }.orEmpty()
    }.getOrDefault(emptyList())
}

private fun openSetting(context: Context, setting: SystemSetting) {
    val open = { action: String -> context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    // A phone that has dropped one of these screens still has Settings.
    runCatching { open(setting.action) }.onFailure { runCatching { open(Settings.ACTION_SETTINGS) } }
}

private fun copy(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("result", text))
    Toast.makeText(context, context.getString(R.string.search_copied, text), Toast.LENGTH_SHORT).show()
}
