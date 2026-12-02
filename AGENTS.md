# Reglas del Proyecto — Bluma (Material 3 Expressive + Frosted Glass)

> **IMPORTANTE — Fuente Única de Verdad (`BRAND.md`):** Consulta siempre [`BRAND.md`](BRAND.md) antes de implementar nuevas funciones, modificar la interfaz o realizar cambios visuales, de marca o de arquitectura.

## Entorno y Compilacion (CRITICO)
- **NO compilar localmente:** Nunca ejecutes `./gradlew`, `gradle` ni descargues el Android SDK en esta PC. La compilacion se realiza exclusivamente en la nube mediante `.github/workflows/build-apk.yml`.
- Al terminar de generar o modificar archivos, haz `git add .`, `git commit` y `git push origin main` para que GitHub Actions compile el APK.
- **Pruebas en dispositivo físico (ADB):** Siempre que se haga `git push` y se pida probar en el teléfono, ejecuta `powershell -ExecutionPolicy Bypass -File .\tools\install-device.ps1` para esperar la compilación en la nube, descargar el APK e instalarlo por USB/ADB.
- **APK instalable directo y firma persistente:** En `app/build.gradle.kts`, mantén `isMinifyEnabled = true`, `isShrinkResources = true` y la firma persistente configurada (`kiri-release.jks` si existe `KEYSTORE_BASE64`, con respaldo `debug`) sin alterar `applicationId` (`com.frostbrowser.app`).

## Arquitectura y Dependencias
- Lenguaje: **Kotlin** + **Jetpack Compose** + **Android System WebView** (`android.webkit.WebView`).
- Librerias permitidas: Compose Material 3 (`1.5.0+` con APIs Expressive) y `dev.chrisbanes.haze:haze` para el efecto Frosted Glass en tiempo real.
- Prohibido: GeckoView, binarios de Chromium o librerias pesadas.

## Diseno Visual (Material You 2027: Expressive + Frosted Glass)
- **Color Dinamico:** Usar `dynamicDarkColorScheme` / `dynamicLightColorScheme` en Android 12+ para tenir toda la interfaz con los colores del fondo de pantalla del sistema.
- **Superficies Frosted Glass:** Usar `enableEdgeToEdge()` para que la web ocupe toda la pantalla y aplicar desenfoque `Haze` + translucidez (`surfaceContainerHigh.copy(alpha = 0.72f)`, `blurRadius = 20.dp`) y borde fino (`0.5.dp`) en la barra flotante inferior y menus.
- **Material 3 Expressive:** Barra flotante inferior tipo pildora (Floating Toolbar), fisicas de resorte (`spring()`) en transiciones y gestor limpio de pestanas.

## Rendimiento y Privacidad
- Bloqueador de anuncios nativo interceptando peticiones en `shouldInterceptRequest` con un `HashSet` en memoria ($O(1)$).
- Liberar correctamente cada `WebView` (`stopLoading()`, `removeAllViews()`, `destroy()`) al cerrar una pestana.
