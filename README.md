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
| A · Armario y prendas (integrador) | | `feat/armario` |
| B · Conjuntos y probador | | `feat/conjuntos` |
| C · Cuenta y adaptativo | | `feat/cuenta` |
| D · Seguimiento y multimedia | | `feat/seguimiento` |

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
