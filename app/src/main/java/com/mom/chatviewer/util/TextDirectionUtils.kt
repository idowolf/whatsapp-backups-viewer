package com.mom.chatviewer.util

import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection

fun detectTextDirection(text: String): TextDirection {
    var rtlCount = 0
    var ltrCount = 0
    for (char in text) {
        when (Character.getDirectionality(char)) {
            Character.DIRECTIONALITY_RIGHT_TO_LEFT,
            Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC,
            Character.DIRECTIONALITY_RIGHT_TO_LEFT_EMBEDDING,
            Character.DIRECTIONALITY_RIGHT_TO_LEFT_OVERRIDE -> rtlCount++

            Character.DIRECTIONALITY_LEFT_TO_RIGHT,
            Character.DIRECTIONALITY_LEFT_TO_RIGHT_EMBEDDING,
            Character.DIRECTIONALITY_LEFT_TO_RIGHT_OVERRIDE -> ltrCount++
        }
    }
    return if (rtlCount > ltrCount) TextDirection.Rtl else TextDirection.Ltr
}

fun detectLayoutDirection(text: String): LayoutDirection {
    var rtlCount = 0
    var ltrCount = 0
    for (char in text) {
        when (Character.getDirectionality(char)) {
            Character.DIRECTIONALITY_RIGHT_TO_LEFT,
            Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC,
            Character.DIRECTIONALITY_RIGHT_TO_LEFT_EMBEDDING,
            Character.DIRECTIONALITY_RIGHT_TO_LEFT_OVERRIDE -> rtlCount++

            Character.DIRECTIONALITY_LEFT_TO_RIGHT,
            Character.DIRECTIONALITY_LEFT_TO_RIGHT_EMBEDDING,
            Character.DIRECTIONALITY_LEFT_TO_RIGHT_OVERRIDE -> ltrCount++
        }
    }
    return if (rtlCount > ltrCount) LayoutDirection.Rtl else LayoutDirection.Ltr
}
