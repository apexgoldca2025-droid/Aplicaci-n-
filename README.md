# PublicaCI · Publica tu App en 1 Clic a App Store y Google Play

Aplicación Android (Kotlin + Jetpack Compose), guía web interactiva con índice (`docs/index.html`) y automatización lista para GitHub Actions + Fastlane.

## Qué incluye este repositorio

- **App Android (`app/`)**: Guía paso a paso con índice navegable, calculadora mensual de costos en GitHub Actions, checklist interactivo de 4 secretos, formulario tipo asistente en 4 pasos y exportador de archivos con resaltado de sintaxis.
- **Página web interactiva (`docs/index.html`)**: Versión web responsive lista para GitHub Pages con índice lateral, formulario interactivo y descarga directa de `release.yml`, `Fastfile`, `Appfile` y `Gemfile`.
- **Workflow en paralelo (`.github/workflows/release.yml`)**: Ejecuta `macos-latest` (iOS) y `ubuntu-latest` (Android) al mismo tiempo en cada push a `main`.
- **Fastlane (`fastlane/Fastfile`, `fastlane/Appfile`, `Gemfile`)**: Incluye `setup_ci if ENV['CI']` para desbloquear el llavero temporal en macOS sin bloqueos.

## 4 Secretos requeridos en GitHub

Ve a **Settings → Secrets and variables → Actions** y agrega:

1. `APP_STORE_CONNECT_API_KEY` — Llave oficial de App Store Connect para subir compilaciones a TestFlight/App Store.
2. `MATCH_PASSWORD` — Contraseña de tus certificados iOS gestionados con Fastlane Match.
3. `ANDROID_KEYSTORE` — Tu llave privada de firma Android (`.jks`) codificada en base64.
4. `PLAY_STORE_JSON` — JSON de cuenta de servicio de Google Play Console.

## Costos reales en GitHub Actions

- **Proyecto Público:** `$0 USD` (ilimitado en `macos-latest` y `ubuntu-latest`).
- **Proyecto Privado (GitHub Free):** `$12 USD/mes incluidos` (~190 min gratis en Mac al mes; `$0.062/min` adicional).
