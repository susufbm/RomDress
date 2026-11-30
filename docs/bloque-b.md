# Bloque B · Conjuntos y probador — notas de diseño

Diseño de la semana 1 y decisiones de las semanas 2-6. Sirve de base para el apartado 3 de la memoria (Base de datos).

## Monigote en Compose Canvas

El monigote se dibuja con `Canvas` sobre un lienzo de proporción 1:2 (ancho:alto). Cada zona es un `Path` que se rellena con el color de la prenda que la ocupa (`Prenda.color`); las zonas vacías van en el color neutro del tema y todas llevan contorno, para que una prenda blanca se vea sobre fondo blanco.

- **Siluetas** (`ui/screens/probador/Silueta.kt`). No se dibujan a mano: cada `TipoSilueta` es una línea con cinco medidas relativas al ancho (radio de la cabeza, hombros, cintura, brazo y tobillo), y `geometria(size)` genera los cuatro `Path` para el tamaño real. Hay tres: clásica, esbelta y ancha.
- **Alturas comunes** (fracciones del alto): cabeza centrada en 0.075, hombros en 0.18, cintura en 0.50, tobillos en 0.88 y suelo en 0.955. Los brazos son parte de la zona del torso (las mangas).
- **Miniaturas**: `Path.getBounds()` da el rectángulo de cada zona, y la miniatura de la prenda se coloca a la derecha del monigote, a la altura del centro de su zona.
- **Una sola función de dibujo** (`DrawScope.dibujarMonigote`) para la pantalla y para la imagen que se comparte, así las dos salen iguales.
- La silueta se elige de momento en el propio probador y se guarda en `SavedStateHandle`. Cuando el bloque C añada «Silueta» a Ajustes, se leerá de `AjustesRepository`.

## Compartir el monigote

`CompartirMonigote` dibuja el monigote en un `ImageBitmap` de 1080 × 1350 con `CanvasDrawScope` (nombre del conjunto, monigote, muestra de color y nombre de cada prenda), lo guarda como PNG en `cache/compartir/` y devuelve una `Uri` de `FileProvider`. La pantalla lanza un `ACTION_SEND` con `FLAG_GRANT_READ_URI_PERMISSION`, así que no hace falta ningún permiso de almacenamiento.

El `FileProvider` (`${applicationId}.fileprovider`, rutas en `res/xml/file_paths.xml`) es único para toda la app: si otro bloque necesita compartir otra carpeta, añade su línea en `file_paths.xml`.

## Modelo de datos (versión 2 de la BD)

```
prendas (A)            conjunto_prenda (B)                 conjuntos (B)
───────────            ─────────────────────               ─────────────
id  PK  ◄──────────── prenda_id  FK  CASCADE               id  PK
...                    conjunto_id FK CASCADE ──────────►  uuid  UNIQUE
                       zona  (CABEZA|TORSO|PIERNAS|PIES)   nombre
                       PK (conjunto_id, zona)              favorito
                                                           fecha_alta, fecha_modif
```

- **Muchos a muchos con atributo.** Una prenda puede estar en muchos conjuntos y un conjunto tiene varias prendas. El atributo propio de la relación es la `zona`.
- **Clave primaria (conjunto_id, zona).** Garantiza que un conjunto tiene como mucho una prenda por zona. Cambiar la prenda de una zona es un `@Upsert` sobre esa clave.
- **`onDelete = CASCADE`** en las dos claves ajenas. Al borrar una prenda desaparece de todos sus conjuntos; al borrar un conjunto se van sus filas de la tabla cruzada. Las prendas no se tocan.
- `uuid` y `fecha_modif` siguen el mismo criterio que `Prenda`, para la sincronización con Firestore del bloque C.

## Consultas con `@Relation`

- **`ConjuntoConZonas`** (conjunto → prendas con su zona). Con `@Junction` se perdería la columna `zona`, así que la relación apunta a la propia tabla cruzada (`entity = ConjuntoPrendaEntity`). Cada fila trae anidada su prenda (`ConjuntoPrendaConPrenda`). La usan la lista, el detalle y el probador.
- **`PrendaConConjuntos`** (prenda → conjuntos). Aquí la zona no hace falta, así que basta con `@Relation` + `@Junction`. `ConjuntoRepository.conjuntosConPrenda(prendaId)` la expone para quien la necesite.

Los métodos del DAO que devuelven estas clases llevan `@Transaction`, porque Room hace una consulta por cada `@Relation`.

## Migración 1 → 2

`MIGRATION_1_2` (`data/local/ConjuntoMigraciones.kt`) crea `conjuntos` y `conjunto_prenda` con sus índices sin tocar `prendas`. Hay que registrarla en `DatabaseModule` con `.addMigrations(MIGRATION_1_2)` cuando se quite `fallbackToDestructiveMigration`.
