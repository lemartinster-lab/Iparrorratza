package com.lemartinster.iparrorratza.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val ColorSecundario = Color(0xFF9AA0A6)
val ColorAcento = Color(0xFFF5B700)

/** Acepta «-4.5», «-4,5» o «4.5»; devuelve null si no es un número. */
fun parsearGrados(texto: String): Double? =
    texto.trim().replace(',', '.').toDoubleOrNull()

/** Cifras de ancho fijo (tabulares) sin usar una fuente monoespaciada. */
@Composable
fun estiloCifras(): TextStyle = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")

/** Fila «etiqueta ............ valor». */
@Composable
fun Fila(etiqueta: String, valor: String, destacado: Boolean = false) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(etiqueta, Modifier.weight(1f))
        Text(
            valor,
            style = estiloCifras(),
            fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (destacado) 22.sp else 16.sp,
        )
    }
}

/** Recuadro amarillo de aviso. */
@Composable
fun Aviso(texto: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF4A3A00)),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
    ) {
        Text(texto, Modifier.padding(12.dp), color = Color(0xFFFFE08A))
    }
}

/** Campo numérico para grados (admite signo y coma decimal). */
@Composable
fun CampoGrados(
    valor: String,
    onValor: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValor,
        label = { Text(etiqueta) },
        singleLine = true,
        isError = valor.isNotBlank() && parsearGrados(valor) == null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
    )
}
