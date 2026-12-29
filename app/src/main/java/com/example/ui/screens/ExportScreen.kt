package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PipelineGenerator
import com.example.model.ExportFileType
import com.example.model.PipelineConfig
import com.example.ui.components.CodeBlockCard
import com.example.ui.theme.AppTheme

@Composable
fun ExportScreen(
    config: PipelineConfig,
    selectedFile: ExportFileType,
    onSelectFile: (ExportFileType) -> Unit,
    onCopyText: (label: String, content: String) -> Unit,
    onShareText: (title: String, content: String) -> Unit,
    onOpenForm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = AppTheme.extended
    val files = remember(config) { PipelineGenerator.generateAllFiles(config) }
    val currentFile = remember(files, selectedFile) {
        files.firstOrNull { it.type == selectedFile } ?: files.first()
    }
    val gitCommands = remember(config) {
        """
git add .github/workflows/release.yml fastlane/ Gemfile
git commit -m "ci: configurar deploy automático con GitHub Actions y Fastlane"
git push origin ${config.branch.ifBlank { "main" }}
        """.trimIndent()
    }
    val allSecretsReady = config.checkedRequiredCount == config.requiredSecrets.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("export_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Readiness summary card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = if (allSecretsReady) ext.successSoft.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (allSecretsReady) ext.success.copy(alpha = 0.5f) else ext.borderLime,
                ),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (allSecretsReady) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = if (allSecretsReady) ext.success else ext.codeString,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (allSecretsReady) {
                                "LISTO PARA SUBIR A GITHUB"
                            } else {
                                "ARCHIVOS GENERADOS · FALTAN SECRETOS"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (allSecretsReady) ext.success else ext.codeString,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${config.appName.ifBlank { "MiApp" }} · ${config.platform.label}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Rama: ${config.branch.ifBlank { "main" }}  ·  Secretos marcados: ${config.checkedRequiredCount}/${config.requiredSecrets.size}  ·  ${config.visibility.badge}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val bundle = files.joinToString("\n\n") { file ->
                                    "# === ${file.type.path} ===\n${file.content}"
                                }
                                onShareText("Configuración GitHub CI - ${config.appName}", bundle)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_share_all_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderZip,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Compartir todo")
                        }
                        OutlinedButton(
                            onClick = onOpenForm,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ext.borderStrong),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("export_edit_form_button"),
                        ) {
                            Text("Editar", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        // File selector chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ExportFileType.entries.forEach { fileType ->
                    val selected = fileType == selectedFile
                    Surface(
                        onClick = { onSelectFile(fileType) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("export_tab_${fileType.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else ext.borderSubtle,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = fileType.tabLabel,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }
            }
        }

        // Active file preview card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = currentFile.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                CodeBlockCard(
                    filePath = currentFile.type.path,
                    language = currentFile.type.language,
                    code = currentFile.content,
                    onCopy = { onCopyText(currentFile.type.tabLabel, currentFile.content) },
                    onShare = { onShareText(currentFile.type.path, currentFile.content) },
                    copyTestTag = "export_copy_active_file",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { onCopyText(currentFile.type.tabLabel, currentFile.content) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("export_primary_copy_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copiar ${currentFile.type.tabLabel}")
                    }
                    OutlinedButton(
                        onClick = { onShareText(currentFile.type.path, currentFile.content) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ext.borderStrong),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("export_primary_share_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Compartir archivo",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Git commands guide
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "SIGUIENTE PASO EN TU REPOSITORIO",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Envía los archivos a GitHub",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Este proyecto ya incluye `.github/workflows/release.yml`, `fastlane/Fastfile`, `fastlane/Appfile`, `Gemfile` y una versión web interactiva con índice en `docs/index.html`.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CodeBlockCard(
                        filePath = "Terminal (Git)",
                        language = "SH",
                        code = gitCommands,
                        onCopy = { onCopyText("Comandos Git", gitCommands) },
                        copyTestTag = "export_copy_git_cmds",
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ext.limeSoft)
                            .border(1.dp, ext.borderLime, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                    ) {
                        Text(
                            text = "Recuerda: Antes de hacer push, guarda tus secretos en GitHub → Settings → Secrets and variables → Actions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}
