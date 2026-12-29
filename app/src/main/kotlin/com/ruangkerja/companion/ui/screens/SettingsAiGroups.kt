package com.ruangkerja.companion.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.*
import com.ruangkerja.companion.network.AiProvider
import com.ruangkerja.companion.network.AiSettings
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import com.ruangkerja.companion.ui.assets.*

@Composable
internal fun LanjutanGroup(ai: AiSettings) {
    var enabled by remember { mutableStateOf(ai.advancedEnabled) }
    val hasSaved = remember(enabled) { ai.savedCustomConfig() != null }

    SettingsGroup(title = "", subtitle = Str.groupLanjutanSubtitle) {
        SettingsRow(
            icon = RkrIcon.Sliders.vector(), title = "Aktifkan Fitur Lanjutan",
            desc = when {
                enabled -> "Aktif — pengaturan tambahan di bawah ini dapat digunakan"
                hasSaved -> "Nonaktif — Konfigurasi API tetap tersimpan dan dipakai kembali saat diaktifkan"
                else -> "Nonaktif — aplikasi memakai pengaturan bawaan"
            }
        ) {
            Switch(
                checked = enabled,
                onCheckedChange = { checked ->
                    ai.advancedEnabled = checked
                    enabled = checked
                },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AppAccent, uncheckedThumbColor = Color.White, uncheckedTrackColor = AppBorder)
            )
        }
        if (enabled) {
            SettingsDivider()
            ApiConfigSection(ai)
            SettingsDivider()
            JinaKeySection(ai)
        }
    }
}

@Composable
internal fun JinaKeySection(ai: AiSettings) {
    var expanded by remember { mutableStateOf(false) }
    var key by remember { mutableStateOf(ai.jinaApiKey) }
    var showKey by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    var hasSaved by remember { mutableStateOf(ai.jinaApiKey.isNotBlank()) }
    LaunchedEffect(saved) { if (saved) { kotlinx.coroutines.delay(2200); saved = false } }

    Row(
        Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(if (expanded) RkrIcon.ChevronDown.vector() else RkrIcon.ChevronRight.vector(), null, tint = AppTextDim, modifier = Modifier.size(18.dp))
        Column(Modifier.weight(1f)) {
            Text("Pengambilan Konten Web", color = AppText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text("API key Jina untuk impor catatan dari URL (opsional)", color = AppTextDim, fontSize = 12.sp)
        }
    }

    if (expanded) {
        Spacer(Modifier.height(Spacing.sm))
        Text("Jina API Key", color = AppText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        Text(
            "Opsional. Dapatkan gratis di jina.ai. Dengan key, batas permintaan lebih longgar dan impor dari URL lebih stabil.",
            color = AppTextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 1.dp, bottom = Spacing.sm)
        )
        OutlinedTextField(
            value = key, onValueChange = { key = it }, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("API key...", color = AppTextDim) },
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = { IconButton(onClick = { showKey = !showKey }) { Icon(if (showKey) RkrIcon.EyeOff.vector() else RkrIcon.Eye.vector(), if (showKey) "Sembunyikan kunci" else "Tampilkan kunci", tint = AppTextMuted) } },
            shape = RoundedCornerShape(Radius.control), singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppAccent, unfocusedBorderColor = AppBorder, focusedContainerColor = AppBgMuted, unfocusedContainerColor = AppBgMuted, focusedTextColor = AppText, unfocusedTextColor = AppText, cursorColor = AppAccent)
        )
        Spacer(Modifier.height(Spacing.sm))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            PrimaryBtn(
                if (saved) "Tersimpan" else "Simpan",
                { ai.jinaApiKey = key.trim(); saved = true; hasSaved = true },
                Modifier.weight(1f), enabled = key.isNotBlank(), icon = if (saved) RkrIcon.Success.vector() else RkrIcon.Save.vector()
            )
            if (hasSaved) {
                TextButton(onClick = {
                    ai.jinaApiKey = ""
                    key = ""; hasSaved = false
                }) { Text("Hapus key", color = AppTextMuted, fontSize = 12.sp) }
            }
        }
    }
}

@Composable
internal fun ApiConfigSection(ai: AiSettings) {
    val existing = remember { ai.savedCustomConfig() }
    var expanded by remember { mutableStateOf(false) }
    var selectedProvider by remember { mutableStateOf(existing?.provider ?: AiProvider.GEMINI) }
    var key by remember { mutableStateOf(existing?.key ?: "") }
    var baseUrl by remember { mutableStateOf(existing?.baseUrl ?: "") }
    var model by remember { mutableStateOf(existing?.model ?: "") }
    var showKey by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    var hasSaved by remember { mutableStateOf(existing != null) }
    LaunchedEffect(saved) { if (saved) { kotlinx.coroutines.delay(2200); saved = false } }

    Row(
        Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(if (expanded) RkrIcon.ChevronDown.vector() else RkrIcon.ChevronRight.vector(), null, tint = AppTextDim, modifier = Modifier.size(18.dp))
        Column(Modifier.weight(1f)) {
            Text("Konfigurasi API", color = AppText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text("Gunakan API key sendiri untuk memilih provider atau model AI", color = AppTextDim, fontSize = 12.sp)
        }
    }

    if (expanded) {
        Spacer(Modifier.height(Spacing.sm))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AiProvider.entries.forEach { p ->
                val isSelected = selectedProvider == p
                Box(
                    Modifier.weight(if (p == AiProvider.CUSTOM) 1.6f else 1f).clip(RoundedCornerShape(Radius.control))
                        .background(if (isSelected) AppAccent else AppBgMuted)
                        .border(1.dp, if (isSelected) AppAccent else AppBorder, RoundedCornerShape(Radius.control))
                        .clickable { selectedProvider = p }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(p.label, color = if (isSelected) MaterialTheme.colorScheme.onPrimary else AppTextMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                }
            }
        }

        Spacer(Modifier.height(Spacing.md))

        if (selectedProvider == AiProvider.CUSTOM) {
            Text("Base URL (OpenAI-compatible)", color = AppText, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            OutlinedTextField(
                value = baseUrl, onValueChange = { baseUrl = it }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = Spacing.sm),
                placeholder = { Text("https://api.contoh.com/v1", color = AppTextDim) },
                shape = RoundedCornerShape(Radius.control), singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppAccent, unfocusedBorderColor = AppBorder, focusedContainerColor = AppBgMuted, unfocusedContainerColor = AppBgMuted, focusedTextColor = AppText, unfocusedTextColor = AppText, cursorColor = AppAccent)
            )
            Text("Nama Model", color = AppText, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            OutlinedTextField(
                value = model, onValueChange = { model = it }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = Spacing.sm),
                placeholder = { Text("gpt-4o-mini", color = AppTextDim) },
                shape = RoundedCornerShape(Radius.control), singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppAccent, unfocusedBorderColor = AppBorder, focusedContainerColor = AppBgMuted, unfocusedContainerColor = AppBgMuted, focusedTextColor = AppText, unfocusedTextColor = AppText, cursorColor = AppAccent)
            )
        }

        Text("${selectedProvider.label} API Key", color = AppText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        Text(
            when (selectedProvider) {
                AiProvider.GEMINI -> "Dapatkan gratis di aistudio.google.com/apikey"
                AiProvider.GROQ -> "Dapatkan gratis di console.groq.com/keys"
                AiProvider.CEREBRAS -> "Dapatkan gratis di cloud.cerebras.ai"
                AiProvider.CUSTOM -> "Sesuai key dari provider OpenAI-compatible pilihan Anda"
            },
            color = AppTextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 1.dp, bottom = Spacing.sm)
        )
        OutlinedTextField(
            value = key, onValueChange = { key = it }, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("API key...", color = AppTextDim) },
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = { IconButton(onClick = { showKey = !showKey }) { Icon(if (showKey) RkrIcon.EyeOff.vector() else RkrIcon.Eye.vector(), if (showKey) "Sembunyikan kunci" else "Tampilkan kunci", tint = AppTextMuted) } },
            shape = RoundedCornerShape(Radius.control), singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppAccent, unfocusedBorderColor = AppBorder, focusedContainerColor = AppBgMuted, unfocusedContainerColor = AppBgMuted, focusedTextColor = AppText, unfocusedTextColor = AppText, cursorColor = AppAccent)
        )
        Spacer(Modifier.height(Spacing.sm))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            PrimaryBtn(
                if (saved) "Tersimpan" else "Simpan",
                {
                    ai.saveCustomConfig(selectedProvider, key.trim(), baseUrl.trim(), model.trim())
                    ai.advancedEnabled = true
                    saved = true; hasSaved = true
                },
                Modifier.weight(1f), enabled = key.isNotBlank(), icon = if (saved) RkrIcon.Success.vector() else RkrIcon.Save.vector()
            )
            if (hasSaved) {
                TextButton(onClick = {
                    ai.clearCustomConfig()
                    ai.advancedEnabled = true
                    key = ""; baseUrl = ""; model = ""; selectedProvider = AiProvider.GEMINI; hasSaved = false
                }) { Text("Hapus konfigurasi", color = AppTextMuted, fontSize = 12.sp) }
            }
        }
    }
}
