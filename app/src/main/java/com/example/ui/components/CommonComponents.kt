package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GuideSection
import com.example.ui.theme.AppTheme
import com.example.ui.theme.CodeTextStyle
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun InlineCodeBadge(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.onSurface,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = JetBrainsMonoFamily,
            fontSize = 11.5.sp,
            color = accent,
            letterSpacing = 0.sp,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(AppTheme.extended.surfaceElevated)
            .border(1.dp, AppTheme.extended.borderStrong, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
fun SectionFrameCard(
    eyebrow: String,
    title: String,
    isCompleted: Boolean,
    onToggleComplete: () -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
    accentBorder: Color = AppTheme.extended.borderSubtle,
    eyebrowColor: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_card"),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(
            width = if (isCompleted) 1.5.dp else 1.dp,
            color = if (isCompleted) AppTheme.extended.borderLime else accentBorder,
        ),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCompleted) AppTheme.extended.success else eyebrowColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.testTag("${testTagPrefix}_done_toggle"),
                ) {
                    Icon(
                        imageVector = if (isCompleted) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.RadioButtonUnchecked
                        },
                        contentDescription = if (isCompleted) {
                            "Paso completado"
                        } else {
                            "Marcar paso como completado"
                        },
                        tint = if (isCompleted) {
                            AppTheme.extended.success
                        } else {
                            AppTheme.extended.textMuted
                        },
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun CodeBlockCard(
    filePath: String,
    language: String,
    code: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
    onShare: (() -> Unit)? = null,
    copyTestTag: String = "copy_code_button",
) {
    val ext = AppTheme.extended
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val highlighted = remember(code, language, primary, onSurface, ext) {
        highlightCode(
            code = code,
            language = language,
            keywordColor = ext.codeKeyword,
            stringColor = ext.codeString,
            symbolColor = ext.codeSymbol,
            accentColor = primary,
            commentColor = ext.textMuted,
            baseColor = onSurface,
        )
    }
    val lines = remember(code) { code.lines() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ext.surfaceCode,
        border = BorderStroke(1.dp, ext.borderStrong),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.surfaceElevated.copy(alpha = 0.7f))
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Terminal,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = filePath,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = language,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = ext.textMuted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(ext.surfaceCode)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
                if (onShare != null) {
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("${copyTestTag}_share"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Compartir archivo",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag(copyTestTag),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copiar código",
                        tint = primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            HorizontalDivider(color = ext.borderSubtle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 12.dp, horizontal = 10.dp),
            ) {
                Column(
                    modifier = Modifier.padding(end = 10.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    lines.forEachIndexed { idx, _ ->
                        Text(
                            text = "${idx + 1}",
                            style = CodeTextStyle.copy(color = ext.textMuted.copy(alpha = 0.55f)),
                        )
                    }
                }
                Text(
                    text = highlighted,
                    style = CodeTextStyle,
                )
            }
        }
    }
}

private fun highlightCode(
    code: String,
    language: String,
    keywordColor: Color,
    stringColor: Color,
    symbolColor: Color,
    accentColor: Color,
    commentColor: Color,
    baseColor: Color,
): AnnotatedString = buildAnnotatedString {
    val lines = code.lines()
    lines.forEachIndexed { index, line ->
        val trimmed = line.trimStart()
        when {
            trimmed.startsWith("#") -> {
                withStyle(SpanStyle(color = commentColor)) { append(line) }
            }
            language == "YAML" -> {
                val colonIdx = line.indexOf(':')
                if (colonIdx > 0 && !trimmed.startsWith("- ")) {
                    val keyPart = line.substring(0, colonIdx + 1)
                    val valuePart = line.substring(colonIdx + 1)
                    withStyle(SpanStyle(color = keywordColor, fontWeight = FontWeight.Medium)) {
                        append(keyPart)
                    }
                    appendYamlValue(valuePart, stringColor, accentColor, baseColor)
                } else if (trimmed.startsWith("- ")) {
                    val dashIdx = line.indexOf("- ")
                    append(line.substring(0, dashIdx))
                    withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold)) {
                        append("- ")
                    }
                    val rest = line.substring(dashIdx + 2)
                    val restColon = rest.indexOf(':')
                    if (restColon > 0) {
                        withStyle(SpanStyle(color = keywordColor)) {
                            append(rest.substring(0, restColon + 1))
                        }
                        appendYamlValue(rest.substring(restColon + 1), stringColor, accentColor, baseColor)
                    } else {
                        appendYamlValue(rest, stringColor, accentColor, baseColor)
                    }
                } else {
                    appendYamlValue(line, stringColor, accentColor, baseColor)
                }
            }
            language == "RUBY" -> {
                val tokens = Regex("(\"[^\"]*\"|'[^']*'|:[a-zA-Z_]+|\\b(?:platform|lane|desc|do|end|if|ENV|setup_ci|match|build_app|upload_to_testflight|upload_to_app_store|gradle|upload_to_play_store|default_platform|source|gem|true|false)\\b)")
                var cursor = 0
                tokens.findAll(line).forEach { match ->
                    if (match.range.first > cursor) {
                        withStyle(SpanStyle(color = baseColor)) {
                            append(line.substring(cursor, match.range.first))
                        }
                    }
                    val token = match.value
                    val color = when {
                        token.startsWith("\"") || token.startsWith("'") -> stringColor
                        token.startsWith(":") -> symbolColor
                        token in setOf("setup_ci", "match", "build_app", "upload_to_testflight", "upload_to_app_store", "gradle", "upload_to_play_store") -> accentColor
                        else -> keywordColor
                    }
                    withStyle(SpanStyle(color = color)) { append(token) }
                    cursor = match.range.last + 1
                }
                if (cursor < line.length) {
                    withStyle(SpanStyle(color = baseColor)) { append(line.substring(cursor)) }
                }
            }
            else -> {
                withStyle(SpanStyle(color = baseColor)) { append(line) }
            }
        }
        if (index < lines.lastIndex) append("\n")
    }
}

private fun AnnotatedString.Builder.appendYamlValue(
    value: String,
    stringColor: Color,
    accentColor: Color,
    baseColor: Color,
) {
    val secretRegex = Regex("\\$\\{\\{[^}]*\\}\\}")
    var cursor = 0
    secretRegex.findAll(value).forEach { match ->
        if (match.range.first > cursor) {
            val before = value.substring(cursor, match.range.first)
            val color = if (before.contains("\"") || before.contains("'")) stringColor else baseColor
            withStyle(SpanStyle(color = color)) { append(before) }
        }
        withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.SemiBold)) {
            append(match.value)
        }
        cursor = match.range.last + 1
    }
    if (cursor < value.length) {
        val rest = value.substring(cursor)
        val trimmed = rest.trim()
        val color = when {
            trimmed.startsWith("macos-") || trimmed.startsWith("ubuntu-") -> accentColor
            trimmed.contains("'") || trimmed.contains("\"") || trimmed.startsWith("[") -> stringColor
            else -> baseColor
        }
        withStyle(SpanStyle(color = color)) { append(rest) }
    }
}

@Composable
fun IndexListPanel(
    activeSection: GuideSection,
    completedSections: Set<GuideSection>,
    checkedSecretsCount: Int,
    requiredSecretsCount: Int,
    onSelectSection: (GuideSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "ÍNDICE DE LA GUÍA",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        )
        GuideSection.entries.forEach { section ->
            val isActive = section == activeSection
            val isDone = section in completedSections
            val subtitle = when (section) {
                GuideSection.SECRETS -> "$checkedSecretsCount de $requiredSecretsCount llaves listas"
                else -> section.fullTitle
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isActive) AppTheme.extended.limeSoft else Color.Transparent,
                    )
                    .border(
                        width = if (isActive) 1.dp else 0.dp,
                        color = if (isActive) AppTheme.extended.borderLime else Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .clickable { onSelectSection(section) }
                    .testTag("index_item_${section.number}")
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isDone -> AppTheme.extended.successSoft
                                isActive -> MaterialTheme.colorScheme.primary
                                else -> AppTheme.extended.surfaceElevated
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isDone) "✓" else section.number,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = when {
                            isDone -> AppTheme.extended.success
                            isActive -> MaterialTheme.colorScheme.onPrimary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = section.shortTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
