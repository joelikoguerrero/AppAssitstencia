# Dilo — app d'assistència a la parla

App Android de comunicación aumentativa (CAA) para personas con dificultades de habla. La persona construye una frase tocando pictogramas (emoji + palabra) en estilo telegráfico, con palabras clave ("quiero ir casa"), y el móvil la dice en voz alta.

Proyecto 1 de DAM2 (Android + Interfícies), Institut de Palamós, curso 2026-27.

## Qué hace

- **Tablero de pictogramas** por categorías: social, personas, acciones, sentir, cuerpo, comida, cosas, lugares, tiempo y preguntas (~150 palabras, todas con emoji y color propio).
- **Siguiente palabra**: la pestaña ✨ propone las palabras que suelen ir después de lo que ya hay en la frase (modelo n-gram entrenado con frases de ejemplo).
- **Hablar**: lee la frase con la voz del sistema (TextToSpeech, es-ES), un poco más despacio de lo normal.
- **Editar la frase**: tocar una palabra la quita; botones Atrás y Borrar (con opción de recuperar).
- **Escribir una palabra** que no está en el tablero.
- **Historial** (icono del reloj): las frases dichas se guardan en el móvil, agrupadas por día con la hora. Tocar una frase la vuelve a cargar y el altavoz la dice directamente. Se pueden quitar una a una o borrar todo.
- Avisos claros si no hay voz instalada o si la frase está vacía.

## Decisiones de diseño

- Botones grandes (fichas de 96 dp, botón Hablar a todo el ancho) para quien tiene poca precisión.
- Sin palabras de relleno (artículos, preposiciones…): menos toques para decir lo mismo.
- Colores por categoría + barra de acento para encontrar rápido la palabra; buen contraste y modo oscuro.
- Una pantalla principal y una de historial: navegación simple y predecible, el botón atrás del móvil siempre vuelve al tablero.
- Todo funciona sin internet y sin cuentas.

## Tecnología

- Kotlin + Jetpack Compose (Material 3), arquitectura MVVM (`ViewModel` + estado inmutable).
- `TextToSpeech` de Android para la voz.
- Vocabulario y frases de ejemplo en `app/src/main/assets` (`vocabulario.txt`, `corpus.txt`), editables sin tocar código.
- Historial guardado en un fichero de texto en el almacenamiento interno de la app.
- minSdk 26, targetSdk 37.

## Estructura

```
app/src/main/java/com/joel/dilo/
├── data/         lectura de ficheros de assets
├── vocabulary/   categorías y palabras del tablero
├── suggestion/   modelo n-gram y motor de sugerencias
├── text/         utilidades de texto
├── history/      historial de frases (guardar / cargar)
├── speech/       voz (TextToSpeech)
└── ui/
    ├── writer/   pantalla principal: frase, tablero, botones
    ├── history/  pantalla del historial
    └── theme/    colores, tipografía y tema
```

## Cómo ejecutarla

1. Abrir la carpeta con Android Studio y esperar al Gradle sync.
2. Ejecutar en un emulador o móvil con Android 8.0 o superior.
3. Si no habla, instalar una voz en español en *Ajustes › Accesibilidad › Texto a voz*.

Tests unitarios: `./gradlew testDebugUnitTest`
