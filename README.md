# RomDress

Un armario virtual para Android. Cataloga tu ropa con una foto o escaneando el código de barras de la etiqueta, monta conjuntos por zonas (cabeza, torso, piernas, pies) y pruébatelos sobre un monigote 2D. Registra qué te pones cada día y descubre qué prendas se ganan su precio.

Práctica final de *Aplicaciones para Dispositivos Móviles*, Grado en Ingeniería Informática, UCAM (2026-27).

## Tecnologías

- **Kotlin** + **Jetpack Compose** (Material 3, diseño adaptativo para móvil y tablet)
- **Navigation Compose** con rutas tipadas y paso de parámetros
- **MVVM** con `StateFlow` y **Hilt** para la inyección de dependencias
- **Room** para almacenamiento local sin conexión, incluida una relación muchos a muchos con atributo (conjunto ↔ prenda ↔ zona)
- **Firebase Auth** y **Firestore** para cuentas y sincronización entre dispositivos
- **ML Kit** para el escáner de códigos de barras (y, si da tiempo, recorte del fondo de la foto); **Palette** para el color dominante
- **WorkManager** para recordatorios y **Compose Canvas** para el monigote

SDK mínimo: 26 (Android 8).

## Equipo

| Bloque | Persona | Rama |
|---|---|---|
| A · Armario y prendas (integrador) | Susu | `feat/armario` |
| B · Conjuntos y probador | Marcos | `feat/conjuntos` |
| C · Cuenta y adaptativo | Mateo | `feat/cuenta` |
| D · Seguimiento y multimedia | Antonio | `feat/seguimiento` |

## Cómo arrancar

1. Clona el repo y ábrelo en Android Studio (`File → Open`, la carpeta con `settings.gradle.kts`).
2. Si pide instalar **Android SDK Platform 37**, acepta (`compileSdk = 37`).
3. **Sync** (icono del elefante). La primera vez tarda varios minutos: baja Hilt, Room, Navigation y KSP.
4. ▶ en un emulador (Pixel, API 35 o 36) o en tu móvil con depuración USB.
5. Comprueba que puedes dar de alta una prenda y que al girar el móvil el formulario no se borra.

Crea tu rama desde `main` (`git checkout -b feat/<tu-bloque> main`) y añade tus rutas en `ui/navigation/Screens.kt` y tu `composable<>` en `NavigationWrapper.kt`. `Prenda`, `PrendaDao` y `PrendaRepository` son del bloque A: si necesitas un campo nuevo, abre un Issue.

## Estructura

```
app/src/main/java/com/romdress/app/
├── RomDressApplication.kt   @HiltAndroidApp
├── MainActivity.kt          @AndroidEntryPoint → NavigationWrapper()
├── domain/                  modelos que ve la UI (Prenda, Categoria, Zona, Temporada, Estilo)
├── data/
│   ├── local/               Room: PrendaEntity, PrendaDao, PrendaMappers, RomDressDatabase
│   └── PrendaRepository.kt  devuelve Prenda, nunca PrendaEntity
├── di/DatabaseModule.kt     Hilt: provee la BD y los DAO
└── ui/
    ├── navigation/          Screens.kt (rutas @Serializable) · NavigationWrapper.kt (NavHost)
    ├── components/          PrendaCard, EstadoVacio, ColorUtils
    └── screens/
        ├── armario/         ArmarioScreen · ArmarioViewModel · ArmarioUiState
        └── prenda/          PrendaDetalleScreen/ViewModel · PrendaFormScreen/ViewModel
```

Cada bloque añade sus entidades y DAO en `data/local/`, su repositorio en `data/`, y sus pantallas en `ui/screens/<bloque>/`. `RomDressDatabase.kt` es el único fichero compartido: cada uno añade su entidad y sube la versión por Issue (B = v2, D = v3).

## Reglas del repositorio

- Nadie hace commit directo a `main`: una rama por bloque y Pull Request revisado por otra persona.
- Los mensajes de commit siguen [Conventional Commits](https://www.conventionalcommits.org/es/): `feat:`, `fix:`, `docs:`, `chore:`, `build:`.
- Como mínimo un merge a `main` por semana, aunque la funcionalidad vaya detrás de una pantalla «próximamente».
- Cada PR enlaza su Issue (`Closes #n`).

## Calendario (entrega: 22 de diciembre de 2026)

| Semanas | Fechas | Hito |
|---|---|---|
| 1 | 14-20 oct | Esqueleto en `main`: proyecto, Hilt, Room, navegación, CRUD de prendas a mano |
| 2-3 | 21 oct - 3 nov | Detalle de prenda y filtros, conjuntos, login local, calendario, escáner, Firebase Auth, gráficos |
| 4 | 4-10 nov | **Demo interna 1**: las 10 pantallas navegan. Fotos, probador v1, sincronización con Firestore, notificaciones |
| 5-6 | 11-24 nov | Monigote en Canvas, diseño adaptativo, color dominante. **Demo interna 2**: foto → conjunto → monigote de principio a fin |
| 7-9 | 25 nov - 15 dic | Corrección de bugs, pruebas cruzadas en el móvil de cada uno, memoria. **Congelación de código: 15 dic** |
| 10 | 16-22 dic | Revisión final y APK firmado. Entrega el 20 o el 21 |

El plan detallado, semana a semana y por persona, está en `docs/plan-semanal.md`.
