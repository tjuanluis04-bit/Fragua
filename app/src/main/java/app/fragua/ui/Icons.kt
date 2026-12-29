package app.fragua.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.core.graphics.drawable.toBitmap
import app.fragua.R

data class HabitIcon(val key: String, @DrawableRes val res: Int, val label: String)

/** Iconos propios (vectores en res/drawable), sin librerías de iconos. */
object HabitIcons {
    val all: List<HabitIcon> = listOf(
        HabitIcon("flame", R.drawable.ic_flame, "Llama"),
        HabitIcon("book", R.drawable.ic_h_book, "Libro"),
        HabitIcon("dumbbell", R.drawable.ic_h_dumbbell, "Pesas"),
        HabitIcon("lotus", R.drawable.ic_h_lotus, "Loto"),
        HabitIcon("drop", R.drawable.ic_h_drop, "Agua"),
        HabitIcon("moon", R.drawable.ic_moon, "Luna"),
        HabitIcon("pen", R.drawable.ic_h_pen, "Pluma"),
        HabitIcon("code", R.drawable.ic_h_code, "Código"),
        HabitIcon("music", R.drawable.ic_h_music, "Música"),
        HabitIcon("globe", R.drawable.ic_h_globe, "Mundo"),
        HabitIcon("spark", R.drawable.ic_spark, "Chispa"),
    )

    fun res(key: String): Int = all.firstOrNull { it.key == key }?.res ?: R.drawable.ic_flame
}

/** Icono real de la app instalada; si ya no existe, un recuadro con el icono genérico. */
@Composable
fun AppIcon(packageName: String, size: Dp, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val bitmap = remember(packageName) {
        try {
            ctx.packageManager.getApplicationIcon(packageName).toBitmap(96, 96).asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }
    val shape = RoundedCornerShape(size * 0.24f)
    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = null, modifier = modifier.size(size).clip(shape))
    } else {
        Box(
            modifier.size(size).clip(shape).background(MaterialTheme.colorScheme.outlineVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_apps),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(size * 0.62f),
            )
        }
    }
}
