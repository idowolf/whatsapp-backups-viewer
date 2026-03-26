package com.mom.chatviewer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = WhatsAppGreen,
    secondary = WhatsAppTeal,
    tertiary = WhatsAppLightGreen,
    surface = ChatBackground,
    background = ChatBackground,
)

@Composable
fun MomChatViewerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
