package com.ruangkerja.companion.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.*
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*

private enum class EmailMode(val title: String, val action: String, val subtitle: String) {
    SignIn("Masuk dengan Email", "Masuk", "Masukkan email dan kata sandi akun Anda untuk menyinkronkan data Anda."),
    SignUp("Daftar dengan Email", "Daftar", "Buat akun dengan email dan kata sandi (minimal 8 karakter) untuk menyinkronkan data Anda."),
    Reset("Atur Ulang Kata Sandi", "Kirim Tautan", "Masukkan email akun Anda. Bila terdaftar, tautan untuk membuat kata sandi baru akan dikirim ke sana.")
}

private val FieldShape = RoundedCornerShape(14.dp)

@Composable
private fun PasswordField(value: String, onChange: (String) -> Unit, placeholder: String) {
    var visible by remember { mutableStateOf(false) }
    AppInput(
        value = value, onChange = onChange, placeholder = placeholder,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), caps = TextCaps.None,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        shape = FieldShape,
        leading = { Icon(RkrIcon.Lock.vector(), null, tint = AppTextMuted, modifier = Modifier.size(20.dp)) },
        trailing = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    (if (visible) RkrIcon.EyeOff else RkrIcon.Eye).vector(),
                    contentDescription = if (visible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                    tint = AppTextMuted, modifier = Modifier.size(20.dp)
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EmailAuthSheet(masuk: MasukUi, onClose: () -> Unit) {
    val loading by masuk.loading.collectAsState()
    val error by masuk.error.collectAsState()
    val notice by masuk.notice.collectAsState()
    var mode by remember { mutableStateOf(EmailMode.SignIn) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val loadingNow by rememberUpdatedState(loading)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { target -> target != SheetValue.Hidden || !loadingNow }
    )

    fun close() { masuk.clearMessages(); onClose() }
    fun switchTo(next: EmailMode) { masuk.clearMessages(); mode = next }
    fun submit() {
        when (mode) {
            EmailMode.SignIn -> masuk.signInWithEmail(email, password)
            EmailMode.SignUp -> masuk.signUpWithEmail(email, password)
            EmailMode.Reset -> masuk.sendPasswordReset(email)
        }
    }
    val canSubmit = !loading && email.isNotBlank() && (mode == EmailMode.Reset || password.isNotEmpty())
    val awaitingConfirmation = mode == EmailMode.SignUp && notice != null

    ModalBottomSheet(
        onDismissRequest = { if (!loading) close() },
        sheetState = sheetState,
        containerColor = AppBgCard, contentColor = AppText,
        dragHandle = { BottomSheetDefaults.DragHandle(color = AppBorder) }
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.xxl).padding(bottom = Spacing.xl)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(if (awaitingConfirmation) "Cek Email Anda" else mode.title, color = AppText, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { if (!loading) close() }, enabled = !loading) {
                    Icon(RkrIcon.Close.vector(), "Tutup", tint = AppTextMuted, modifier = Modifier.size(22.dp))
                }
            }
            if (awaitingConfirmation) {
                ConfirmationSent(email.trim(), onSignIn = { switchTo(EmailMode.SignIn) }, onChangeEmail = { masuk.clearMessages() })
            } else {
                Text(mode.subtitle, color = AppTextMuted, fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.padding(top = Spacing.xs))
                Spacer(Modifier.height(Spacing.xl))

                AppInput(
                    value = email, onChange = { if (!loading) email = it }, placeholder = "Email Anda",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), caps = TextCaps.None,
                    shape = FieldShape,
                    leading = { Icon(RkrIcon.Mail.vector(), null, tint = AppTextMuted, modifier = Modifier.size(20.dp)) }
                )
                if (mode != EmailMode.Reset) {
                    Spacer(Modifier.height(Spacing.md))
                    PasswordField(password, { if (!loading) password = it }, if (mode == EmailMode.SignUp) "Kata sandi (minimal 8 karakter)" else "Kata sandi")
                }

                notice?.let {
                    Text(it, color = AppText, fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.padding(top = Spacing.sm))
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = Spacing.sm))
                }

                if (mode == EmailMode.SignIn) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        TextButton(onClick = { switchTo(EmailMode.Reset) }, enabled = !loading) {
                            Text("Lupa kata sandi?", color = AppAccent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    Spacer(Modifier.height(Spacing.sm))
                }
                Spacer(Modifier.height(Spacing.sm))

                Button(
                    onClick = { submit() }, enabled = canSubmit,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppAccent, contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = AppAccent.copy(alpha = 0.3f), disabledContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    if (loading) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(Spacing.sm))
                    }
                    Text(if (loading) "Memproses…" else mode.action, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Row(Modifier.fillMaxWidth().padding(top = Spacing.lg), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    when (mode) {
                        EmailMode.SignIn -> SwitchModeLine("Belum punya akun? ", "Daftar", !loading) { switchTo(EmailMode.SignUp) }
                        EmailMode.SignUp -> SwitchModeLine("Sudah punya akun? ", "Masuk", !loading) { switchTo(EmailMode.SignIn) }
                        EmailMode.Reset -> SwitchModeLine("", "Kembali ke Masuk", !loading) { switchTo(EmailMode.SignIn) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfirmationSent(email: String, onSignIn: () -> Unit, onChangeEmail: () -> Unit) {
    Spacer(Modifier.height(Spacing.md))
    Text("Tautan konfirmasi sudah dikirim ke", color = AppTextMuted, fontSize = 16.sp)
    Text(email, color = AppText, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = Spacing.xs))
    Spacer(Modifier.height(Spacing.lg))
    Text(
        "Periksa Kotak Masuk dan folder Spam, lalu ketuk tautannya di ponsel ini.",
        color = AppText, fontSize = 16.sp, lineHeight = 23.sp
    )
    Spacer(Modifier.height(Spacing.md))
    Text(
        "Tidak ada email? Bila alamat ini pernah didaftarkan, langsung masuk atau atur ulang kata sandi.",
        color = AppTextMuted, fontSize = 14.sp, lineHeight = 21.sp
    )
    Spacer(Modifier.height(Spacing.xl))
    Button(
        onClick = onSignIn,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AppAccent, contentColor = MaterialTheme.colorScheme.onPrimary)
    ) { Text("Sudah Konfirmasi, Masuk", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
    Row(
        Modifier.fillMaxWidth().padding(top = Spacing.lg),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SwitchModeLine("Salah alamat? ", "Ganti email", true, onChangeEmail)
    }
}

@Composable
private fun SwitchModeLine(prefix: String, action: String, enabled: Boolean, onClick: () -> Unit) {
    if (prefix.isNotEmpty()) Text(prefix, color = AppTextMuted, fontSize = 14.sp)
    Text(
        action, color = if (enabled) AppAccent else AppTextDim, fontSize = 14.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick).padding(vertical = Spacing.sm)
    )
}

@Composable
internal fun NewPasswordDialog(masuk: MasukUi) {
    val saving by masuk.passwordSaving.collectAsState()
    val error by masuk.passwordError.collectAsState()
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var mismatch by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!saving) masuk.dismissPasswordRecovery() },
        containerColor = AppBgCard,
        shape = RoundedCornerShape(Radius.dialog),
        title = { Text("Buat Kata Sandi Baru", color = AppText, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Anda sudah masuk lewat tautan dari email. Tetapkan kata sandi baru untuk akun ini.", color = AppTextMuted, fontSize = 13.sp, lineHeight = 19.sp)
                Spacer(Modifier.height(Spacing.md))
                PasswordField(password, { if (!saving) { password = it; mismatch = false } }, "Kata sandi baru (minimal 8 karakter)")
                Spacer(Modifier.height(Spacing.sm))
                PasswordField(confirm, { if (!saving) { confirm = it; mismatch = false } }, "Ulangi kata sandi baru")
                if (mismatch) {
                    Text("Kedua kata sandi tidak sama.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = Spacing.sm))
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = Spacing.sm))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (password != confirm) mismatch = true else masuk.setNewPassword(password) },
                enabled = !saving && password.isNotEmpty() && confirm.isNotEmpty()
            ) { Text(if (saving) "Menyimpan…" else "Simpan", color = if (saving) AppTextDim else AppAccent, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = { masuk.dismissPasswordRecovery() }, enabled = !saving) { Text("Nanti", color = AppTextMuted) }
        }
    )
}
