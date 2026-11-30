package com.neteinstein.moralhazard.core.designsystem.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.neteinstein.moralhazard.core.i18n.AppLanguage
import com.neteinstein.moralhazard.core.i18n.Localized

/** The language the UI is rendered in. Provided once by the app root from the user's setting. */
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.En }

/** This text in the current UI language. */
@Composable
@ReadOnlyComposable
fun Localized.text(): String = this[LocalAppLanguage.current]
