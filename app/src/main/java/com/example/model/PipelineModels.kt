package com.example.model

enum class AppTab(val label: String) {
    GUIDE("Guía"),
    FORM("Formulario"),
    EXPORT("GitHub"),
}

enum class GuideSection(
    val number: String,
    val shortTitle: String,
    val fullTitle: String,
) {
    HERO("00", "Inicio", "Resumen y progreso"),
    COSTS("01", "Costos", "Costos reales en GitHub"),
    SECRETS("02", "Secretos", "Caja fuerte digital (4 llaves)"),
    FASTFILE("03", "Fastfile", "Desbloqueo automático macOS"),
    WORKFLOW("04", "Workflow", "iOS y Android en paralelo"),
    PROMPT("05", "Prompt IA", "Tip rápido para tu asistente"),
}

enum class RepoVisibility(val label: String, val badge: String) {
    PUBLIC("Proyecto Público", "$0 USD"),
    PRIVATE("Proyecto Privado", "$12/mes incl."),
}

enum class TargetPlatform(val label: String, val runnersSummary: String) {
    BOTH("iOS + Android", "macos-latest + ubuntu-latest"),
    IOS_ONLY("Solo iOS", "macos-latest"),
    ANDROID_ONLY("Solo Android", "ubuntu-latest"),
}

enum class IosLane(val laneName: String, val label: String) {
    BETA("beta", "TestFlight (beta)"),
    RELEASE("release", "App Store (release)"),
}

enum class AndroidTrack(val trackName: String, val label: String) {
    INTERNAL("internal", "Prueba interna"),
    BETA("beta", "Beta cerrada"),
    PRODUCTION("production", "Producción"),
}

enum class SecretKey(
    val keyName: String,
    val shortDesc: String,
    val howToGet: String,
    val platformLabel: String,
) {
    APP_STORE_CONNECT_API_KEY(
        keyName = "APP_STORE_CONNECT_API_KEY",
        shortDesc = "Tu llave oficial de App Store Connect para subir compilaciones a TestFlight/App Store.",
        howToGet = "Ve a App Store Connect → Usuarios y acceso → Integraciones → Claves API y genera un archivo .p8 en JSON/base64.",
        platformLabel = "iOS",
    ),
    MATCH_PASSWORD(
        keyName = "MATCH_PASSWORD",
        shortDesc = "La contraseña de tus certificados de iPhone gestionados con Fastlane Match.",
        howToGet = "Es la frase secreta que elegiste al ejecutar `fastlane match init` para cifrar tus certificados en Git.",
        platformLabel = "iOS",
    ),
    ANDROID_KEYSTORE(
        keyName = "ANDROID_KEYSTORE",
        shortDesc = "Tu llave privada de firma para aplicaciones de Android (codificada en base64).",
        howToGet = "Convierte tu archivo `.jks` usando: `base64 -i release.jks | pbcopy` y pega el resultado como secreto.",
        platformLabel = "Android",
    ),
    PLAY_STORE_JSON(
        keyName = "PLAY_STORE_JSON",
        shortDesc = "El archivo JSON de cuenta de servicio de Google Play Console.",
        howToGet = "En Google Cloud crea una Service Account con clave JSON y dale permisos de publicación en Google Play Console.",
        platformLabel = "Android",
    ),
}

enum class ExportFileType(val tabLabel: String, val path: String, val language: String) {
    WORKFLOW("release.yml", ".github/workflows/release.yml", "YAML"),
    FASTFILE("Fastfile", "fastlane/Fastfile", "RUBY"),
    APPFILE("Appfile", "fastlane/Appfile", "RUBY"),
    GEMFILE("Gemfile", "Gemfile", "RUBY"),
    PROMPT("Prompt IA", "PROMPT_ASISTENTE.md", "PROMPT"),
}

data class PipelineConfig(
    val appName: String = "MiApp",
    val iosScheme: String = "MiApp",
    val appleIdEmail: String = "tu-correo@ejemplo.com",
    val androidPackage: String = "com.aistudio.publicaci.krtvqx",
    val branch: String = "main",
    val workflowName: String = "Publicar iOS y Android",
    val visibility: RepoVisibility = RepoVisibility.PRIVATE,
    val platform: TargetPlatform = TargetPlatform.BOTH,
    val iosLane: IosLane = IosLane.BETA,
    val androidTrack: AndroidTrack = AndroidTrack.INTERNAL,
    val useSetupCi: Boolean = true,
    val useMatchReadonly: Boolean = true,
    val decodeAndroidKeystore: Boolean = true,
    val macMinutesPerBuild: Int = 12,
    val buildsPerMonth: Int = 15,
    val checkedSecrets: Set<SecretKey> = emptySet(),
    val completedSections: Set<GuideSection> = emptySet(),
) {
    val totalMonthlyMacMinutes: Int
        get() = if (platform == TargetPlatform.ANDROID_ONLY) 0 else macMinutesPerBuild * buildsPerMonth

    val estimatedOverageMinutes: Int
        get() = if (visibility == RepoVisibility.PUBLIC) 0 else (totalMonthlyMacMinutes - 190).coerceAtLeast(0)

    val estimatedMonthlyCostUsd: Double
        get() = estimatedOverageMinutes * 0.062

    val requiredSecrets: List<SecretKey>
        get() = when (platform) {
            TargetPlatform.BOTH -> SecretKey.entries
            TargetPlatform.IOS_ONLY -> listOf(SecretKey.APP_STORE_CONNECT_API_KEY, SecretKey.MATCH_PASSWORD)
            TargetPlatform.ANDROID_ONLY -> listOf(SecretKey.ANDROID_KEYSTORE, SecretKey.PLAY_STORE_JSON)
        }

    val checkedRequiredCount: Int
        get() = requiredSecrets.count { it in checkedSecrets }

    val progressFraction: Float
        get() {
            val coreSteps = listOf(
                GuideSection.COSTS,
                GuideSection.SECRETS,
                GuideSection.FASTFILE,
                GuideSection.WORKFLOW,
            )
            val done = coreSteps.count { it in completedSections }
            return done.toFloat() / coreSteps.size.toFloat()
        }

    val completedCoreCount: Int
        get() = listOf(
            GuideSection.COSTS,
            GuideSection.SECRETS,
            GuideSection.FASTFILE,
            GuideSection.WORKFLOW,
        ).count { it in completedSections }
}

data class GeneratedFile(
    val type: ExportFileType,
    val description: String,
    val content: String,
)
