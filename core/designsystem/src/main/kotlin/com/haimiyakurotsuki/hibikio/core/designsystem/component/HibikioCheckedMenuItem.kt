package com.haimiyakurotsuki.hibikio.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.HibikioIcon
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.HibikioSymbol

/** A menu choice whose checked state is communicated by both color and an icon. */
@Composable
fun HibikioCheckedMenuItem(label: String, checked: Boolean, onClick: () -> Unit) {
    val container = if (checked) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
    val foreground = if (checked) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
    DropdownMenuItem(text = { Text(label, color = foreground) }, onClick = onClick,
        modifier = Modifier.padding(horizontal = 4.dp).clip(MaterialTheme.shapes.medium)
            .background(container).semantics { selected = checked },
        trailingIcon = {
            if (checked) HibikioIcon(HibikioSymbol.Check, null, Modifier.size(18.dp))
        })
}
