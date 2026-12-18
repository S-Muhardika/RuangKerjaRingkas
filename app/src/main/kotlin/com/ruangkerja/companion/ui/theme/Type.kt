package com.ruangkerja.companion.ui.theme
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── Skala tipografi aplikasi — lantai 12sp (keputusan William, 17 Des 2026; K-56). ──
// Dulu layar memakai ratusan fontSize literal (22 nilai berbeda, 9,5 sampai 30sp, sepertiganya di
// bawah 12sp) dan skala ini nyaris tidak dipakai. Gaya yang TIDAK ditulis di sini tetap memakai
// bawaan Material 3 (titleMedium 16, titleSmall 14, bodySmall 12, labelLarge 14, labelMedium 12);
// semuanya sudah di atas lantai. Layar dimigrasi bertahap ke gaya-gaya ini (Fase 2 audit UI).
//
// Pemetaan untuk migrasi (ukuran literal lama -> gaya):
//   25 judul besar        -> headlineLarge     20 judul layar      -> headlineMedium
//   17-18 judul bagian    -> titleLarge        16 judul kartu      -> titleMedium
//   14-15 isi utama       -> bodyLarge/titleSmall    13 isi biasa  -> bodyMedium
//   12-12,5 keterangan    -> bodySmall/labelMedium   <12 (9,5-11,5) -> labelSmall (12)
val AppTypography = Typography(
    headlineLarge  = TextStyle(fontFamily=FontFamily.Default, fontWeight=FontWeight.ExtraBold, fontSize=25.sp),
    headlineMedium = TextStyle(fontFamily=FontFamily.Default, fontWeight=FontWeight.Bold, fontSize=20.sp),
    titleLarge     = TextStyle(fontFamily=FontFamily.Default, fontWeight=FontWeight.Bold, fontSize=17.sp),
    bodyLarge      = TextStyle(fontFamily=FontFamily.Default, fontWeight=FontWeight.Normal, fontSize=14.sp, lineHeight=22.sp),
    bodyMedium     = TextStyle(fontFamily=FontFamily.Default, fontWeight=FontWeight.Normal, fontSize=13.sp, lineHeight=20.sp),
    // [UBAH, 17 Des] 11sp -> 12sp (lantai ukuran teks). lineHeight 16sp mengikuti bawaan Material 3.
    labelSmall     = TextStyle(fontFamily=FontFamily.Default, fontWeight=FontWeight.Medium, fontSize=12.sp, lineHeight=16.sp)
)
