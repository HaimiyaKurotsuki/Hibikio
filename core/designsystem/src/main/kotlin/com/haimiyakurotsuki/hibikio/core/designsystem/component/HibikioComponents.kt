package com.haimiyakurotsuki.hibikio.core.designsystem.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.unit.dp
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

/** Shared compact app-bar hierarchy for destination and settings screens. */
@Composable
fun HibikioPageHeader(title: String, modifier: Modifier = Modifier,
    navigation: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}) {
    Row(modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HibikioSpacing.small)) {
        navigation?.invoke()
        Text(title, Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.headlineSmall)
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/** A focused, recoverable status surface for loading failures and expected empty states. */
@Composable
fun HibikioNotice(title: String, body: String, actionLabel: String? = null,
    onAction: (() -> Unit)? = null, isError: Boolean = false, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.large,
        color = if (isError) colors.errorContainer else colors.surfaceContainer,
        contentColor = if (isError) colors.onErrorContainer else colors.onSurface) {
        Column(Modifier.padding(HibikioSpacing.large), verticalArrangement = Arrangement.spacedBy(HibikioSpacing.small)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium,
                color = if (isError) colors.onErrorContainer else colors.onSurfaceVariant)
            if (actionLabel != null && onAction != null) TextButton(onAction,
                colors = ButtonDefaults.textButtonColors(contentColor = if (isError) colors.onErrorContainer else colors.primary)) {
                Text(actionLabel)
            }
        }
    }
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
