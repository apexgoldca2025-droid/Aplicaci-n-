package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AndroidTrack
import com.example.model.IosLane
import com.example.model.PipelineConfig
import com.example.model.RepoVisibility
import com.example.model.SecretKey
import com.example.model.TargetPlatform
import com.example.ui.theme.AppTheme
import java.util.Locale
import kotlin.math.roundToInt

private val FORM_STEPS = listOf("App", "Nube", "Llaves", "CI/CD")

@Composable
fun FormScreen(
    config: PipelineConfig,
    activeStep: Int,
    onStepChange: (Int) -> Unit,
    onAppNameChange: (String) -> Unit,
    onIosSchemeChange: (String) -> Unit,
    onAppleIdChange: (String) -> Unit,
    onAndroidPackageChange: (String) -> Unit,
    onBranchChange: (String) -> Unit,
    onWorkflowNameChange: (String) -> Unit,
    onVisibilityChange: (RepoVisibility) -> Unit,
    onPlatformChange: (TargetPlatform) -> Unit,
    onIosLaneChange: (IosLane) -> Unit,
    onAndroidTrackChange: (AndroidTrack) -> Unit,
    onUseSetupCiChange: (Boolean) -> Unit,
    onUseMatchReadonlyChange: (Boolean) -> Unit,
    onDecodeKeystoreChange: (Boolean) -> Unit,
    onMacMinutesChange: (Int) -> Unit,
    onBuildsPerMonthChange: (Int) -> Unit,
    onToggleSecret: (SecretKey) -> Unit,
    onReset: () -> Unit,
    onFinishToExport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = AppTheme.extended

    Column(modifier = modifier.fillMaxSize()) {
        // Header + Stepper
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, ext.borderSubtle)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CONFIGURADOR PASO A PASO",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Paso ${activeStep + 1} de ${FORM_STEPS.size} · ${stepTitle(activeStep)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("form_reset_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = "Restablecer valores",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FORM_STEPS.forEachIndexed { idx, label ->
                    val isCurrent = idx == activeStep
                    val isPast = idx < activeStep
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onStepChange(idx) }
                            .testTag("form_step_tab_$idx")
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isCurrent -> MaterialTheme.colorScheme.primary
                                        isPast -> ext.success
                                        else -> ext.borderStrong
                                    },
                                ),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${idx + 1}. $label",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                isPast -> ext.success
                                else -> ext.textMuted
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Scrollable animated form content
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                AnimatedContent(
                    targetState = activeStep,
                    transitionSpec = {
                        val direction = if (targetState > initialState) 1 else -1
                        (slideInHorizontally { it / 4 * direction } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 4 * direction } + fadeOut())
                    },
                    label = "form_step_transition",
                ) { step ->
                    when (step) {
                        0 -> StepIdentityCard(
                            config = config,
                            onAppNameChange = onAppNameChange,
                            onIosSchemeChange = onIosSchemeChange,
                            onAppleIdChange = onAppleIdChange,
                            onAndroidPackageChange = onAndroidPackageChange,
                            onBranchChange = onBranchChange,
                            onWorkflowNameChange = onWorkflowNameChange,
                        )
                        1 -> StepCloudAndCostsCard(
                            config = config,
                            onVisibilityChange = onVisibilityChange,
                            onPlatformChange = onPlatformChange,
                            onMacMinutesChange = onMacMinutesChange,
                            onBuildsPerMonthChange = onBuildsPerMonthChange,
                        )
                        2 -> StepSecretsChecklistCard(
                            config = config,
                            onToggleSecret = onToggleSecret,
                        )
                        else -> StepCiOptionsCard(
                            config = config,
                            onIosLaneChange = onIosLaneChange,
                            onAndroidTrackChange = onAndroidTrackChange,
                            onUseSetupCiChange = onUseSetupCiChange,
                            onUseMatchReadonlyChange = onUseMatchReadonlyChange,
                            onDecodeKeystoreChange = onDecodeKeystoreChange,
                        )
                    }
                }
            }
        }

        // Bottom wizard controls
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.borderSubtle),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (activeStep > 0) {
                    OutlinedButton(
                        onClick = { onStepChange(activeStep - 1) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ext.borderStrong),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("form_prev_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Anterior", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Button(
                    onClick = {
                        if (activeStep < FORM_STEPS.lastIndex) {
                            onStepChange(activeStep + 1)
                        } else {
                            onFinishToExport()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .testTag("form_next_button"),
                ) {
                    if (activeStep < FORM_STEPS.lastIndex) {
                        Text("Siguiente")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CloudUpload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ver archivos")
                    }
                }
            }
        }
    }
}

private fun stepTitle(step: Int): String = when (step) {
    0 -> "Identidad de tu app"
    1 -> "Nube y costos"
    2 -> "Caja fuerte (4 llaves)"
    else -> "Reglas de Fastlane y CI"
}

@Composable
private fun StepIdentityCard(
    config: PipelineConfig,
    onAppNameChange: (String) -> Unit,
    onIosSchemeChange: (String) -> Unit,
    onAppleIdChange: (String) -> Unit,
    onAndroidPackageChange: (String) -> Unit,
    onBranchChange: (String) -> Unit,
    onWorkflowNameChange: (String) -> Unit,
) {
    FormCardContainer(
        title = "Datos básicos de tu proyecto",
        subtitle = "Estos campos personalizan al instante tus archivos `Fastfile`, `Appfile` y `release.yml`.",
    ) {
        StyledField(
            value = config.appName,
            onValueChange = onAppNameChange,
            label = "Nombre de la app",
            placeholder = "Ej. MiApp",
            testTag = "input_app_name",
        )
        StyledField(
            value = config.iosScheme,
            onValueChange = onIosSchemeChange,
            label = "Esquema Xcode (iOS)",
            placeholder = "Ej. MiApp",
            testTag = "input_ios_scheme",
        )
        StyledField(
            value = config.androidPackage,
            onValueChange = onAndroidPackageChange,
            label = "Package Name / Bundle ID",
            placeholder = "com.ejemplo.miapp",
            testTag = "input_android_package",
        )
        StyledField(
            value = config.appleIdEmail,
            onValueChange = onAppleIdChange,
            label = "Apple ID (para Appfile)",
            placeholder = "tu-correo@ejemplo.com",
            testTag = "input_apple_id",
        )
        StyledField(
            value = config.branch,
            onValueChange = onBranchChange,
            label = "Rama de GitHub que dispara el deploy",
            placeholder = "main",
            testTag = "input_branch",
        )
        StyledField(
            value = config.workflowName,
            onValueChange = onWorkflowNameChange,
            label = "Nombre del workflow en GitHub Actions",
            placeholder = "Publicar iOS y Android",
            testTag = "input_workflow_name",
        )
    }
}

@Composable
private fun StepCloudAndCostsCard(
    config: PipelineConfig,
    onVisibilityChange: (RepoVisibility) -> Unit,
    onPlatformChange: (TargetPlatform) -> Unit,
    onMacMinutesChange: (Int) -> Unit,
    onBuildsPerMonthChange: (Int) -> Unit,
) {
    val ext = AppTheme.extended
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        FormCardContainer(
            title = "Visibilidad del repositorio",
            subtitle = "Define cuánto cuesta correr servidores macOS y Ubuntu en GitHub Actions.",
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RepoVisibility.entries.forEach { vis ->
                    SelectableOptionCard(
                        title = vis.label,
                        subtitle = vis.badge,
                        selected = config.visibility == vis,
                        onClick = { onVisibilityChange(vis) },
                        testTag = "form_vis_${vis.name.lowercase()}",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        FormCardContainer(
            title = "Plataformas a compilar",
            subtitle = "Con iOS + Android ambos servidores arrancan en paralelo al hacer push.",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TargetPlatform.entries.forEach { plat ->
                    SelectableOptionCard(
                        title = plat.label,
                        subtitle = plat.runnersSummary,
                        selected = config.platform == plat,
                        onClick = { onPlatformChange(plat) },
                        testTag = "form_plat_${plat.name.lowercase()}",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        FormCardContainer(
            title = "Calculadora mensual de cómputo",
            subtitle = "GitHub Free incluye $12 USD/mes en repos privados (~190 min gratis en macOS).",
        ) {
            SliderLabelRow(
                label = "Minutos por build en Mac",
                valueLabel = "${config.macMinutesPerBuild} min",
            )
            Slider(
                value = config.macMinutesPerBuild.toFloat(),
                onValueChange = { onMacMinutesChange(it.roundToInt()) },
                valueRange = 3f..40f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.testTag("form_mac_minutes_slider"),
            )
            SliderLabelRow(
                label = "Publicaciones al mes",
                valueLabel = "${config.buildsPerMonth}",
            )
            Slider(
                value = config.buildsPerMonth.toFloat(),
                onValueChange = { onBuildsPerMonthChange(it.roundToInt()) },
                valueRange = 1f..50f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.testTag("form_builds_month_slider"),
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (config.estimatedMonthlyCostUsd <= 0.0) ext.successSoft else ext.coralSurface,
                border = BorderStroke(
                    1.dp,
                    if (config.estimatedMonthlyCostUsd <= 0.0) ext.success.copy(alpha = 0.5f) else ext.borderCoral,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Estimado mensual",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${config.totalMonthlyMacMinutes} min en macOS · ${config.estimatedOverageMinutes} min extra",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = if (config.estimatedMonthlyCostUsd <= 0.0) {
                            "\$0.00"
                        } else {
                            String.format(Locale.US, "\$%.2f", config.estimatedMonthlyCostUsd)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (config.estimatedMonthlyCostUsd <= 0.0) ext.success else ext.coralAccent,
                    )
                }
            }
        }
    }
}

@Composable
private fun StepSecretsChecklistCard(
    config: PipelineConfig,
    onToggleSecret: (SecretKey) -> Unit,
) {
    val ext = AppTheme.extended
    FormCardContainer(
        title = "Checklist de GitHub Secrets",
        subtitle = "Marca cada llave una vez que la guardes en Settings → Secrets and variables → Actions (${config.checkedRequiredCount}/${config.requiredSecrets.size} listas).",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SecretKey.entries.forEach { secret ->
                val checked = secret in config.checkedSecrets
                val required = secret in config.requiredSecrets
                Surface(
                    onClick = { onToggleSecret(secret) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("form_secret_${secret.name.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (checked) ext.successSoft.copy(alpha = 0.55f) else ext.surfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (checked) ext.success.copy(alpha = 0.6f) else ext.borderSubtle,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (checked) ext.success else ext.textMuted,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = secret.keyName,
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Text(
                                    text = if (required) secret.platformLabel else "Opcional",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = if (required) MaterialTheme.colorScheme.onSurface else ext.textMuted,
                                )
                            }
                            Text(
                                text = secret.shortDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepCiOptionsCard(
    config: PipelineConfig,
    onIosLaneChange: (IosLane) -> Unit,
    onAndroidTrackChange: (AndroidTrack) -> Unit,
    onUseSetupCiChange: (Boolean) -> Unit,
    onUseMatchReadonlyChange: (Boolean) -> Unit,
    onDecodeKeystoreChange: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (config.platform != TargetPlatform.ANDROID_ONLY) {
            FormCardContainer(
                title = "Configuración de iOS (Fastlane)",
                subtitle = "Elige el destino de publicación y activa el desbloqueo automático del llavero.",
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IosLane.entries.forEach { lane ->
                        SelectableOptionCard(
                            title = lane.laneName,
                            subtitle = lane.label,
                            selected = config.iosLane == lane,
                            onClick = { onIosLaneChange(lane) },
                            testTag = "form_ios_lane_${lane.name.lowercase()}",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                SwitchOptionRow(
                    title = "Agregar setup_ci if ENV['CI']",
                    subtitle = "Crea un llavero temporal desbloqueado para que macOS no se trabe pidiendo contraseña.",
                    checked = config.useSetupCi,
                    onCheckedChange = onUseSetupCiChange,
                    testTag = "switch_setup_ci",
                )
                SwitchOptionRow(
                    title = "Usar match readonly: true",
                    subtitle = "Evita que la nube modifique tus certificados de firma por error.",
                    checked = config.useMatchReadonly,
                    onCheckedChange = onUseMatchReadonlyChange,
                    testTag = "switch_match_readonly",
                )
            }
        }

        if (config.platform != TargetPlatform.IOS_ONLY) {
            FormCardContainer(
                title = "Configuración de Android (Google Play)",
                subtitle = "Selecciona el canal donde subirá tu AAB firmado.",
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AndroidTrack.entries.forEach { track ->
                        SelectableOptionCard(
                            title = track.trackName,
                            subtitle = track.label,
                            selected = config.androidTrack == track,
                            onClick = { onAndroidTrackChange(track) },
                            testTag = "form_android_track_${track.name.lowercase()}",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                SwitchOptionRow(
                    title = "Decodificar ANDROID_KEYSTORE",
                    subtitle = "Convierte automáticamente el secreto base64 a `my-upload-key.jks` en el runner Ubuntu.",
                    checked = config.decodeAndroidKeystore,
                    onCheckedChange = onDecodeKeystoreChange,
                    testTag = "switch_decode_keystore",
                )
            }
        }
    }
}

@Composable
private fun FormCardContainer(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, AppTheme.extended.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            content()
        }
    }
}

@Composable
private fun StyledField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    testTag: String,
) {
    val ext = AppTheme.extended
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = ext.borderStrong,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedContainerColor = ext.surfaceElevated,
            unfocusedContainerColor = ext.surfaceCode,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    )
}

@Composable
private fun SelectableOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val ext = AppTheme.extended
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 56.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ext.limeSoft else ext.surfaceElevated,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ext.borderSubtle,
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SwitchOptionRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val ext = AppTheme.extended
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ext.surfaceElevated)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SliderLabelRow(label: String, valueLabel: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = valueLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
