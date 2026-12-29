package com.example.data

import com.example.model.ExportFileType
import com.example.model.GeneratedFile
import com.example.model.IosLane
import com.example.model.PipelineConfig
import com.example.model.TargetPlatform

object PipelineGenerator {

    fun generateFastfile(config: PipelineConfig): String {
        val scheme = config.iosScheme.ifBlank { "MiApp" }
        val iosAction = if (config.iosLane == IosLane.BETA) {
            "    upload_to_testflight"
        } else {
            "    upload_to_app_store(skip_metadata: false, skip_screenshots: true)"
        }
        val matchLine = if (config.useMatchReadonly) {
            "    match(type: \"appstore\", readonly: true)"
        } else {
            "    match(type: \"appstore\")"
        }
        val setupCiLine = if (config.useSetupCi) {
            "    setup_ci if ENV['CI']\n"
        } else {
            ""
        }

        val iosBlock = """
platform :ios do
  lane :${config.iosLane.laneName} do
${setupCiLine}${matchLine}
    build_app(scheme: "$scheme")
$iosAction
  end
end
        """.trimIndent()

        val androidBlock = """
platform :android do
  desc "Compila AAB firmado y sube a Google Play (${config.androidTrack.label})"
  lane :deploy do
    gradle(task: "clean bundleRelease")
    upload_to_play_store(
      track: "${config.androidTrack.trackName}",
      json_key_data: ENV["PLAY_STORE_JSON"]
    )
  end
end
        """.trimIndent()

        val header = "default_platform(${if (config.platform == TargetPlatform.ANDROID_ONLY) ":android" else ":ios"})\n\n"
        return when (config.platform) {
            TargetPlatform.BOTH -> "$header$iosBlock\n\n$androidBlock"
            TargetPlatform.IOS_ONLY -> "${header}$iosBlock"
            TargetPlatform.ANDROID_ONLY -> "${header}$androidBlock"
        }
    }

    fun generateWorkflow(config: PipelineConfig): String {
        val branch = config.branch.ifBlank { "main" }
        val name = config.workflowName.ifBlank { "Publicar iOS y Android" }

        val iosJob = """
  ios:
    runs-on: macos-latest
    steps:
      - uses: actions/checkout@v4
      - uses: ruby/setup-ruby@v1
        with:
          ruby-version: '3.2'
          bundler-cache: true
      - run: bundle exec fastlane ios ${config.iosLane.laneName}
        env:
          APP_STORE_CONNECT_API_KEY: ${'$'}{{ secrets.APP_STORE_CONNECT_API_KEY }}
          MATCH_PASSWORD: ${'$'}{{ secrets.MATCH_PASSWORD }}
        """.trimEnd()

        val keystoreStep = if (config.decodeAndroidKeystore) {
            """
      - name: Decodificar keystore Android
        env:
          ANDROID_KEYSTORE: ${'$'}{{ secrets.ANDROID_KEYSTORE }}
        run: |
          if [ -n "${'$'}ANDROID_KEYSTORE" ]; then
            echo "${'$'}ANDROID_KEYSTORE" | base64 --decode > my-upload-key.jks
          fi"""
        } else {
            ""
        }

        val androidJob = """
  android:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: ruby/setup-ruby@v1
        with:
          ruby-version: '3.2'
          bundler-cache: true$keystoreStep
      - run: bundle exec fastlane android deploy
        env:
          PLAY_STORE_JSON: ${'$'}{{ secrets.PLAY_STORE_JSON }}
        """.trimEnd()

        val jobs = when (config.platform) {
            TargetPlatform.BOTH -> "$iosJob\n\n$androidJob"
            TargetPlatform.IOS_ONLY -> iosJob
            TargetPlatform.ANDROID_ONLY -> androidJob
        }

        return """
name: $name
on:
  push:
    branches: [ $branch ]
  workflow_dispatch:

jobs:
$jobs
        """.trimIndent()
    }

    fun generateAppfile(config: PipelineConfig): String {
        val pkg = config.androidPackage.ifBlank { "com.aistudio.publicaci.krtvqx" }
        val email = config.appleIdEmail.ifBlank { "tu-correo@ejemplo.com" }
        val iosLines = """
app_identifier("$pkg")
apple_id("$email")
        """.trimIndent()
        val androidLines = """
package_name("$pkg")
json_key_file(ENV["PLAY_STORE_JSON_PATH"])
        """.trimIndent()
        return when (config.platform) {
            TargetPlatform.BOTH -> "$iosLines\n\n$androidLines"
            TargetPlatform.IOS_ONLY -> iosLines
            TargetPlatform.ANDROID_ONLY -> androidLines
        }
    }

    fun generateGemfile(): String = """
source "https://rubygems.org"

gem "fastlane"
    """.trimIndent()

    fun generatePrompt(config: PipelineConfig): String {
        val secretsList = config.requiredSecrets.joinToString(", ") { it.keyName }
        val runners = when (config.platform) {
            TargetPlatform.BOTH -> "en paralelo (macos-latest y ubuntu-latest)"
            TargetPlatform.IOS_ONLY -> "en macos-latest para iOS"
            TargetPlatform.ANDROID_ONLY -> "en ubuntu-latest para Android"
        }
        val setupCiText = if (config.useSetupCi && config.platform != TargetPlatform.ANDROID_ONLY) {
            "con setup_ci if ENV['CI'] y "
        } else {
            ""
        }
        return "Configura Fastlane ${setupCiText}un workflow de GitHub Actions $runners " +
            "para la rama `${config.branch.ifBlank { "main" }}` de mi app `${config.appName.ifBlank { "MiApp" }}` " +
            "(${config.androidPackage.ifBlank { "com.example.app" }}) usando mis secretos: $secretsList. " +
            "Genera `fastlane/Fastfile`, `fastlane/Appfile`, `Gemfile` y `.github/workflows/release.yml`."
    }

    fun generateAllFiles(config: PipelineConfig): List<GeneratedFile> = listOf(
        GeneratedFile(
            type = ExportFileType.WORKFLOW,
            description = "Orquestador principal en GitHub Actions que ejecuta tus compilaciones en la nube cada vez que haces push a ${config.branch.ifBlank { "main" }}.",
            content = generateWorkflow(config),
        ),
        GeneratedFile(
            type = ExportFileType.FASTFILE,
            description = "Carriles de Fastlane para firmar, compilar y subir automáticamente con desbloqueo seguro de llavero en macOS.",
            content = generateFastfile(config),
        ),
        GeneratedFile(
            type = ExportFileType.APPFILE,
            description = "Identificadores oficiales de tu app para App Store Connect y Google Play Console.",
            content = generateAppfile(config),
        ),
        GeneratedFile(
            type = ExportFileType.GEMFILE,
            description = "Dependencia Ruby necesaria para ejecutar `bundle exec fastlane` de forma reproducible en la nube.",
            content = generateGemfile(),
        ),
        GeneratedFile(
            type = ExportFileType.PROMPT,
            description = "Instrucciones listas para pegar en Claude, ChatGPT o Cursor con los parámetros exactos de tu formulario.",
            content = generatePrompt(config),
        ),
    )
}
