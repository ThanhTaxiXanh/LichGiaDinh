package vn.lichgiadinh.calendar.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.VIETNAMESE }

@Composable
fun uiText(vi: String, en: String): String =
    if (LocalAppLanguage.current == AppLanguage.ENGLISH) en else vi
