package com.latsudev.gearlog.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.latsudev.gearlog.domain.model.EquipmentStatus

@Composable
fun StatusBadge(status: EquipmentStatus) {
    val (backgroundColor, textColor) = when (status) {
        EquipmentStatus.AVAILABLE -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        EquipmentStatus.ISSUED -> Color(0xFFFFF8E1) to Color(0xFFF57F17)
        EquipmentStatus.MAINTENANCE -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        EquipmentStatus.WRITTEN_OFF -> Color(0xFFECEFF1) to Color(0xFF455A64)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = status.displayName,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 12.sp
        )
    }
}
