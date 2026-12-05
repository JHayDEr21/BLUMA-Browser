# Reglas del Proyecto — Bluma (Material 3 Expressive + Frosted Glass)

> **IMPORTANTE — Fuente Única de Verdad (`BRAND.md`):** Consulta siempre [`BRAND.md`](BRAND.md) antes de implementar nuevas funciones, modificar la interfaz o realizar cambios visuales, de marca o de arquitectura.

## Entorno y Compilacion (CRITICO)
- **NO compilar localmente:** Nunca ejecutes `./gradlew`, `gradle` ni descargues el Android SDK en esta PC. La compilacion se realiza exclusivamente en la nube mediante `.github/workflows/build-apk.yml`.
- Al terminar de generar o modificar archivos, haz `git add`, `git commit` y `git push origin main` para que GitHub Actions compile los APKs y los publique **únicamente en GitHub Actions → Artifacts** (retención de 14 días).
- **Pruebas en dispositivo móvil:** Descarga el APK de prueba directamente desde **GitHub Actions → Artifacts** en el teléfono móvil (`arm64-v8a` / `armeabi-v7a`). Las **GitHub Releases** oficiales se publican exclusivamente al subir manualmente una etiqueta de versión (`git tag vX.Y.Z && git push origin vX.Y.Z`).
- **APK instalable directo y firma persistente:** En `app/build.gradle.kts`, mantén `isMinifyEnabled = true`, `isShrinkResources = true` y la firma persistente configurada (`kiri-release.jks` si existe `KEYSTORE_BASE64`, con respaldo `debug`) sin alterar `applicationId` (`com.frostbrowser.app`).

## Conectores MCP y Agent Skills (OBLIGATORIO antes de escribir código)
- **MCP `context7`:** Consulta siempre documentación oficial actualizada de Jetpack Compose, Material 3 (`1.5.0+` Expressive), `Haze` y `androidx.webkit` / `android.webkit` antes de escribir código.
- **MCP `github`:** Úsalo para inspeccionar runs y logs de compilación en GitHub Actions, así como gestionar releases.
- **MCP `sequential-thinking`:** Úsalo para planificar refactors arquitectónicos complejos paso a paso (como la Arquitectura Híbrida de 3 Temas `BrowserThemeStyle`).
- **Skills globales + skill de proyecto:** Respeta siempre [`.agent/skills/bluma-architecture/SKILL.md`](.agent/skills/bluma-architecture/SKILL.md) junto con los skills globales instalados en `~/.gemini/antigravity/skills/` (enlazados en `.github/skills` para VS Code): `apple-design`, `liquid-glass-design`, `gestures`, `compose-animations`, `compose-component-design`, `compose-performance`, `compose-state-and-effects`, `jetpack-compose-performance`, `edge-to-edge`, `material-3`, `r8-analyzer` y `github-actions-templates`.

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
