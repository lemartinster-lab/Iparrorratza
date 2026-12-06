package com.lemartinster.iparrorratza.ui

import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

private val ColorReticula = Color(0xFFF5B700)

/**
 * Vista previa de la cámara trasera con una cruz de puntería en el centro.
 * La cruz marca la dirección del eje de la cámara, que es la que mide el sensor.
 */
@Composable
fun VisorCamara(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val proveedorFuturo = remember { ProcessCameraProvider.getInstance(context) }

    DisposableEffect(lifecycleOwner) {
        onDispose {
            if (proveedorFuturo.isDone) runCatching { proveedorFuturo.get().unbindAll() }
        }
    }

    Box(modifier) {
        AndroidView(
            factory = { ctx ->
                val vista = PreviewView(ctx).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
                proveedorFuturo.addListener({
                    runCatching {
                        val proveedor = proveedorFuturo.get()
                        val preview = Preview.Builder().build()
                        preview.setSurfaceProvider(vista.surfaceProvider)
                        proveedor.unbindAll()
                        proveedor.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview)
                    }
                }, ContextCompat.getMainExecutor(ctx))
                vista
            },
            modifier = Modifier.fillMaxSize(),
        )
        Reticula(Modifier.fillMaxSize())
    }
}

@Composable
private fun Reticula(modifier: Modifier) {
    Canvas(modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val largo = size.minDimension * 0.18f
        val hueco = size.minDimension * 0.03f
        // Cuatro brazos con un hueco central para no tapar el objeto.
        drawLine(ColorReticula, Offset(c.x - largo, c.y), Offset(c.x - hueco, c.y), strokeWidth = 3f)
        drawLine(ColorReticula, Offset(c.x + hueco, c.y), Offset(c.x + largo, c.y), strokeWidth = 3f)
        drawLine(ColorReticula, Offset(c.x, c.y - largo), Offset(c.x, c.y - hueco), strokeWidth = 3f)
        drawLine(ColorReticula, Offset(c.x, c.y + hueco), Offset(c.x, c.y + largo), strokeWidth = 3f)
        drawCircle(ColorReticula, radius = largo * 0.55f, center = c, style = Stroke(width = 2f))
    }
}
