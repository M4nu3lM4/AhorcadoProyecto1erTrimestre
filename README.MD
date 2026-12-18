# El Ahorcado (Jetpack Compose)

Aplicación Android del juego **El Ahorcado**, desarrollada en **Kotlin** con **Jetpack Compose** y **Material 3**.

Proyecto del 1ºer trimestre del módulo **Programación Multimedia y Dispositivos Móviles (PMDMO)**, 2.º CFGS Desarrollo de Aplicaciones Multiplataforma (DAM).

- **Autor:** Manuel Martínez Alcalá
- **Paquete:** `com.dam.ahorcado`

---

## Cómo se juega

1. En la pantalla de **Inicio** se escribe el nombre del jugador, se elige una **categoría** y una **dificultad**.
2. Se elige al azar una palabra de la categoría, sin repetir ninguna dentro de la misma partida.
3. La palabra se muestra oculta (`_ _ _ _`). El jugador escribe una letra y pulsa **Probar**.
    - Si la letra está, se revela en todas sus posiciones.
    - Si no está, se suma un fallo y cambia el dibujo del ahorcado.
    - Si la letra ya se había probado, el campo se marca en rojo.
4. Las letras usadas se muestran debajo del campo.
5. Al terminar la partida se muestra la **puntuación** y un **resumen** de las palabras jugadas (acertadas o falladas). Desde ahí se puede **compartir** el resultado o **jugar otra vez**.

### Categorías
- Animales
- Informática
- Deportes

### Dificultad e intentos

| Dificultad | Intentos |
|---|---|
| Fácil | 8 |
| Normal | 6 |
| Difícil | 4 |

### Puntuación
- Adivinar una palabra suma **20 puntos** (`SCORE_INCREASE`) más **5 puntos por cada intento sobrante**.
- Si se agotan los intentos, la palabra se muestra y no se suma nada.

### Pistas
Si están activadas en Ajustes, el botón **Pista** revela una letra a cambio de **restar un intento**. No se puede usar cuando solo queda un intento.

### Abandonar
Durante la partida, el botón **Abandonar** de la barra superior muestra un diálogo de confirmación. Si se acepta, se vuelve a Inicio.

---

## Ajustes

La sección **Ajustes** se comparte con toda la app y los cambios se aplican en vivo:

| Ajuste | Control | Efecto |
|---|---|---|
| Tema oscuro | `Switch` | Cambia el tema de la app al instante |
| Palabras por partida | `RadioButton` (5 o 10) | Duración de la siguiente partida |
| Activar pistas | `Switch` | Muestra u oculta el botón Pista |
| Mostrar la categoría durante la partida | `Checkbox` | Muestra u oculta la categoría en la pantalla de juego |

---

## Pantallas y navegación

La app usa **una única `MainActivity`** que aloja un `Scaffold` con una `NavigationBar` inferior de **2 secciones** (Jugar y Ajustes) y un `NavHost`.

| Pantalla | Función | Datos que recibe |
|---|---|---|
| `HomeScreen` | Nombre, categoría y dificultad | — |
| `GameScreen` | Partida de ahorcado | Argumentos de ruta: jugador, categoría y dificultad |
| `ResultScreen` | Puntuación, resumen de palabras, compartir | Argumentos de ruta: jugador y puntuación; resumen desde `GameViewModel` |
| `SettingsScreen` | Ajustes | Estado de `SettingsViewModel` |

Rutas:

```
inicio
juego/{jugador}/{categoria}/{dificultad}
resultado/{jugador}/{puntuacion}
ajustes
```

`GameScreen` y `ResultScreen` comparten el mismo `GameViewModel`, creado a nivel del `NavHost`. Por eso Resultado puede mostrar el resumen de palabras sin recibirlo como argumento.

---

## Arquitectura

Arquitectura por capas **UI · ViewModel · Datos**. Las pantallas nunca acceden directamente a los datos: lo hacen a través de un ViewModel.

- **Modelo:** `Category` y `Difficulty` (con su número de intentos).
- **Datos:** un `Set<String>` de al menos 20 palabras por categoría, en archivos Kotlin separados. `GameConstants.kt` define `SCORE_INCREASE` y los valores por defecto.
- **ViewModels:**
    - `GameViewModel`: toda la lógica del juego. Expone un `StateFlow<GameUiState>` inmutable.
    - `SettingsViewModel`: ajustes de la app. Expone un `StateFlow<SettingsUiState>` inmutable.
- **UI:** funciones `@Composable` con elevación del estado. Los componentes auxiliares reciben el estado y los eventos por parámetro, y las pantallas principales tienen `@Preview`.

### Estructura de paquetes

```
com.dam.ahorcado
├── data
│   ├── model          Category, Difficulty
│   ├── words          AnimalWords.kt, ComputerWords.kt, SportWords.kt
│   └── GameConstants.kt
├── ui
│   ├── navigation     Routes.kt, AppNavHost.kt
│   ├── screens        HomeScreen, GameScreen, ResultScreen, SettingsScreen
│   └── theme          Color, Type, Shape, Theme
├── viewmodel          GameViewModel, GameUiState, SettingsViewModel, SettingsUiState
└── MainActivity.kt
```

---

## Conceptos de Compose utilizados

- **Estado:** `remember`, `rememberSaveable`, elevación del estado y `ViewModel` con `StateFlow` (`collectAsState`).
- **Rotación:** el estado de la partida vive en el `ViewModel` (y en `rememberSaveable` para los campos de formulario), así que no se pierde al girar el dispositivo.
- **Navegación:** Navigation Compose con argumentos de ruta y barra de navegación inferior.
- **Listas:** `LazyColumn` para el resumen de palabras.
- **Componentes Material 3:** `Scaffold`, `TopAppBar`, `NavigationBar`, `OutlinedTextField`, `RadioButton`, `ExposedDropdownMenuBox`, `Button`, `Image`, `LinearProgressIndicator`, `Card`, `Switch`, `Checkbox`, `AlertDialog`.
- **Intent implícito:** `Intent.ACTION_SEND` lanzado con `LocalContext.current` para compartir la puntuación.
- **Recursos:** textos en `strings.xml` con `stringResource()`, en **español** (`values/`) e **inglés** (`values-en/`); dibujos del ahorcado en `res/drawable`; colores, tipografía y formas en `ui/theme`.

---

## Cómo ejecutar el proyecto

### Requisitos
- Android Studio (versión estable reciente) con el SDK de Android instalado.
- Un emulador de Android o un dispositivo físico con la depuración USB activada.

### Pasos
1. Clona el repositorio:
   ```bash
   git clone <https://github.com/M4nu3lM4/AhorcadoProyecto1erTrimestre>
   ```
2. Abre la carpeta del proyecto con **Android Studio** (*File → Open*).
3. Espera a que termine la sincronización de **Gradle**.
4. Selecciona un emulador (por ejemplo, *Medium Phone*) o conecta tu dispositivo.
5. Pulsa **Run ▶** (módulo `app`).

La app se ha probado en el emulador *Medium Phone* (API 37).

---

## Notas

- Los datos de la partida y los ajustes **se pierden al cerrar la aplicación**: es el comportamiento esperado, porque todo se guarda en memoria.
- El idioma de la interfaz sigue el idioma del dispositivo (español o inglés).