# Android-DiariViatges-Storage

Aplicació Android **"Diari de Viatges / Crònica de Ruta"** feta amb **Jetpack Compose**, arquitectura **MVVM** i **Navigation Compose**. Permet registrar rutes amb un formulari, generar una postal visual, guardar l'històric a l'emmagatzematge **intern** (JSON a `filesDir`) i exportar la crònica a l'emmagatzematge **extern** amb el *Storage Access Framework*.

## Captures de pantalla

| Formulari (buit) | Formulari (errors de validació) | Formulari (ple) |
|---|---|---|
| ![buit](docs/screenshots/r3_form_empty.png) | ![errors](docs/screenshots/r3_form_errors.png) | ![ple](docs/screenshots/r3_form_filled.png) |

| Selector de data (DatePicker) | Postal / Crònica (PostalScreen) |
|---|---|
| ![datepicker](docs/screenshots/r3_datepicker.png) | ![postal](docs/screenshots/postal.png) |

## Arquitectura MVVM

```
model/       RouteEntry, Difficulty, TravelDiaryUiState, RouteValidator
data/        RouteRepository            (llegeix/escriu diari_viatges.json a filesDir)
viewmodel/   TravelDiaryViewModel       (estat + lògica de validació i desat)
ui/screens/  FormScreen, PostalScreen, HistoryScreen, ExportActions
ui/navigation/ AppNavigation            (NavHost amb Navigation Compose)
```

- **Model**: `RouteEntry` és una `data class` **immutable** (`val`) i `@Serializable`. `TravelDiaryUiState` agrupa els camps del formulari, els errors de validació i la llista de l'històric.
- **ViewModel**: `TravelDiaryViewModel` guarda un `MutableStateFlow` **privat** i exposa un `StateFlow` **públic** amb `.asStateFlow()`. Cada canvi crea un estat nou amb `.copy()`. Valida el formulari (nom i destí no buits, pressupost vàlid, data) i desa la ruta al repositori.
- **Vista**: les pantalles Compose només **observen** l'estat (`collectAsStateWithLifecycle`) i envien **esdeveniments** al ViewModel (`onRouteNameChange`, ...). No contenen lògica de negoci.
- **Pas de dades entre pantalles**: en prémer *Generar Postal*, el `RouteEntry` es serialitza a **JSON** i viatja com a argument de navegació (`PostalDestination(routeJson)`); la postal el deserialitza.

## Comparativa tècnica: emmagatzematge intern vs. extern

| | Intern (`filesDir`) | Extern (Storage Access Framework) |
|---|---|---|
| Què fa l'app | Desa **automàticament** l'històric a `diari_viatges.json` cada cop que es genera una crònica | L'usuari prem *Exportar* i **tria** carpeta i nom amb el selector del sistema |
| On és | `/data/data/<paquet>/files/` (privat) | Carpeta que escull l'usuari (p. ex. *Documents* o *Descàrregues*) |
| Permisos | Cap | Cap: l'usuari concedeix l'accés a aquell fitxer concret |
| Visibilitat | Només la nostra app | L'usuari i altres apps (gestor de fitxers, correu...) |
| **Si es desinstal·la l'app** | **S'esborra** amb l'app | **Es conserva**: el fitxer ja no pertany a l'app |

Nota: al manifest hi ha `allowBackup="false"`, així l'històric intern no es restaura des de la còpia de seguretat de Google en reinstal·lar l'app: en desinstal·lar, les dades internes es perden de debò.

En resum: `filesDir` serveix per a les dades de funcionament de l'app (el diari), i el SAF per a lliurar a l'usuari una còpia que li pertany.

## Conceptes apresos

- **`OutlinedTextField`** amb `isError` i `supportingText` per a validació visual en temps real; `KeyboardType.Decimal` per al pressupost.
- **`FilterChip`**: selector d'opció única per a la dificultat (Fàcil, Moderada, Exigent).
- **`DatePickerDialog` / `DatePicker` (Material 3)**: retorna milisegons UTC, per això es formata en zona UTC.
- **`Switch`** amb etiqueta descriptiva ("Ruta feta en solitari").
- **`StateFlow` + `.copy()`**: estat reactiu i immutable.
- **Navigation Compose type-safe**: destinacions `@Serializable` i `toRoute()`.
- **`kotlinx.serialization`**: conversió `RouteEntry` ↔ JSON, tant per a l'històric com per al pas de dades.
- **`context.filesDir` + `Dispatchers.IO`**: lectura/escriptura de fitxers fora del fil principal.
- **`ActivityResultContracts.CreateDocument("text/plain")`**: obre el selector del sistema i retorna un `Uri` on escrivim amb `contentResolver.openOutputStream`.
- **`Intent.ACTION_SEND`** + `Intent.createChooser`: compartir la crònica per WhatsApp o correu.

Tots aquests components estan comentats al codi font.

## Com executar-ho

Obrir el projecte amb Android Studio i executar la configuració `app`, o des de la terminal:

```
./gradlew testDebugUnitTest assembleDebug
```

## Git

Un commit per funcionalitat: R1 model, R2 ViewModel, R3 formulari, R4 navegació i postal, R5 emmagatzematge intern, R6 exportació SAF i compartir, R7 README.
