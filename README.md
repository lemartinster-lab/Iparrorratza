# Iparrorratza

Brújula náutica para Android (Kotlin + Jetpack Compose). *Iparrorratza* es «brújula» en euskera: la aguja (*orratza*) que señala el norte (*ipar*).

## Fase 1

- **Rumbo de aguja (Ra)** con el sensor de vector de rotación de Android (fusión de magnetómetro, acelerómetro y giroscopio), suavizado con un filtro circular que no se vuelve loco al cruzar el norte.
- **Aviso de calibración** cuando Android informa de baja precisión del magnetómetro (gesto del «8»).
- **Declinación magnética (dm)** calculada con el World Magnetic Model (WMM) incluido en Android (`GeomagneticField`), a partir de la ubicación aproximada y la fecha. Si no hay posición, se puede introducir a mano.
- **Desvío (Δ)** introducido a mano.
- **Corrección total y rumbo verdadero**: Ct = dm + Δ, Rv = Ra + Ct.
- Rosa de los vientos con línea de fe fija, tema oscuro.

Convenio de signos: Este positivo, Oeste negativo (como en los exámenes PER / Patrón de Yate).

> El rumbo que da el móvil es el de **su** aguja: el Δ que introduzcas es el desvío del móvil en el sitio del barco donde lo uses. A bordo, el móvil se desvía cerca de motores, altavoces y metal; es un apoyo, no sustituye a la aguja de bitácora.

## Fase 2

Tres pestañas: **Brújula · Demoras · Tablilla**.

- **Tablilla de desvíos** cada 15° (24 casillas), editable y guardada en el móvil. Entre casillas se interpola (también al pasar por el norte). En la brújula se elige si Δ sale de la tablilla o se pone a mano.
- **Demoras con la cámara**: móvil en vertical, se apunta con la cruz al faro o la marca y se pulsa «Fijar demora». La app da Zv = Za + dm + Δ, usando el Δ del **rumbo del barco** (no el de la dirección del faro), y la marcación M = Zv − Rv (Er/Br). Las demoras quedan en una lista con su hora, para situarse por dos o tres demoras.
- **Desvío por enfilación**: con una enfilación de Zv conocida por la carta, Ct = Zv − Za y Δ = Ct − dm. Un botón guarda ese Δ en la casilla de la tablilla del rumbo que lleva el barco.

Vocabulario: **demora** (Z) es el ángulo desde el norte; **marcación** (M), desde la proa.

## Enlace con Nabigatu

En la pestaña Demoras se marcan dos demoras de la lista y «Situarme en Nabigatu» abre [Nabigatu](https://nabigatu.vercel.app/) en «Situación por demoras» con las dos demoras verdaderas ya puestas:

`https://nabigatu.vercel.app/?origen=iparrorratza&dv1=…&dv2=…&t=…&rv=…#situacion`

`dv1` es la más antigua, `t` los segundos entre ambas y `rv` el rumbo verdadero del barco en la 1.ª. Con 2 minutos o menos, Nabigatu usa «2 demoras»; con más, «No simultáneas». Los faros se eligen allí en «Mis faros». El enlace se construye en `nav/EnlaceNabigatu.kt`.

## Compilar

Abre la carpeta en Android Studio y deja que sincronice Gradle (genera el wrapper si hace falta, o ejecuta `gradle wrapper`). Después:

```bash
./gradlew test             # pruebas unitarias
./gradlew installDebug     # instala en el móvil conectado por USB
```

Requisitos: JDK 17, minSdk 26 (Android 8.0).

> No compiles en un disco exFAT (como el T9): macOS crea archivos ocultos `._*` que rompen la compilación. Usa el disco interno.

## Estructura

```
app/src/main/java/com/lemartinster/iparrorratza/
├── MainActivity.kt              ciclo de vida, ubicación, dm automática, guardado
├── data/TablillaRepositorio.kt  tablilla guardada en el móvil
├── nav/Rumbos.kt                correcciones de rumbo (lógica pura, con pruebas)
├── nav/TablillaDesvios.kt       tablilla, interpolación, Rv → Ra (con pruebas)
├── nav/Demoras.kt               demoras, marcaciones, enfilación (con pruebas)
├── nav/Declinacion.kt           dm con el WMM de Android
├── sensor/CompassSensor.kt      lectura del sensor y calibración
├── sensor/Orientacion.kt        rumbo del canto y demora de la cámara (con pruebas)
├── sensor/FiltroAngular.kt      filtro paso bajo para ángulos (con pruebas)
└── ui/                          pestañas, brújula, demoras, tablilla, cámara
```
