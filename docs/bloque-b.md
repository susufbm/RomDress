# Bloque B · Conjuntos y probador — notas de diseño

Diseño de la semana 1 y decisiones de las semanas 2-4. Sirve de base para el apartado 3 de la memoria (Base de datos).

## Monigote: zonas en coordenadas relativas

Lienzo de proporción 1:2 (ancho:alto). La silueta del probador v1 es `res/drawable/silueta_monigote.xml` (100 × 200). Las zonas, en fracciones del lienzo, están en `ui/screens/probador/SiluetaMonigote.kt`:

| Zona | left | top | right | bottom |
|---|---|---|---|---|
| Cabeza | 0.36 | 0.00 | 0.64 | 0.15 |
| Torso | 0.17 | 0.17 | 0.83 | 0.50 |
| Piernas | 0.28 | 0.50 | 0.72 | 0.88 |
| Pies | 0.26 | 0.88 | 0.74 | 0.97 |

Para pintar, se multiplica cada valor por el ancho o el alto reales. El probador v1 (Box + `offset`) y el Canvas de la semana 5 usan la misma tabla.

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
