# Bloque C · Cuenta y ajustes — notas de diseño

Decisiones de las semanas 2-3 del bloque C. Sirve de base para los apartados de la memoria sobre arquitectura y seguridad.

## Flujo de pantallas

```
Splash ──(hay sesión)──► Armario
   └──(no hay sesión)──► Login ──► Registro
                           │          │
                           └──────────┴──► Armario
Armario ──⚙──► Ajustes ──(cerrar sesión)──► Login
```

- **Splash** lee `usuarioActual` y navega una sola vez (`LaunchedEffect`). Sale de la pila con `popUpTo<Splash> { inclusive = true }`: «atrás» no vuelve a él.
- Al **entrar** (login o registro) se quitan Login y Registro de la pila; «atrás» desde el armario cierra la app.
- Al **cerrar sesión** se vacía toda la pila (`popUpTo(navController.graph.id)`): no se puede volver al armario con «atrás».

## `AuthRepository`: una interfaz, dos implementaciones

```kotlin
interface AuthRepository {
    val usuarioActual: Flow<Usuario?>
    suspend fun login(email: String, password: String): Result<Usuario>
    suspend fun registro(email: String, password: String): Result<Usuario>
    suspend fun logout()
    suspend fun recuperarPassword(email: String): Result<Unit>
}
```

- Las pantallas solo conocen la interfaz. Hilt elige la implementación en `AuthRepositoryModule` (`@Binds`): pasar de la local a Firebase es cambiar una línea.
- Los fallos se devuelven como `AuthError` (`CorreoYaRegistrado`, `CredencialesIncorrectas`, `SinConexion`, `Desconocido`). La versión de Firebase traducirá sus excepciones a estas mismas clases, así la UI no cambia.

## Implementación local (`AuthRepositoryLocal`)

- Las cuentas se guardan en un DataStore propio (`cuenta_local`) como JSON (`kotlinx.serialization`).
- **La contraseña nunca se guarda en claro**: hash **PBKDF2-HMAC-SHA256**, 120 000 iteraciones, sal aleatoria de 16 bytes por usuario (`SecureRandom`). El cálculo va en `Dispatchers.Default` para no bloquear la UI.
- La comparación del hash usa `MessageDigest.isEqual` (tiempo constante).
- **Mismo error** si el correo no existe o la contraseña es incorrecta, y **mismo mensaje** al pedir recuperar la contraseña exista o no la cuenta: no se revela qué correos están registrados.

## Validación

`ValidacionCuenta` (sin dependencias de Android, se puede probar con tests unitarios):
- correo con formato válido;
- contraseña nueva de **6 caracteres como mínimo** (lo acordado en el plan semanal; coincide con el mínimo por defecto de Firebase). Endurecer la política está en discusión en el equipo.

En el login solo se comprueba que la contraseña no esté vacía: la regla de longitud es para cuentas nuevas.

## Ajustes

- DataStore separado (`ajustes`): tema (sistema/claro/oscuro) y moneda (€, $, £). Son del dispositivo y se conservan al cerrar sesión.
- Un valor guardado desconocido (p. ej. un enum renombrado) vuelve al valor por defecto en lugar de cerrar la app.
- El tema se aplica en `MainActivity` a toda la app, incluidos los iconos de la barra de estado (`enableEdgeToEdge` con `SystemBarStyle` según el tema de la app, no el del sistema).
- La moneda ya se guarda; falta que el detalle de prenda y las estadísticas la usen al mostrar precios (bloques A y D).

## Pendiente

1. `AuthRepositoryFirebase` y traducción de errores de Firebase a `AuthError`.
2. Sincronización con Firestore (gana el `fecha_modif` más reciente; Room es la verdad local).
3. Barra inferior en móvil y `NavigationRail` en tablet (`WindowSizeClass`). Sustituye el icono ⚙ provisional del armario.