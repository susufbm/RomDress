# Experimento: probador con IA («Verme con este conjunto»)

**Fuera de la entrega.** Vive en la rama `experimento/probador-ia` y no se fusiona en `main` antes del 22 de diciembre. Es el ejemplo de «vía futura» del apartado 8 de la memoria: una pieza nueva detrás de la misma pantalla, sin tocar la UI existente.

## Qué hace

Desde el Probador, con un conjunto elegido, el botón «Verme con este conjunto (IA)» abre una pantalla que pide a Gemini (`gemini-3.1-flash-image`, Nano Banana 2) una fotografía realista de la persona vestida con las prendas del conjunto:

- **Entrada:** la foto de cuerpo entero del usuario (Ajustes → «Mi foto») y las fotos de las prendas del conjunto (las que no tienen foto se describen en el texto por nombre, categoría y color).
- **Salida:** un JPEG en `filesDir/ia/conjunto_<id>.jpg`, que se muestra y se puede compartir con el mismo `FileProvider` que el monigote.

## Cómo probarlo

1. Clave de API de Gemini: https://aistudio.google.com/apikey (gratis con límites). Añadir en `local.properties` (no se sube al repo):
   ```
   GEMINI_API_KEY=AIza...
   ```
2. Sync y ▶. Sin clave, la app compila y la pantalla avisa de que falta.
3. Ajustes → «Mi foto» → cámara o galería (de frente, cuerpo entero, buena luz).
4. Prendas con foto → conjunto → Probador → «Verme con este conjunto (IA)» → Generar. Tarda 5-20 s.

## Dónde está el código

| Fichero | Qué es |
|---|---|
| `data/ia/GeminiImagenes.kt` | Cliente REST mínimo de `generateContent` (HttpURLConnection + kotlinx.serialization). Clave en `BuildConfig.GEMINI_API_KEY` |
| `data/ia/ProbadorIaRepository.kt` | Construye el prompt, reduce las imágenes, llama al modelo y guarda el resultado |
| `ui/screens/probador/ProbadorIaScreen.kt` + `ViewModel` | Pantalla: foto del usuario, generar, resultado, compartir |
| `data/preferences/AjustesRepository.kt` | `fotoUsuario` en DataStore |
| `ui/screens/ajustes/AjustesScreen.kt` | Sección «Mi foto» reutilizando `FotoPrenda` |

## Por qué no entra en la entrega

- **Red y clave:** necesita internet y una clave de API en el APK (o un backend). La app de la entrega funciona sin red.
- **Privacidad:** envía una foto de cuerpo entero a un servicio externo; en una app real exige consentimiento explícito.
- **No determinismo:** el modelo puede inventar una prenda o cambiar un detalle; no hay garantía de fidelidad.
- **Coste y latencia:** 5-20 s por imagen y pago por uso.

## Mejoras posibles

- Pedir el consentimiento la primera vez y permitir borrar la foto.
- Mostrar las fotos de las prendas y la del usuario en la pantalla antes de generar.
- Cachear por hash del conjunto (si no cambia, no volver a generar).
- Pasar a Firebase AI Logic (`firebase-ai`) para no llevar la clave en el APK, ya que la app usa Firebase.
