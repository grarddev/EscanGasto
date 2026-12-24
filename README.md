<img src="docs/portada.svg" width="100%" alt="EscanGasto, lector de tickets para Android">

# EscanGasto

App nativa de Android para registrar gastos con la foto de un ticket. Reconoce el texto en el teléfono, saca comercio, fecha y total, y te deja corregirlos antes de guardar.

## Qué hace

- **Escanear:** toma la foto con la cámara o elige una de la galería.
- **Confirmar:** revisa comercio, fecha, hora, monto y categoría. El gasto no se registra hasta que lo apruebas.
- **Registrar a mano:** gastos e ingresos sin ticket, con categorías de gasto que tú creas.
- **Periodos de pago:** marcas qué ingreso abre un periodo y ese periodo dura hasta el siguiente pago marcado. El inicio, el historial y las estadísticas se filtran por periodo, y el inicio muestra el balance entre ingresos y gastos.
- **Historial:** busca por comercio o categoría.
- **Estadísticas:** gasto por categoría y avance contra tus ingresos.
- **Preferencias:** tu nombre y modo oscuro.

## Cómo lee un ticket

1. CameraX toma la foto.
2. ML Kit reconoce el texto dentro del teléfono.
3. [`OcrParser.kt`](app/src/main/java/com/example/escangasto/utils/OcrParser.kt) busca tres datos:
   - **Comercio:** la primera línea que parece un nombre.
   - **Fecha:** formatos como `24/10/2023`, `24-10-23` o `2023-10-24`.
   - **Total:** el monto junto a la palabra «total». Si no aparece, el que acompaña a otras como «neto» o «pago»; si tampoco, el más alto. Entiende miles con coma, como `1,250.00`.
4. La persona confirma o corrige.

## Tecnologías

| Parte | Con qué |
| --- | --- |
| Interfaz | Kotlin, Jetpack Compose, Material 3 |
| Cámara y texto | CameraX, ML Kit Text Recognition |
| Datos | Room, con migraciones entre versiones |
| Arquitectura | MVVM con repositorio, Flow y StateFlow |

```text
app/src/main/java/com/example/escangasto
├── data    entidades, consultas y repositorio
├── ui      pantallas, tema y ViewModel
└── utils   lector de tickets y periodos de pago
```

## Cómo correrla

Ábrela en Android Studio y ejecuta el módulo `app` en un teléfono con Android 7.0 o posterior. No necesita claves ni servidor: los datos se guardan en el teléfono.

Las pruebas del lector de tickets y de los periodos corren sin teléfono:

```bash
./gradlew testDebugUnitTest
```
