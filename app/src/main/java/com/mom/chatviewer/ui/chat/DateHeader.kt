package com.mom.chatviewer.ui.chat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mom.chatviewer.ui.theme.DatePillBackground
import com.mom.chatviewer.ui.theme.DatePillText

@Composable
fun DateHeader(formattedDate: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = DatePillBackground
        ) {
            Text(
                text = formattedDate,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                color = DatePillText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
