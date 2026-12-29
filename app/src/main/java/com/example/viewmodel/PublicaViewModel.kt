package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.ConfigRepository
import com.example.model.AndroidTrack
import com.example.model.AppTab
import com.example.model.ExportFileType
import com.example.model.GuideSection
import com.example.model.IosLane
import com.example.model.PipelineConfig
import com.example.model.RepoVisibility
import com.example.model.SecretKey
import com.example.model.TargetPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MainUiState(
    val config: PipelineConfig = PipelineConfig(),
    val activeTab: AppTab = AppTab.GUIDE,
    val activeFormStep: Int = 0,
    val selectedExportFile: ExportFileType = ExportFileType.WORKFLOW,
    val activeGuideSection: GuideSection = GuideSection.HERO,
    val expandedSecret: SecretKey? = null,
    val isIndexSheetOpen: Boolean = false,
)

class PublicaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ConfigRepository(application)

    private val _uiState = MutableStateFlow(MainUiState(config = repository.loadConfig()))
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun openIndexSheet() {
        _uiState.update { it.copy(isIndexSheetOpen = true) }
    }

    fun closeIndexSheet() {
        _uiState.update { it.copy(isIndexSheetOpen = false) }
    }

    fun setActiveGuideSection(section: GuideSection) {
        _uiState.update { it.copy(activeGuideSection = section) }
    }

    fun setFormStep(step: Int) {
        _uiState.update { it.copy(activeFormStep = step.coerceIn(0, 3)) }
    }

    fun selectExportFile(fileType: ExportFileType) {
        _uiState.update { it.copy(selectedExportFile = fileType) }
    }

    fun toggleSecretExpanded(secret: SecretKey) {
        _uiState.update {
            it.copy(expandedSecret = if (it.expandedSecret == secret) null else secret)
        }
    }

    private fun updateConfig(transform: (PipelineConfig) -> PipelineConfig) {
        _uiState.update { state ->
            val updated = transform(state.config)
            repository.saveConfig(updated)
            state.copy(config = updated)
        }
    }

    fun toggleSecretChecked(secret: SecretKey) {
        updateConfig { cfg ->
            val next = if (secret in cfg.checkedSecrets) {
                cfg.checkedSecrets - secret
            } else {
                cfg.checkedSecrets + secret
            }
            val autoCompleteSecrets = cfg.requiredSecrets.all { it in next }
            val nextSections = if (autoCompleteSecrets) {
                cfg.completedSections + GuideSection.SECRETS
            } else {
                cfg.completedSections - GuideSection.SECRETS
            }
            cfg.copy(checkedSecrets = next, completedSections = nextSections)
        }
    }

    fun toggleSectionCompleted(section: GuideSection) {
        updateConfig { cfg ->
            val next = if (section in cfg.completedSections) {
                cfg.completedSections - section
            } else {
                cfg.completedSections + section
            }
            cfg.copy(completedSections = next)
        }
    }

    fun updateAppName(value: String) {
        updateConfig { cfg ->
            val syncScheme = cfg.iosScheme == cfg.appName || cfg.iosScheme.isBlank()
            cfg.copy(
                appName = value.take(40),
                iosScheme = if (syncScheme) value.replace(" ", "").take(40) else cfg.iosScheme,
            )
        }
    }

    fun updateIosScheme(value: String) {
        updateConfig { it.copy(iosScheme = value.replace(" ", "").take(40)) }
    }

    fun updateAppleIdEmail(value: String) {
        updateConfig { it.copy(appleIdEmail = value.trim().take(80)) }
    }

    fun updateAndroidPackage(value: String) {
        updateConfig { it.copy(androidPackage = value.replace(" ", "").take(80)) }
    }

    fun updateBranch(value: String) {
        updateConfig { it.copy(branch = value.replace(" ", "").take(40)) }
    }

    fun updateWorkflowName(value: String) {
        updateConfig { it.copy(workflowName = value.take(60)) }
    }

    fun updateVisibility(visibility: RepoVisibility) {
        updateConfig { it.copy(visibility = visibility) }
    }

    fun updatePlatform(platform: TargetPlatform) {
        updateConfig { it.copy(platform = platform) }
    }

    fun updateIosLane(lane: IosLane) {
        updateConfig { it.copy(iosLane = lane) }
    }

    fun updateAndroidTrack(track: AndroidTrack) {
        updateConfig { it.copy(androidTrack = track) }
    }

    fun updateUseSetupCi(enabled: Boolean) {
        updateConfig { it.copy(useSetupCi = enabled) }
    }

    fun updateUseMatchReadonly(enabled: Boolean) {
        updateConfig { it.copy(useMatchReadonly = enabled) }
    }

    fun updateDecodeAndroidKeystore(enabled: Boolean) {
        updateConfig { it.copy(decodeAndroidKeystore = enabled) }
    }

    fun updateMacMinutesPerBuild(minutes: Int) {
        updateConfig { it.copy(macMinutesPerBuild = minutes.coerceIn(3, 45)) }
    }

    fun updateBuildsPerMonth(builds: Int) {
        updateConfig { it.copy(buildsPerMonth = builds.coerceIn(1, 60)) }
    }

    fun resetAll() {
        val fresh = repository.resetConfig()
        _uiState.update {
            it.copy(
                config = fresh,
                activeFormStep = 0,
                expandedSecret = null,
            )
        }
    }
}
