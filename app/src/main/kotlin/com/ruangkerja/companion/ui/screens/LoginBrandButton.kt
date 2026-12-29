package com.ruangkerja.companion.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.theme.*

internal enum class LoginBrand(val fileName: String?) {
    Google("brand_google"),
    Discord("brand_discord"),
    Facebook("brand_facebook"),
    Email(null)
}

@Composable
internal fun LoginBrandIcon(brand: LoginBrand, modifier: Modifier = Modifier.size(18.dp)) {
    val context = LocalContext.current
    val resId = remember(brand) {
        brand.fileName?.let { context.resources.getIdentifier(it, "drawable", context.packageName) } ?: 0
    }
    when {
        brand == LoginBrand.Email -> Icon(RkrIcon.Mail.vector(), null, modifier, tint = AppText)
        resId != 0 -> Image(painterResource(resId), contentDescription = null, modifier = modifier)
        else -> Icon(RkrIcon.Login.vector(), null, modifier, tint = AppText)
    }
}

@Composable
internal fun LoginBrandButton(
    text: String, brand: LoginBrand, onClick: () -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true, loading: Boolean = false, light: Boolean = false
) {
    val container = if (light) Color.White else AppBgCard
    val content = if (light) Color(0xFF1F1F1F) else AppText
    OutlinedButton(
        onClick = onClick, modifier = modifier.fillMaxWidth().height(52.dp), enabled = enabled && !loading,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = container, contentColor = content,
            disabledContainerColor = container, disabledContentColor = content.copy(alpha = 0.55f)
        ),
        border = if (light) null else BorderStroke(1.dp, AppBorder)
    ) {
        if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = AppAccent)
        else LoginBrandIcon(brand, Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, fontWeight = FontWeight.Medium, fontSize = 16.sp)
    }
}
