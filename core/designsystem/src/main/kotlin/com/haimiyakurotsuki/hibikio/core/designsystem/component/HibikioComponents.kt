package com.haimiyakurotsuki.hibikio.core.designsystem.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.haimiyakurotsuki.hibikio.core.designsystem.theme.LocalHibikioMotionEnabled
import com.haimiyakurotsuki.hibikio.core.designsystem.theme.HibikioSpacing

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HibikioButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit) {
    Button(onClick, modifier = modifier.heightIn(min = HibikioSpacing.touchTarget), enabled = enabled,
        shapes = ButtonDefaults.shapes(), content = content)
}

@Composable
fun SectionHeading(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HibikioLoading(modifier: Modifier = Modifier, label: String = "Loading…") {
    Box(
        modifier = modifier.fillMaxWidth().heightIn(min = HibikioSpacing.touchTarget)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        if (LocalHibikioMotionEnabled.current) {
            LoadingIndicator(
                Modifier.size(HibikioSpacing.touchTarget)
            )
        } else Text(label, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
