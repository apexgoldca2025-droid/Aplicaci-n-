package com.example.data

import android.content.Context
import com.example.model.AndroidTrack
import com.example.model.GuideSection
import com.example.model.IosLane
import com.example.model.PipelineConfig
import com.example.model.RepoVisibility
import com.example.model.SecretKey
import com.example.model.TargetPlatform

class ConfigRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadConfig(): PipelineConfig {
        val checkedRaw = prefs.getStringSet(KEY_CHECKED_SECRETS, emptySet()).orEmpty()
        val completedRaw = prefs.getStringSet(KEY_COMPLETED_SECTIONS, emptySet()).orEmpty()
        return PipelineConfig(
            appName = prefs.getString(KEY_APP_NAME, "MiApp") ?: "MiApp",
            iosScheme = prefs.getString(KEY_IOS_SCHEME, "MiApp") ?: "MiApp",
            appleIdEmail = prefs.getString(KEY_APPLE_ID, "tu-correo@ejemplo.com") ?: "tu-correo@ejemplo.com",
            androidPackage = prefs.getString(KEY_ANDROID_PACKAGE, "com.aistudio.publicaci.krtvqx") ?: "com.aistudio.publicaci.krtvqx",
            branch = prefs.getString(KEY_BRANCH, "main") ?: "main",
            workflowName = prefs.getString(KEY_WORKFLOW_NAME, "Publicar iOS y Android") ?: "Publicar iOS y Android",
            visibility = runCatching {
                RepoVisibility.valueOf(prefs.getString(KEY_VISIBILITY, RepoVisibility.PRIVATE.name)!!)
            }.getOrDefault(RepoVisibility.PRIVATE),
            platform = runCatching {
                TargetPlatform.valueOf(prefs.getString(KEY_PLATFORM, TargetPlatform.BOTH.name)!!)
            }.getOrDefault(TargetPlatform.BOTH),
            iosLane = runCatching {
                IosLane.valueOf(prefs.getString(KEY_IOS_LANE, IosLane.BETA.name)!!)
            }.getOrDefault(IosLane.BETA),
            androidTrack = runCatching {
                AndroidTrack.valueOf(prefs.getString(KEY_ANDROID_TRACK, AndroidTrack.INTERNAL.name)!!)
            }.getOrDefault(AndroidTrack.INTERNAL),
            useSetupCi = prefs.getBoolean(KEY_SETUP_CI, true),
            useMatchReadonly = prefs.getBoolean(KEY_MATCH_READONLY, true),
            decodeAndroidKeystore = prefs.getBoolean(KEY_DECODE_KEYSTORE, true),
            macMinutesPerBuild = prefs.getInt(KEY_MAC_MINUTES, 12).coerceIn(3, 45),
            buildsPerMonth = prefs.getInt(KEY_BUILDS_MONTH, 15).coerceIn(1, 60),
            checkedSecrets = checkedRaw.mapNotNull { runCatching { SecretKey.valueOf(it) }.getOrNull() }.toSet(),
            completedSections = completedRaw.mapNotNull { runCatching { GuideSection.valueOf(it) }.getOrNull() }.toSet(),
        )
    }

    fun saveConfig(config: PipelineConfig) {
        prefs.edit()
            .putString(KEY_APP_NAME, config.appName)
            .putString(KEY_IOS_SCHEME, config.iosScheme)
            .putString(KEY_APPLE_ID, config.appleIdEmail)
            .putString(KEY_ANDROID_PACKAGE, config.androidPackage)
            .putString(KEY_BRANCH, config.branch)
            .putString(KEY_WORKFLOW_NAME, config.workflowName)
            .putString(KEY_VISIBILITY, config.visibility.name)
            .putString(KEY_PLATFORM, config.platform.name)
            .putString(KEY_IOS_LANE, config.iosLane.name)
            .putString(KEY_ANDROID_TRACK, config.androidTrack.name)
            .putBoolean(KEY_SETUP_CI, config.useSetupCi)
            .putBoolean(KEY_MATCH_READONLY, config.useMatchReadonly)
            .putBoolean(KEY_DECODE_KEYSTORE, config.decodeAndroidKeystore)
            .putInt(KEY_MAC_MINUTES, config.macMinutesPerBuild)
            .putInt(KEY_BUILDS_MONTH, config.buildsPerMonth)
            .putStringSet(KEY_CHECKED_SECRETS, config.checkedSecrets.map { it.name }.toSet())
            .putStringSet(KEY_COMPLETED_SECTIONS, config.completedSections.map { it.name }.toSet())
            .apply()
    }

    fun resetConfig(): PipelineConfig {
        prefs.edit().clear().apply()
        return PipelineConfig()
    }

    companion object {
        private const val PREFS_NAME = "publica_ci_prefs"
        private const val KEY_APP_NAME = "app_name"
        private const val KEY_IOS_SCHEME = "ios_scheme"
        private const val KEY_APPLE_ID = "apple_id"
        private const val KEY_ANDROID_PACKAGE = "android_package"
        private const val KEY_BRANCH = "branch"
        private const val KEY_WORKFLOW_NAME = "workflow_name"
        private const val KEY_VISIBILITY = "visibility"
        private const val KEY_PLATFORM = "platform"
        private const val KEY_IOS_LANE = "ios_lane"
        private const val KEY_ANDROID_TRACK = "android_track"
        private const val KEY_SETUP_CI = "setup_ci"
        private const val KEY_MATCH_READONLY = "match_readonly"
        private const val KEY_DECODE_KEYSTORE = "decode_keystore"
        private const val KEY_MAC_MINUTES = "mac_minutes"
        private const val KEY_BUILDS_MONTH = "builds_month"
        private const val KEY_CHECKED_SECRETS = "checked_secrets"
        private const val KEY_COMPLETED_SECTIONS = "completed_sections"
    }
}
