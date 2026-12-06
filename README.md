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

## Fase 2 (prevista)

- Tablilla de desvíos editable (Δ según el rumbo).
- Modo marcación: apuntar con el móvil en vertical a un faro o punta y fijar la marcación de aguja, convertida a verdadera.
- Integración con Nabigatu para situarse en la carta.

## Compilar

Abre la carpeta en Android Studio y deja que sincronice Gradle (genera el wrapper si hace falta, o ejecuta `gradle wrapper`). Después:

```bash
./gradlew test             # pruebas unitarias (rumbos y filtro)
./gradlew installDebug     # instala en el móvil conectado por USB
```

Requisitos: JDK 17, minSdk 26 (Android 8.0).

## Estructura

```
app/src/main/java/com/lemartinster/iparrorratza/
├── MainActivity.kt          ciclo de vida, permiso de ubicación, dm automática
├── nav/Rumbos.kt            correcciones de rumbo (lógica pura, con pruebas)
├── nav/Declinacion.kt       dm con el WMM de Android
├── sensor/CompassSensor.kt  lectura del sensor y calibración
├── sensor/FiltroAngular.kt  filtro paso bajo para ángulos (con pruebas)
├── ui/CompassScreen.kt      pantalla principal
└── ui/RosaVientos.kt        rosa de los vientos dibujada con Canvas
```
