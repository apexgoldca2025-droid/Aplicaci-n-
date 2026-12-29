package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PipelineGenerator
import com.example.model.GuideSection
import com.example.model.PipelineConfig
import com.example.model.RepoVisibility
import com.example.model.SecretKey
import com.example.ui.components.CodeBlockCard
import com.example.ui.components.InlineCodeBadge
import com.example.ui.components.SectionFrameCard
import com.example.ui.theme.AppTheme
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuideScreen(
    config: PipelineConfig,
    listState: LazyListState,
    activeSection: GuideSection,
    expandedSecret: SecretKey?,
    onActiveSectionChange: (GuideSection) -> Unit,
    onJumpToSection: (GuideSection) -> Unit,
    onToggleSectionCompleted: (GuideSection) -> Unit,
    onToggleSecretChecked: (SecretKey) -> Unit,
    onToggleSecretExpanded: (SecretKey) -> Unit,
    onVisibilityChange: (RepoVisibility) -> Unit,
    onBuildsPerMonthChange: (Int) -> Unit,
    onOpenIndex: () -> Unit,
    onOpenForm: () -> Unit,
    onOpenExport: () -> Unit,
    onCopyText: (label: String, content: String) -> Unit,
    onShareText: (title: String, content: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = AppTheme.extended
    val fastfile = remember(config) { PipelineGenerator.generateFastfile(config) }
    val workflow = remember(config) { PipelineGenerator.generateWorkflow(config) }
    val aiPrompt = remember(config) { PipelineGenerator.generatePrompt(config) }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { index ->
                val mapped = when (index) {
                    0, 1 -> GuideSection.HERO
                    2 -> GuideSection.COSTS
                    3 -> GuideSection.SECRETS
                    4 -> GuideSection.FASTFILE
                    5 -> GuideSection.WORKFLOW
                    else -> GuideSection.PROMPT
                }
                onActiveSectionChange(mapped)
            }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("guide_scroll_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Item 0: Editorial Hero Card
        item(key = "hero") {
            HeroCard(
                config = config,
                onOpenIndex = onOpenIndex,
                onOpenForm = onOpenForm,
            )
        }

        // Item 1: Quick horizontal Índice strip
        item(key = "index_strip") {
            QuickIndexStrip(
                activeSection = activeSection,
                completedSections = config.completedSections,
                onJumpToSection = onJumpToSection,
            )
        }

        // Item 2: 01 · Costos reales en GitHub
        item(key = "section_costs") {
            SectionFrameCard(
                eyebrow = "01 · Costos reales en GitHub",
                title = "¿Cuánto cuesta usar las computadoras en la nube?",
                isCompleted = GuideSection.COSTS in config.completedSections,
                onToggleComplete = { onToggleSectionCompleted(GuideSection.COSTS) },
                testTagPrefix = "section_01",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CostPlanTile(
                        badge = "PROYECTO PÚBLICO · \$0 USD",
                        body = "Uso ilimitado y 100% gratis tanto en la Mac real (macos-latest) como en Android (ubuntu-latest).",
                        selected = config.visibility == RepoVisibility.PUBLIC,
                        onClick = { onVisibilityChange(RepoVisibility.PUBLIC) },
                        testTag = "plan_public_card",
                        modifier = Modifier.weight(1f),
                    )
                    CostPlanTile(
                        badge = "PRIVADO · \$12 USD/MES",
                        body = "GitHub Free te regala \$12 mensuales: ~190 min gratis en Mac (\$0.062/min extra).",
                        selected = config.visibility == RepoVisibility.PRIVATE,
                        onClick = { onVisibilityChange(RepoVisibility.PRIVATE) },
                        testTag = "plan_private_card",
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                // Mini interactive cost estimator
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ext.surfaceElevated,
                    border = BorderStroke(1.dp, ext.borderSubtle),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Simulador mensual (${config.buildsPerMonth} deploys × ${config.macMinutesPerBuild} min)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            val costText = if (config.estimatedMonthlyCostUsd <= 0.0) {
                                "\$0.00"
                            } else {
                                String.format(Locale.US, "\$%.2f", config.estimatedMonthlyCostUsd)
                            }
                            Text(
                                text = costText,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (config.estimatedMonthlyCostUsd <= 0.0) {
                                    ext.success
                                } else {
                                    ext.coralAccent
                                },
                            )
                        }
                        Slider(
                            value = config.buildsPerMonth.toFloat(),
                            onValueChange = { onBuildsPerMonthChange(it.roundToInt()) },
                            valueRange = 1f..50f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = ext.borderStrong,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("guide_builds_slider"),
                        )
                        val macMinutes = config.totalMonthlyMacMinutes
                        val helperText = when {
                            config.visibility == RepoVisibility.PUBLIC ->
                                "Repo público: $macMinutes min en macOS sin costo."
                            macMinutes <= 190 ->
                                "$macMinutes / 190 min gratis usados en Mac este mes."
                            else ->
                                "$macMinutes min en Mac (+${config.estimatedOverageMinutes} min extra a \$0.062/min)."
                        }
                        Text(
                            text = helperText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Item 3: 02 · Caja fuerte digital (GitHub Secrets)
        item(key = "section_secrets") {
            SectionFrameCard(
                eyebrow = "02 · Caja fuerte digital (GitHub Secrets)",
                title = "Guarda estos 4 permisos una sola vez",
                isCompleted = GuideSection.SECRETS in config.completedSections,
                onToggleComplete = { onToggleSectionCompleted(GuideSection.SECRETS) },
                testTagPrefix = "section_02",
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "En tu repositorio ve a",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    InlineCodeBadge(
                        text = "Settings → Secrets and variables → Actions",
                        accent = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Agrega estas 4 llaves privadas para que la nube firme y suba tu app sola:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecretKey.entries.forEachIndexed { idx, secret ->
                        val isChecked = secret in config.checkedSecrets
                        val isExpanded = expandedSecret == secret
                        val isRequired = secret in config.requiredSecrets
                        SecretRowCard(
                            index = idx + 1,
                            secret = secret,
                            isChecked = isChecked,
                            isExpanded = isExpanded,
                            isRequired = isRequired,
                            onToggleCheck = { onToggleSecretChecked(secret) },
                            onToggleExpand = { onToggleSecretExpanded(secret) },
                            onCopyKey = { onCopyText(secret.keyName, secret.keyName) },
                        )
                    }
                }
            }
        }

        // Item 4: 03 · Regla de desbloqueo automático
        item(key = "section_fastfile") {
            SectionFrameCard(
                eyebrow = "03 · Regla de desbloqueo automático",
                title = "Evita que la Mac en la nube se trabe pidiendo contraseña",
                isCompleted = GuideSection.FASTFILE in config.completedSections,
                onToggleComplete = { onToggleSectionCompleted(GuideSection.FASTFILE) },
                testTagPrefix = "section_03",
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "En tu archivo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    InlineCodeBadge(text = "fastlane/Fastfile")
                    Text(
                        text = "agrega",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    InlineCodeBadge(text = "setup_ci", accent = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "al inicio del carril de iOS.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Esto crea un llavero temporal desbloqueado para que macOS nunca se detenga a mitad de la noche:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                CodeBlockCard(
                    filePath = "fastlane/Fastfile",
                    language = "RUBY",
                    code = fastfile,
                    onCopy = { onCopyText("fastlane/Fastfile", fastfile) },
                    onShare = { onShareText("fastlane/Fastfile", fastfile) },
                    copyTestTag = "guide_copy_fastfile",
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ext.surfaceElevated)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LockOpen,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Este archivo se actualiza automáticamente con los datos de tu Formulario.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Item 5: 04 · Las instrucciones en la nube
        item(key = "section_workflow") {
            SectionFrameCard(
                eyebrow = "04 · Las instrucciones en la nube",
                title = "Archivo único para iPhone y Android en paralelo",
                isCompleted = GuideSection.WORKFLOW in config.completedSections,
                onToggleComplete = { onToggleSectionCompleted(GuideSection.WORKFLOW) },
                testTagPrefix = "section_04",
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Guarda este archivo como",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    InlineCodeBadge(
                        text = ".github/workflows/release.yml",
                        accent = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "en tu proyecto. Cada push a",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    InlineCodeBadge(text = config.branch.ifBlank { "main" })
                    Text(
                        text = "arranca ambos servidores a la vez:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                // Parallel runner status visual
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RunnerBadge(
                        icon = Icons.Rounded.PhoneIphone,
                        title = "iOS Job",
                        runner = "macos-latest",
                        modifier = Modifier.weight(1f),
                    )
                    RunnerBadge(
                        icon = Icons.Rounded.PhoneAndroid,
                        title = "Android Job",
                        runner = "ubuntu-latest",
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                CodeBlockCard(
                    filePath = ".github/workflows/release.yml",
                    language = "YAML",
                    code = workflow,
                    onCopy = { onCopyText("release.yml", workflow) },
                    onShare = { onShareText(".github/workflows/release.yml", workflow) },
                    copyTestTag = "guide_copy_workflow",
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onOpenExport,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("guide_open_export_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ver todos los archivos listos para GitHub")
                }
            }
        }

        // Item 6: Tip rápido coral card + footer
        item(key = "section_prompt") {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prompt_tip_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = ext.coralSurface,
                    border = BorderStroke(1.dp, ext.borderCoral),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = ext.coralAccent,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "TIP RÁPIDO SI NO QUIERES ESCRIBIR CÓDIGO",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.coralAccent,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Pídele a tu asistente de IA que lo configure por ti",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = ext.surfaceCode,
                            border = BorderStroke(1.dp, ext.borderCoral.copy(alpha = 0.8f)),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                color = ext.coralAccent,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        ) {
                                            append("PROMPT  ")
                                        }
                                        withStyle(
                                            SpanStyle(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontStyle = FontStyle.Italic,
                                            ),
                                        ) {
                                            append("«$aiPrompt»")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onCopyText("Prompt IA", aiPrompt) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ext.coralAccent,
                                            contentColor = MaterialTheme.colorScheme.background,
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("copy_prompt_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Copiar prompt")
                                    }
                                    OutlinedButton(
                                        onClick = { onShareText("Prompt GitHub Actions + Fastlane", aiPrompt) },
                                        border = BorderStroke(1.dp, ext.borderCoral),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("share_prompt_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "Compartir prompt",
                                            tint = ext.coralAccent,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Editorial Footer matching screenshot
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "R2E2 AI · Tecnología e IA explicada fácil",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted,
                    )
                    Text(
                        text = "@r2e2.ai",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(modifier = Modifier.height(64.dp))
            }
        }
    }
}

@Composable
private fun HeroCard(
    config: PipelineConfig,
    onOpenIndex: () -> Unit,
    onOpenForm: () -> Unit,
) {
    val ext = AppTheme.extended
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        ext.limeSoft.copy(alpha = 0.85f),
                        MaterialTheme.colorScheme.surface,
                        ext.surfaceElevated,
                    ),
                ),
            )
            .border(1.dp, ext.borderLime, RoundedCornerShape(22.dp))
            .padding(20.dp),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.RocketLaunch,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "R2E2 AI · PUBLICACI",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = "@r2e2.ai",
                    style = MaterialTheme.typography.labelSmall,
                    color = primary,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "GUÍA PASO A PASO · AUTOMATIZACIÓN MÓVIL",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(primary)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = buildAnnotatedString {
                    append("Publica tu App en ")
                    withStyle(SpanStyle(color = primary)) {
                        append("1 Clic")
                    }
                    append(" a App Store y Google Play")
                },
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Olvídate de dejar tu computadora encendida toda la noche o subir archivos pesados a mano. Con GitHub Actions y Fastlane, la nube compila iPhone en una Mac real y Android en paralelo mientras duermes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
            // Overall progress bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ext.surfaceCode.copy(alpha = 0.8f))
                    .border(1.dp, ext.borderSubtle, RoundedCornerShape(12.dp))
                    .padding(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Progreso de tu configuración",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${config.completedCoreCount} de 4 pasos",
                        style = MaterialTheme.typography.labelSmall,
                        color = primary,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { config.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape),
                    color = primary,
                    trackColor = ext.borderStrong,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onOpenForm,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hero_open_form_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Personalizar", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenIndex,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hero_open_index_button"),
                    border = BorderStroke(1.dp, ext.borderStrong),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Ver índice",
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickIndexStrip(
    activeSection: GuideSection,
    completedSections: Set<GuideSection>,
    onJumpToSection: (GuideSection) -> Unit,
) {
    val ext = AppTheme.extended
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GuideSection.entries.filter { it != GuideSection.HERO }.forEach { section ->
            val selected = section == activeSection
            val done = section in completedSections
            Surface(
                onClick = { onJumpToSection(section) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("quick_index_chip_${section.number}"),
                shape = RoundedCornerShape(12.dp),
                color = when {
                    selected -> MaterialTheme.colorScheme.primary
                    done -> ext.successSoft
                    else -> MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = when {
                        selected -> MaterialTheme.colorScheme.primary
                        done -> ext.success.copy(alpha = 0.5f)
                        else -> ext.borderSubtle
                    },
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (done && !selected) "✓" else section.number,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            selected -> MaterialTheme.colorScheme.onPrimary
                            done -> ext.success
                            else -> MaterialTheme.colorScheme.primary
                        },
                    )
                    Text(
                        text = section.shortTitle,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = when {
                            selected -> MaterialTheme.colorScheme.onPrimary
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CostPlanTile(
    badge: String,
    body: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val ext = AppTheme.extended
    Surface(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ext.limeSoft else ext.surfaceElevated,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ext.borderSubtle,
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SecretRowCard(
    index: Int,
    secret: SecretKey,
    isChecked: Boolean,
    isExpanded: Boolean,
    isRequired: Boolean,
    onToggleCheck: () -> Unit,
    onToggleExpand: () -> Unit,
    onCopyKey: () -> Unit,
) {
    val ext = AppTheme.extended
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("secret_card_${secret.name.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isChecked) ext.successSoft.copy(alpha = 0.55f) else ext.surfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (isChecked) ext.success.copy(alpha = 0.55f) else ext.borderSubtle,
        ),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onToggleCheck,
                    modifier = Modifier.testTag("secret_check_${secret.name.lowercase()}"),
                ) {
                    Icon(
                        imageVector = if (isChecked) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.RadioButtonUnchecked
                        },
                        contentDescription = if (isChecked) "Secreto guardado" else "Marcar secreto como guardado",
                        tint = if (isChecked) ext.success else ext.textMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "$index. ${secret.keyName}",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Text(
                            text = if (isRequired) secret.platformLabel else "Opcional",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = if (isRequired) MaterialTheme.colorScheme.onSurface else ext.textMuted,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ext.surfaceCode)
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = secret.shortDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onCopyKey,
                    modifier = Modifier.testTag("secret_copy_${secret.name.lowercase()}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copiar nombre de secreto",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(onClick = onToggleExpand) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "Ocultar ayuda" else "Cómo obtener esta llave",
                        tint = ext.textMuted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ext.surfaceCode)
                        .padding(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = ext.codeString,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "¿Cómo obtenerla?",
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.codeString,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = secret.howToGet,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RunnerBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    runner: String,
    modifier: Modifier = Modifier,
) {
    val ext = AppTheme.extended
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ext.surfaceElevated)
            .border(1.dp, ext.borderSubtle, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = runner,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = ext.codeKeyword,
            )
        }
    }
}
