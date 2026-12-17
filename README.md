# Cardly

![Kotlin](https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?style=flat&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat&logo=jetpackcompose&logoColor=white)
![Ktor](https://img.shields.io/badge/Ktor-3.6.2-087CFA?style=flat&logo=ktor&logoColor=white)
![Koin](https://img.shields.io/badge/Koin-4.2.2-F7931E?style=flat)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24-3DDC84?style=flat&logo=android&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20MVVM-FF6700?style=flat)

**Cardly** (`dev.emlabs.cardly`) es una aplicación Android nativa construida **100% en Kotlin moderno** por **EMLabs** con **Jetpack Compose (Material 3)** y **Clean Architecture** para escanear tarjetas físicas con la cámara y registrar su número (PAN de 16 dígitos) de forma segura.

---

## Características principales

- **Escaneo óptico de tarjetas:** Integración con **Stripe CardScan** mediante un controlador seguro respecto al ciclo de vida (`CardScannerController`) conectado a Compose por `SharedFlow`.
- **Tarjeta física 100% Jetpack Compose:** `PhysicalCardView` con proporción ISO/IEC 7810 (`1.586:1`), gradiente geométrico en `Canvas`, chip minimalista, círculos abstractos, tipografía `Figtree` y edición/formateo de 16 dígitos con las APIs modernas basadas en estado (`TextFieldState`, `InputTransformation`, `OutputTransformation`).
- **Diseño adaptable y Material 3:** Soporte nativo para **Portrait**, **Landscape** y **Light / Dark Mode**, con diálogos personalizados en Compose (`CardlyAlertDialog`) y saludo dinámico según la hora del día.
- **Sesión persistente reactiva:** **DataStore Preferences** expuesto como `Flow<UserSession?>` con resolución automática de ruta inicial.
- **Navegación Type-Safe:** **Single-Activity** con **Navigation Compose** y rutas `@Serializable` (`LoginRoute`, `CardScanRoute`).
- **Red 100% Kotlin y modo demo:** **Ktor Client** + `kotlinx.serialization` (cero Gson/Retrofit) con manejo tipado de errores (`AppResult` / `DomainError`) y modo demo incluido cuando no se configura una URL de backend.

---

## Arquitectura

```mermaid
flowchart TD
    subgraph Presentation["Presentation Layer (Jetpack Compose + MVVM)"]
        UI["Screens & Components\nLoginScreen, CardScanScreen,\nPhysicalCardView, CardlyAlertDialog"]
        VM["ViewModels\nStateFlow<UiState> & SharedFlow<Event>"]
        NAV["CardlyNavHost (Type-Safe Routes)"]
        UI -->|User Intents| VM
        VM -->|StateFlow / SharedFlow| UI
        NAV --> UI
    end

    subgraph Domain["Domain Layer (Pure Kotlin)"]
        UC["UseCases\nLogin, Logout, ObserveActiveSession,\nValidateCardNumber, RegisterCard, GetGreetingPeriod"]
        REPO_IF["Repository Interfaces\nAuthRepository, CardRepository"]
        MODEL["Models & Result\nCard, UserSession, AppResult, DomainError"]
        UC --> REPO_IF
        UC --> MODEL
    end

    subgraph Data["Data Layer"]
        REPO_IMPL["AuthRepositoryImpl\nCardRepositoryImpl"]
        KTOR["CardApiClient\n(Ktor + kotlinx.serialization)"]
        DS["SessionDataStore\n(DataStore Preferences)"]
        REPO_IMPL --> KTOR
        REPO_IMPL --> DS
    end

    subgraph DI["Dependency Injection (Koin)"]
        KOIN["NetworkModule, DataModule,\nDomainModule, PresentationModule"]
    end

    VM --> UC
    REPO_IMPL -.implements.-> REPO_IF
    KOIN -.injects.-> Presentation
    KOIN -.injects.-> Domain
    KOIN -.injects.-> Data
```

---

## Stack tecnológico

| Área | Tecnología |
|---|---|
| **Lenguaje** | Kotlin 2.3.21 + Coroutines + Flow (`StateFlow` / `SharedFlow`) |
| **UI** | Jetpack Compose (BOM 2026.12.00) + Material 3 + Previews Light/Dark/Landscape |
| **Navegación** | Navigation Compose Type-Safe (`@Serializable`) |
| **Networking** | Ktor Client 3.6.2 (`OkHttp`, `ContentNegotiation`, `Logging`, `HttpTimeout`) |
| **Serialización** | `kotlinx.serialization` |
| **Inyección de Dependencias** | Koin 4.2.2 (Kotlin DSL) |
| **Persistencia local** | Jetpack DataStore Preferences |
| **Escaneo de tarjetas** | Stripe CardScan (`com.stripe:stripecardscan:24.1.0`) |
| **Build System** | Gradle 9.6.0 + AGP 9.5.3 + Version Catalog (`libs.versions.toml`) |
| **Testing** | JUnit 4 + `kotlinx-coroutines-test` + Fakes en memoria |

---

## Cómo probarla localmente

La app incluye **modo demo por defecto** para que puedas compilarla y probar el flujo completo apenas la clones:

- **Correo demo:** `demo@emlabs.dev`
- **Contraseña demo:** `cardly123`

Si deseas conectar tu propio backend, agrega estas variables opcionales en `local.properties` (ignorado por Git):

```properties
CARD_API_BASE_URL=https://api.example.com/
CARD_API_TOKEN=your-api-token
DEMO_EMAIL=demo@emlabs.dev
DEMO_PASSWORD=cardly123
```

---

## Compilación y pruebas

```bash
# Ejecutar pruebas unitarias (JVM, sin emulador)
./gradlew :app:testDebugUnitTest

# Compilar APK debug
./gradlew :app:assembleDebug
```

---

## Capturas de pantalla

### Vista Portrait y Diálogos Material 3

| Login | Validación de credenciales | Escaneo de tarjeta | Confirmación de cierre |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/login_portrait.jpeg" alt="Login Portrait" width="200" /> | <img src="docs/screenshots/login_crede_error_dialog.jpeg" alt="Dialogo de error" width="200" /> | <img src="docs/screenshots/home_portrait.jpeg" alt="Home Portrait" width="200" /> | <img src="docs/screenshots/home_logout_dialog.jpeg" alt="Dialogo de cierre de sesion" width="200" /> |

### Vista Landscape (Diseño Adaptable)

| Login Landscape | Escaneo de tarjeta Landscape |
| :---: | :---: |
| <img src="docs/screenshots/login_landscape.jpeg" alt="Login Landscape" width="400" /> | <img src="docs/screenshots/home_landscape.jpeg" alt="Home Landscape" width="400" /> |

---

## Autor

**Edwin Martínez** — *EMLabs*
