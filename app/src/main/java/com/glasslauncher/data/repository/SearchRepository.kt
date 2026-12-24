package com.glasslauncher.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.SearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.DecimalFormat
import kotlin.math.pow

class SearchRepository(private val context: Context) {

    private val settingsEntries = listOf(
        Triple("Wi-Fi", "Wireless & networks", Settings.ACTION_WIFI_SETTINGS),
        Triple("Bluetooth", "Connected devices", Settings.ACTION_BLUETOOTH_SETTINGS),
        Triple("Display", "Brightness, wallpaper, font", Settings.ACTION_DISPLAY_SETTINGS),
        Triple("Sound", "Volume & vibration", Settings.ACTION_SOUND_SETTINGS),
        Triple("Battery", "Usage & power saver", Settings.ACTION_BATTERY_SAVER_SETTINGS),
        Triple("Apps", "Installed applications", Settings.ACTION_APPLICATION_SETTINGS),
        Triple("Security", "Lock screen & privacy", Settings.ACTION_SECURITY_SETTINGS),
        Triple("Accessibility", "Display & interaction", Settings.ACTION_ACCESSIBILITY_SETTINGS),
        Triple("Date & Time", "Clock & time zone", Settings.ACTION_DATE_SETTINGS),
        Triple("Storage", "Space & files", Settings.ACTION_INTERNAL_STORAGE_SETTINGS),
        Triple("Settings", "System settings", Settings.ACTION_SETTINGS)
    )

    suspend fun search(
        query: String,
        apps: List<AppInfo>,
        hiddenAppIds: Set<String>
    ): List<SearchResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        val results = mutableListOf<SearchResult>()
        val lower = trimmed.lowercase()

        evaluateMath(trimmed)?.let { formatted ->
            results += SearchResult.CalculatorResult(
                expression = trimmed,
                formattedResult = formatted
            )
        }

        val matchingApps = apps
            .filter { it.id !in hiddenAppIds }
            .filter {
                it.label.lowercase().contains(lower) ||
                    it.packageName.lowercase().contains(lower)
            }
            .sortedBy { if (it.label.lowercase().startsWith(lower)) 0 else 1 }
            .take(8)
        results += matchingApps.map { SearchResult.AppResult(it) }

        val matchingSettings = settingsEntries
            .filter { (title, subtitle, _) ->
                title.lowercase().contains(lower) || subtitle.lowercase().contains(lower)
            }
            .take(4)
        results += matchingSettings.map { (title, subtitle, action) ->
            SearchResult.SettingResult(title, subtitle, action)
        }

        if (hasContactsPermission()) {
            results += searchContacts(trimmed)
        }

        results += SearchResult.WebSearchResult(trimmed)
        results
    }

    fun hasContactsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun searchContacts(query: String): List<SearchResult.ContactResult> {
        return runCatching {
            val found = mutableListOf<SearchResult.ContactResult>()
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY
            )
            val selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?"
            val args = arrayOf("%$query%")
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                selection,
                args,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )?.use { cursor ->
                val seen = mutableSetOf<Long>()
                while (cursor.moveToNext() && found.size < 5) {
                    val contactId = cursor.getLong(0)
                    if (!seen.add(contactId)) continue
                    val name = cursor.getString(1) ?: continue
                    val phone = cursor.getString(2)
                    val lookupKey = cursor.getString(3)
                    val lookupUri = ContactsContract.Contacts.getLookupUri(contactId, lookupKey)
                        ?.toString().orEmpty()
                    found += SearchResult.ContactResult(contactId, name, phone, lookupUri)
                }
            }
            found
        }.getOrDefault(emptyList())
    }

    private fun evaluateMath(input: String): String? {
        val cleaned = input.replace(" ", "").replace("×", "*").replace("÷", "/")
        if (cleaned.length < 2) return null
        if (!cleaned.any { it in "+-*/^" }) return null
        if (!cleaned.all { it.isDigit() || it in "+-*/^().%" }) return null

        val value = runCatching { MathParser(cleaned).parse() }.getOrNull() ?: return null
        if (!value.isFinite()) return null
        val format = DecimalFormat("#,##0.######")
        return format.format(value)
    }

    private class MathParser(private val expr: String) {
        private var pos = 0

        fun parse(): Double {
            val result = parseExpression()
            if (pos != expr.length) error("Unexpected character")
            return result
        }

        private fun parseExpression(): Double {
            var left = parseTerm()
            while (pos < expr.length) {
                when (expr[pos]) {
                    '+' -> { pos++; left += parseTerm() }
                    '-' -> { pos++; left -= parseTerm() }
                    else -> return left
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parsePower()
            while (pos < expr.length) {
                when (expr[pos]) {
                    '*' -> { pos++; left *= parsePower() }
                    '/' -> { pos++; left /= parsePower() }
                    '%' -> { pos++; left %= parsePower() }
                    else -> return left
                }
            }
            return left
        }

        private fun parsePower(): Double {
            var left = parseUnary()
            if (pos < expr.length && expr[pos] == '^') {
                pos++
                left = left.pow(parsePower())
            }
            return left
        }

        private fun parseUnary(): Double {
            if (pos < expr.length && expr[pos] == '+') {
                pos++
                return parseUnary()
            }
            if (pos < expr.length && expr[pos] == '-') {
                pos++
                return -parseUnary()
            }
            return parsePrimary()
        }

        private fun parsePrimary(): Double {
            if (pos < expr.length && expr[pos] == '(') {
                pos++
                val inner = parseExpression()
                if (pos >= expr.length || expr[pos] != ')') error("Missing ')'")
                pos++
                return inner
            }
            val start = pos
            while (pos < expr.length && (expr[pos].isDigit() || expr[pos] == '.')) pos++
            if (start == pos) error("Expected number")
            return expr.substring(start, pos).toDouble()
        }
    }
}
