package com.haimiyakurotsuki.hibikio.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*

/** Local filtering: deliberately separate from the Home search destination entry. */
@Composable
fun HibikioFilterField(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(value, onChange, modifier.fillMaxWidth(), singleLine = true,
        shape = MaterialTheme.shapes.extraLarge, label = { Text(label) },
        leadingIcon = { HibikioIcon(HibikioSymbol.Search) },
        trailingIcon = { if (value.isNotEmpty()) IconButton({ onChange("") }) { HibikioIcon(HibikioSymbol.Close, "Clear filter") } })
}
