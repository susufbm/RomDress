
# RomDress — Plan semanal por bloques

> **Cómo usar este plan**
> Cuatro verticales, una por persona. Cada semana tiene las tareas de cada bloque y un **hito común** que se comprueba el último día de la semana. Marca las casillas; si una semana se cierra con casillas sin marcar, **lo que no se hizo se recorta, no se arrastra**.

## Las cuatro verticales

Cada persona lleva sus pantallas enteras: Composable + ViewModel + repositorio + entidades de Room. Nadie edita ficheros de otro bloque; si necesita algo, abre un Issue.

| Bloque | Pantallas | Entidades Room | Funcionalidad avanzada | Rama |
|---|---|---|---|---|
| **A SUSU · Armario y prendas** (integrador) | `armario`, `prenda/{id}`, `prenda/nueva` | `Prenda`, `CatalogoItem` | **Escáner** de etiqueta (ML Kit) | `feat/armario` |
| **B MARCOS · Conjuntos y probador** | `conjuntos`, `conjunto/{id}`, `probador` | `Conjunto`, `ConjuntoPrenda` (con `zona`) | **Monigote** en Canvas | `feat/conjuntos` |
| **C MATEO · Cuenta y adaptativo** | `splash`, `login`, `registro`, `ajustes` | — (DataStore + Firebase) | Diseño adaptativo + Firebase | `feat/cuenta` |
| **D ANTONIO · Seguimiento y multimedia** | `calendario`, `estadisticas` | `RegistroUso` | **Gráficos** + **notificaciones** + foto y color dominante · *Opcional:* recorte del fondo | `feat/seguimiento` |

**Dependencias entre bloques** (quién espera a quién):

- Todos esperan al **esqueleto de A** (semana 1). Hasta entonces, B, C y D hacen trabajo sin código.
- B y D **leen** `Prenda` y `PrendaRepository` de A. No los modifican: campo nuevo = Issue a A.
- A integra la **foto de D** en `prenda/nueva` (semana 4).
- B usa el **color dominante de D** para pintar el monigote (semana 6). Si el recorte opcional de D funciona, B además superpone las prendas recortadas.
- C sustituye el login local por **Firebase Auth** sin que los demás toquen nada (semana 3): por eso el login local de la semana 2 ya expone un `AuthRepository` con la misma interfaz.

**Reglas que no se negocian:** rama por bloque · PR con revisión de otro · Conventional Commits · **un merge a `main` por semana** · nadie hace commit directo a `main`.

---

## Semana 1 · 14-20 octubre — Esqueleto

**Hito:** `main` compila, arranca, enseña una rejilla de prendas de Room y permite dar de alta una a mano. Prueba de giro superada.

**A**
- [ ] Repo `romdress` en GitHub, README, `.gitignore`, plantilla de PR, CODEOWNERS; invitar a los tres
- [ ] Rama `main` protegida (PR obligatorio, 1 aprobación, Code Owners)
- [ ] Un Issue por pantalla (12) con etiqueta `bloque-A/B/C/D`
- [ ] Proyecto Android Studio: RomDress, `com.romdress.app`, minSdk 26, Kotlin DSL
- [ ] Dependencias: Compose BOM, Navigation, Hilt, Room + KSP, ViewModel Compose, Material3 adaptive
- [ ] Paquetes `ui/ domain/ data/ di/ navigation/` + `@HiltAndroidApp`
- [ ] `Prenda`, `PrendaDao`, `RomDressDatabase`, módulo Hilt, `PrendaRepository`
- [ ] `NavHost` con `armario`, `prenda/nueva`, `prenda/{id}`
- [ ] `ArmarioScreen` con `LazyVerticalGrid` + `ArmarioViewModel` (`UiState` + `StateFlow`)
- [ ] `PrendaFormScreen` con `rememberSaveable`; guarda y vuelve
- [ ] Girar el móvil con el formulario a medias: no se borra nada

**B**
- [ ] Silueta del monigote en papel: proporciones y las cuatro zonas (cabeza, torso, piernas, pies) con coordenadas relativas (0-1)
- [ ] Diseñar `Conjunto`, `ConjuntoPrenda(conjuntoId, prendaId, zona)` y la consulta `@Relation` que hará falta
- [ ] Leer la parte de Room de los apuntes de Room hasta entender `@Relation` y `@Junction`

**C**
- [ ] Crear el proyecto en la consola de Firebase; activar Auth por correo y Firestore (modo test); guardar `google-services.json` **fuera** del repo
- [ ] Diseñar la interfaz `AuthRepository` (`login`, `registro`, `logout`, `usuarioActual: Flow<Usuario?>`) para que la versión local y la de Firebase sean intercambiables
- [ ] Bocetar en papel las pantallas de login, registro y ajustes

**D**
- [ ] Proyecto aparte de prueba: `PickVisualMedia` (galería) + `TakePicture` con `FileProvider` (cámara). Que funcione en su móvil
- [ ] Probar la API **Palette** sobre una foto y sacar el color dominante
- [ ] Elegir librería de gráficos (**Vico**) y hacer un gráfico de barras de prueba
- [ ] Diseñar `RegistroUso(id, fecha, conjuntoId)`
- [ ] *(Opcional)* Probar ML Kit **Subject Segmentation** en el mismo proyecto de prueba, con una prenda real: si en su móvil recorta bien, el recorte sigue en el plan; si no, se descarta ya

**Común**
- [ ] Viernes: todos clonan `main`, compilan y ejecutan. Si a alguien no le compila, se arregla antes del lunes

---

## Semana 2 · 21-27 octubre — Cada uno su pantalla

**Hito:** cuatro ramas abiertas sobre `main`, cada una con al menos una pantalla propia navegable. Primer merge de cada bloque.

**A**
- [ ] `PrendaDetailScreen`: ficha completa, botón editar y borrar (con confirmación)
- [ ] Chips de categoría y color en `LazyRow` + buscador por nombre en `armario`
- [ ] `assets/catalogo.json` con 30-40 prendas inventadas (código de barras, tienda, referencia, nombre, categoría, precio)
- [ ] `CatalogoItem` en Room, precarga desde el JSON en el primer arranque (`RoomDatabase.Callback`)
- [ ] Revisar y fusionar los PR de B, C y D

**B**
- [ ] `Conjunto` y `ConjuntoPrenda` en Room, migración de la base de datos (versión 2)
- [ ] `ConjuntoDao` con la consulta `@Relation` + `@Junction` que devuelve un conjunto con sus prendas y zonas
- [ ] `ConjuntosScreen`: lista de conjuntos + crear conjunto con nombre
- [ ] Selector de prendas por zona (lista de `Prenda` filtrada por categoría → zona)

**C**
- [ ] `splash` que decide destino según `usuarioActual`
- [ ] `login` y `registro` con validación de campos (correo, contraseña ≥ 6, repetir contraseña)
- [ ] `AuthRepository` **local** (DataStore) que cumple la interfaz
- [ ] `ajustes`: tema claro/oscuro/sistema y moneda, guardados en DataStore; cerrar sesión

**D**
- [ ] `RegistroUso` en Room (versión 3; coordinar la numeración con B por Issue)
- [ ] `CalendarioScreen`: rejilla mensual, día con registro marcado; tocar un día → elegir conjunto
- [ ] `RegistroUsoRepository` con «veces usado» por conjunto y por prenda

**Común**
- [ ] Acordar en un Issue el orden de las **migraciones de Room** (B = v2, D = v3) para no pisarse

---

## Semana 3 · 28 octubre-3 noviembre — Funcionalidad avanzada 1 de cada uno

**Hito:** merge semanal. Escáner funcionando, detalle de conjunto, Firebase Auth real, primer gráfico.

**A**
- [ ] Escáner con ML Kit `barcode-scanning` (modelo empaquetado) + CameraX en `prenda/nueva`
- [ ] Código leído → búsqueda en `CatalogoItem` → formulario prerrellenado; si no está, formulario vacío con el código guardado
- [ ] Permiso de cámara pedido al pulsar «Escanear»; si se deniega, campo de referencia a mano

**B**
- [ ] `ConjuntoDetailScreen` (`conjunto/{id}`): prendas por zona, veces usado, favorito, borrar
- [ ] Borrar una prenda que está en conjuntos: `ForeignKey` con `onDelete = CASCADE` en `ConjuntoPrenda` y comprobarlo
- [ ] Editar un conjunto (cambiar la prenda de una zona)

**C**
- [ ] `AuthRepository` **Firebase**: registro, login, logout, recuperación de contraseña
- [ ] `google-services.json` entra al repo **solo si** el grupo decide no rotar las claves; si no, cada uno lo copia a mano (documentarlo en el README)
- [ ] Errores de Firebase traducidos a mensajes en pantalla (correo ya usado, contraseña incorrecta, sin red)

**D**
- [ ] `EstadisticasScreen` con Vico: prendas por categoría (barras) y reparto de colores
- [ ] Consultas agregadas en los DAO (`GROUP BY categoria`, etc.)
- [ ] Coste por uso = precio / veces usado, calculado en el repositorio

**Común**
- [ ] Revisar que **ninguna pantalla** accede a Room o Firebase sin pasar por ViewModel → Repository

---

## Semana 4 · 4-10 noviembre — Demo interna 1

**Hito (obligatorio): las 10 pantallas navegan de principio a fin en un móvil real.** Se graba un vídeo de 2 minutos. Si falta una pantalla, su dueño no empieza nada nuevo hasta que esté.

**A**
- [ ] Integrar el componente de foto de D en `prenda/nueva` (tercera vía de alta)
- [ ] Miniatura de la foto en la rejilla y en el detalle
- [ ] Coste por uso de D en el detalle de prenda

**B**
- [ ] `ProbadorScreen` **v1**: silueta como imagen + miniaturas de las prendas del conjunto superpuestas por zona con `Box`
- [ ] Elegir conjunto desde el probador

**C**
- [ ] Sincronización con **Firestore**: subir prendas y conjuntos al guardar; bajar al iniciar sesión
- [ ] Decidir y documentar la regla de conflicto (gana el más reciente por `fechaModificacion`)
- [ ] Funciona sin red: Room es la verdad local, Firestore se pone al día cuando vuelve la conexión

**D**
- [ ] Componente `FotoPrenda` reutilizable: cámara o galería, guarda JPEG en almacenamiento interno, devuelve la ruta
- [ ] Permisos de cámara y `READ_MEDIA_IMAGES` pedidos al usarlos; denegados → solo galería o sin foto
- [ ] Notificación diaria con WorkManager: «¿Qué te has puesto hoy?» → abre `calendario`
- [ ] Permiso `POST_NOTIFICATIONS` (Android 13+) pedido desde ajustes, no al arrancar

**Común**
- [ ] **Demo 1** el viernes 7 o el lunes 10. Vídeo guardado. Lista de bugs en Issues con etiqueta `bug`

---

## Semana 5 · 11-17 noviembre — Lo que distingue

**Hito:** merge semanal. Monigote en Canvas, app adaptativa en tablet, aviso de prendas sin usar.

**A**
- [ ] Ordenar el armario (recientes, más usadas, coste por uso)
- [ ] Edición de prenda reutilizando `PrendaFormScreen`
- [ ] Arreglar los bugs de la demo 1 asignados a A

**B**
- [ ] Monigote en **Compose Canvas**: silueta dibujada con `Path`, cada zona rellenada con el color de la prenda (`Prenda.color`)
- [ ] Miniatura de cada prenda junto a su zona
- [ ] Silueta configurable (dos o tres opciones) leída de ajustes

**C**
- [ ] `WindowSizeClass`: barra inferior en compacto, `NavigationRail` en mediano/expandido
- [ ] Rejilla de 2 columnas en compacto y 4 en expandido
- [ ] Armario y detalle lado a lado en tablet (lista-detalle)

**D**
- [ ] Color dominante con **Palette** al guardar la foto → rellena `Prenda.color` si el usuario no lo ha puesto
- [ ] Aviso semanal de prendas sin usar en 90 días (WorkManager periódico)
- [ ] Gráfico de uso por mes en estadísticas
- [ ] *(Opcional, solo si lo obligatorio está hecho)* Recorte del fondo con Subject Segmentation en `FotoPrenda`: guarda además un PNG con transparencia

**Común**
- [ ] Todos prueban la app en el **emulador de tablet** al menos una vez

---

## Semana 6 · 18-24 noviembre — Demo interna 2

**Hito (obligatorio): flujo completo foto → prenda → conjunto → monigote → registro en calendario → estadísticas, en un móvil real y en tablet.** Vídeo de 3 minutos. **Última semana de funcionalidad nueva.**

**A**
- [ ] Bugs del flujo de alta en las tres vías
- [ ] Estado vacío de cada pantalla («Aún no tienes prendas» con botón)
- [ ] Revisión de todos los PR pendientes

**B**
- [ ] Monigote con colores y miniaturas finales
- [ ] *(Opcional)* Si D entregó el recorte el 18: prendas recortadas superpuestas sobre las zonas
- [ ] **Compartir el monigote como imagen** (`Picture` / `drawToBitmap` → `FileProvider` → Intent)
- [ ] Marcar «me lo he puesto hoy» desde el conjunto → crea `RegistroUso`

**C**
- [ ] Prueba completa en tablet de las 10 pantallas
- [ ] Eliminar cuenta y borrar datos (ajustes)
- [ ] Pantalla de «sin conexión» que no bloquea la app

**D**
- [ ] Tocar una notificación lleva a la pantalla correcta (deep link al `NavHost`)
- [ ] Estadísticas: prendas sin usar y top 5 por coste por uso
- [ ] Bugs del calendario (cambio de mes, día de hoy)
- [ ] *(Opcional)* Si el recorte funciona, entregárselo a B el **lunes 18** como mucho; si no está, se cierra y va a vías futuras

**Común**
- [ ] **Demo 2** el viernes 21 o el lunes 24
- [ ] **Decisión de recorte**: si el monigote en Canvas no está, se queda el v1 con `Box`. Si el recorte del fondo no está integrado el **24 de noviembre**, se descarta: no se toca más

---

## Semana 7 · 25 noviembre-1 diciembre — Pulido y permisos

**Hito:** cero crasheos conocidos. Empieza la memoria.

**Todos, cada uno en su bloque**
- [ ] Denegar **todos** los permisos y recorrer la app: nada casca
- [ ] Girar la pantalla en cada formulario
- [ ] Modo avión: todo lo local sigue funcionando
- [ ] Proceso matado por el sistema (en opciones de desarrollador: «No mantener actividades») y volver

**Memoria (reparto)**
- [ ] **A**: apartado 2 (Diseño de la aplicación) — pantallas, navegación, arquitectura
- [ ] **B**: apartado 3 (Base de datos) — modelo, relación muchos a muchos con atributo, `@Relation`, migraciones
- [ ] **C**: apartado 1 (Introducción)
- [ ] **D**: apartado 6 (Problemas encontrados) — empezar a recopilar de los Issues cerrados

---

## Semana 8 · 2-8 diciembre — Pruebas cruzadas

**Hito:** cada bloque probado por otra persona en otro móvil. Memoria apartados 4 y 5.

**Rotación de pruebas:** A prueba B · B prueba C · C prueba D · D prueba A. Cada bug va a un Issue con pasos para reproducirlo.

- [ ] **A**: apartado 5 (Desarrollo) — coordina y junta los párrafos de cada uno
- [ ] **Todos**: apartado 4 (División del trabajo) — cada uno su párrafo, con enlace a sus PR
- [ ] **Todos**: apartado 9 (Uso de la IA) — cada uno un párrafo concreto: qué pidió, qué aceptó, qué descartó, qué revisó a mano
- [ ] Capturas de cada pantalla en móvil y tablet para la memoria

> Los días 6 y 8 son festivos. Contad con cuatro días útiles, no siete.

---

## Semana 9 · 9-15 diciembre — Congelación

**Hito: `main` congelado el lunes 15.** A partir de ahí solo entran PR etiquetados `bug` con un crash reproducible.

- [ ] Bugs de las pruebas cruzadas cerrados
- [ ] **C**: apartado 7 (Puntos fuertes y débiles) — con los descartes justificados: API de tiendas, recorte, IA de prenda exacta
- [ ] **D**: apartado 8 (Conclusiones y vías futuras)
- [ ] **B**: apartado 6 cerrado con D
- [ ] **A**: lectura completa de la memoria, formato uniforme, portada con los cuatro nombres
- [ ] Limpieza del repo: sin código comentado, sin `TODO`, sin logs de depuración

---

## Semana 10 · 16-22 diciembre — Entrega

**Hito: entregado el 20 o el 21.** El 22 es margen, no fecha.

- [ ] APK firmado (release) generado y probado en un móvil limpio
- [ ] Memoria en PDF, revisada por los cuatro
- [ ] README final con las instrucciones de ejecución y el `google-services.json` explicado
- [ ] Vídeo de demostración si el enunciado lo pide
- [ ] Etiqueta `v1.0` en el repo con el commit entregado
- [ ] **Entregar**
- [ ] Reservar una tarde de enero para que cada uno explique su bloque a los otros tres (la entrevista es individual y sobre **todo** el código)

---

## Resumen de hitos

| Fecha | Hito | Si no se cumple |
|---|---|---|
| 20 oct | Esqueleto en `main` | Nadie empieza la semana 2 hasta que esté |
| 27 oct | Primer merge de cada bloque | Quien no ha fusionado, no abre tarea nueva |
| 10 nov | **Demo 1**: 10 pantallas navegan | Su dueño solo hace eso hasta que esté |
| 24 nov | **Demo 2**: flujo completo | Se recorta el monigote a v1 y se descarta el recorte del fondo |
| 1 dic | Cero crasheos conocidos | Se para la memoria y se arreglan |
| 15 dic | **Congelación** | — |
| 20-21 dic | **Entrega** | — |
