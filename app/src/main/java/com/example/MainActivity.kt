package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.model.GuideSection
import com.example.ui.components.IndexListPanel
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.FormScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.theme.AppTheme
import com.example.ui.theme.PublicaCITheme
import com.example.viewmodel.PublicaViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PublicaCITheme {
                PublicaCIApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicaCIApp(vm: PublicaViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val guideListState = rememberLazyListState()
    val ext = AppTheme.extended

    val copyToClipboard: (String, String) -> Unit = { label, text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        scope.launch {
            snackbarHostState.showSnackbar("Copiado: $label")
        }
    }

    val shareText: (String, String) -> Unit = { title, content ->
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir $title"))
    }

    val jumpToSection: (GuideSection) -> Unit = { section ->
        vm.closeIndexSheet()
        vm.selectTab(AppTab.GUIDE)
        vm.setActiveGuideSection(section)
        val index = when (section) {
            GuideSection.HERO -> 0
            GuideSection.COSTS -> 2
            GuideSection.SECRETS -> 3
            GuideSection.FASTFILE -> 4
            GuideSection.WORKFLOW -> 5
            GuideSection.PROMPT -> 6
        }
        scope.launch {
            guideListState.animateScrollToItem(index)
        }
    }

    BackHandler(enabled = state.isIndexSheetOpen) {
        vm.closeIndexSheet()
    }
    BackHandler(enabled = !state.isIndexSheetOpen && state.activeTab == AppTab.FORM && state.activeFormStep > 0) {
        vm.setFormStep(state.activeFormStep - 1)
    }
    BackHandler(
        enabled = !state.isIndexSheetOpen &&
            state.activeTab != AppTab.GUIDE &&
            !(state.activeTab == AppTab.FORM && state.activeFormStep > 0),
    ) {
        vm.selectTab(AppTab.GUIDE)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RocketLaunch,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "PublicaCI",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                text = "${state.config.completedCoreCount}/4",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .background(ext.limeSoft, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    },
                    actions = {
                        if (!isExpanded) {
                            IconButton(
                                onClick = { vm.openIndexSheet() },
                                modifier = Modifier.testTag("topbar_index_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                                    contentDescription = "Abrir índice de la guía",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (!isExpanded) {
                    Column {
                        HorizontalDivider(color = ext.borderSubtle)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            modifier = Modifier.navigationBarsPadding(),
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = state.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(tab) },
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AppTab.entries.forEach { tab ->
                            val selected = state.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                    VerticalDivider(color = ext.borderSubtle)
                    // Persistent side Index panel on wide/tablet screens
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .width(260.dp)
                            .fillMaxHeight(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            IndexListPanel(
                                activeSection = state.activeGuideSection,
                                completedSections = state.config.completedSections,
                                checkedSecretsCount = state.config.checkedRequiredCount,
                                requiredSecretsCount = state.config.requiredSecrets.size,
                                onSelectSection = jumpToSection,
                            )
                        }
                    }
                    VerticalDivider(color = ext.borderSubtle)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Crossfade(
                        targetState = state.activeTab,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp),
                        label = "tab_crossfade",
                    ) { tab ->
                        when (tab) {
                            AppTab.GUIDE -> GuideScreen(
                                config = state.config,
                                listState = guideListState,
                                activeSection = state.activeGuideSection,
                                expandedSecret = state.expandedSecret,
                                onActiveSectionChange = vm::setActiveGuideSection,
                                onJumpToSection = jumpToSection,
                                onToggleSectionCompleted = vm::toggleSectionCompleted,
                                onToggleSecretChecked = vm::toggleSecretChecked,
                                onToggleSecretExpanded = vm::toggleSecretExpanded,
                                onVisibilityChange = vm::updateVisibility,
                                onBuildsPerMonthChange = vm::updateBuildsPerMonth,
                                onOpenIndex = vm::openIndexSheet,
                                onOpenForm = { vm.selectTab(AppTab.FORM) },
                                onOpenExport = { vm.selectTab(AppTab.EXPORT) },
                                onCopyText = copyToClipboard,
                                onShareText = shareText,
                            )

                            AppTab.FORM -> FormScreen(
                                config = state.config,
                                activeStep = state.activeFormStep,
                                onStepChange = vm::setFormStep,
                                onAppNameChange = vm::updateAppName,
                                onIosSchemeChange = vm::updateIosScheme,
                                onAppleIdChange = vm::updateAppleIdEmail,
                                onAndroidPackageChange = vm::updateAndroidPackage,
                                onBranchChange = vm::updateBranch,
                                onWorkflowNameChange = vm::updateWorkflowName,
                                onVisibilityChange = vm::updateVisibility,
                                onPlatformChange = vm::updatePlatform,
                                onIosLaneChange = vm::updateIosLane,
                                onAndroidTrackChange = vm::updateAndroidTrack,
                                onUseSetupCiChange = vm::updateUseSetupCi,
                                onUseMatchReadonlyChange = vm::updateUseMatchReadonly,
                                onDecodeKeystoreChange = vm::updateDecodeAndroidKeystore,
                                onMacMinutesChange = vm::updateMacMinutesPerBuild,
                                onBuildsPerMonthChange = vm::updateBuildsPerMonth,
                                onToggleSecret = vm::toggleSecretChecked,
                                onReset = {
                                    vm.resetAll()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Valores restablecidos")
                                    }
                                },
                                onFinishToExport = { vm.selectTab(AppTab.EXPORT) },
                            )

                            AppTab.EXPORT -> ExportScreen(
                                config = state.config,
                                selectedFile = state.selectedExportFile,
                                onSelectFile = vm::selectExportFile,
                                onCopyText = copyToClipboard,
                                onShareText = shareText,
                                onOpenForm = { vm.selectTab(AppTab.FORM) },
                            )
                        }
                    }
                }
            }
        }

        if (state.isIndexSheetOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { vm.closeIndexSheet() },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    IndexListPanel(
                        activeSection = state.activeGuideSection,
                        completedSections = state.config.completedSections,
                        checkedSecretsCount = state.config.checkedRequiredCount,
                        requiredSecretsCount = state.config.requiredSecrets.size,
                        onSelectSection = jumpToSection,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        onClick = {
                            vm.closeIndexSheet()
                            vm.selectTab(AppTab.FORM)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_open_form_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = ext.limeSoft,
                        border = BorderStroke(1.dp, ext.borderLime),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Abrir formulario interactivo paso a paso",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.GUIDE -> if (selected) Icons.AutoMirrored.Rounded.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
    AppTab.FORM -> if (selected) Icons.Rounded.Tune else Icons.Outlined.Tune
    AppTab.EXPORT -> if (selected) Icons.Rounded.CloudUpload else Icons.Outlined.CloudUpload
}
