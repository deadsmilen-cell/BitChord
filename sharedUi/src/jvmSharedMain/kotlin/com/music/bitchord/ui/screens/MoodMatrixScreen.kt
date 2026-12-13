package com.music.bitchord.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.music.bitchord.sharedui.resources.Res
import com.music.bitchord.sharedui.resources.mood_chip_favorite
import com.music.bitchord.sharedui.resources.mood_chip_foreign
import com.music.bitchord.sharedui.resources.mood_chip_instrumental
import com.music.bitchord.sharedui.resources.mood_chip_rare
import com.music.bitchord.sharedui.resources.mood_chip_russian
import com.music.bitchord.sharedui.resources.mood_corner_calm
import com.music.bitchord.sharedui.resources.mood_corner_energetic
import com.music.bitchord.sharedui.resources.mood_corner_happy
import com.music.bitchord.sharedui.resources.mood_corner_sad
import com.music.bitchord.sharedui.resources.mood_matrix_energy_0
import com.music.bitchord.sharedui.resources.mood_matrix_energy_1
import com.music.bitchord.sharedui.resources.mood_matrix_energy_2
import com.music.bitchord.sharedui.resources.mood_matrix_energy_3
import com.music.bitchord.sharedui.resources.mood_matrix_energy_4
import com.music.bitchord.sharedui.resources.mood_matrix_loading
import com.music.bitchord.sharedui.resources.mood_matrix_play
import com.music.bitchord.sharedui.resources.mood_matrix_valence_0
import com.music.bitchord.sharedui.resources.mood_matrix_valence_1
import com.music.bitchord.sharedui.resources.mood_matrix_valence_2
import com.music.bitchord.sharedui.resources.mood_matrix_valence_3
import com.music.bitchord.sharedui.resources.mood_matrix_valence_4
import com.music.bitchord.sharedui.resources.mood_wave_title
import com.music.bitchord.ui.components.PAGE_GUTTER
import com.music.bitchord.ui.haptics.Haptic
import com.music.bitchord.ui.haptics.rememberHaptics

/** Точек в стороне сетки: как на референсе, плотно, но не сливаясь. */
private const val DOTS = 11

/**
 * «Настройка волны»: одна точка на плоскости настроение × энергия и
 * фильтры под ней.
 *
 * Точка следует за пальцем свободно, а тактильный отклик даёт переход
 * между ячейками сетки: дёргать матрицу вслепую неприятно.
 */
@Composable
fun MoodMatrixScreen(
    loading: Boolean,
    onPlay: (valence: Float, energy: Float) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    var valence by rememberSaveable { mutableFloatStateOf(.5f) }
    var energy by rememberSaveable { mutableFloatStateOf(.5f) }
    var favorite by rememberSaveable { mutableStateOf(false) }
    var rare by rememberSaveable { mutableStateOf(false) }
    var russian by rememberSaveable { mutableStateOf(false) }
    var foreign by rememberSaveable { mutableStateOf(false) }
    var instrumental by rememberSaveable { mutableStateOf(false) }
    var moodLock by rememberSaveable { mutableStateOf(false) }
    var surprise by rememberSaveable { mutableStateOf(false) }

    val energyLabel = stringResource(energyLabelResource(matrixLevel(energy)))
    val valenceLabel = stringResource(valenceLabelResource(matrixLevel(valence)))
    val filters =
        buildList {
            if (favorite) add(stringResource(Res.string.mood_chip_favorite))
            if (rare) add(stringResource(Res.string.mood_chip_rare))
            if (russian) add(stringResource(Res.string.mood_chip_russian))
            if (foreign) add(stringResource(Res.string.mood_chip_foreign))
            if (instrumental) add(stringResource(Res.string.mood_chip_instrumental))
        }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = PAGE_GUTTER),
    ) {
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.mood_wave_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))

        MoodMatrix(
            valence = valence,
            energy = energy,
            onMove = { v, e ->
                valence = v
                energy = e
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(12.dp))
        Text(
            text = listOf("${energyLabel.lowercaseFirst()} и ${valenceLabel.lowercaseFirst()}")
                .plus(filters)
                .plus(moodTags(valence, energy).joinToString(", "))
                .joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            WaveChip(
                selected = favorite,
                onClick = { favorite = !favorite },
                label = stringResource(Res.string.mood_chip_favorite),
                icon = Icons.Rounded.Favorite,
                tint = Color(0xFFFF7AA2),
                modifier = Modifier.weight(1f),
            )
            RoundChip(selected = moodLock, onClick = { moodLock = !moodLock }, icon = Icons.Rounded.Mood, tint = Color(0xFFB8A1FF))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundChip(selected = surprise, onClick = { surprise = !surprise }, icon = Icons.Rounded.Casino, tint = Color(0xFFFFD166))
            WaveChip(
                selected = rare,
                onClick = { rare = !rare },
                label = stringResource(Res.string.mood_chip_rare),
                icon = Icons.Rounded.AutoAwesome,
                tint = Color(0xFF7BD88F),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            WaveChip(
                selected = russian,
                onClick = { russian = !russian },
                label = stringResource(Res.string.mood_chip_russian),
                modifier = Modifier.weight(1f),
            )
            WaveChip(
                selected = foreign,
                onClick = { foreign = !foreign },
                label = stringResource(Res.string.mood_chip_foreign),
                modifier = Modifier.weight(1f),
            )
            WaveChip(
                selected = instrumental,
                onClick = { instrumental = !instrumental },
                label = stringResource(Res.string.mood_chip_instrumental),
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(24.dp))
        PlayWaveButton(loading = loading, onClick = { onPlay(valence, energy) })
        Spacer(Modifier.height(28.dp))
    }
}

/** Слова-теги для подписи: те же, что потом читает подбор. */
private fun moodTags(valence: Float, energy: Float): List<String> {
    val tags = mutableListOf<String>()
    if (energy >= .5f) tags += "upbeat" else tags += "chill"
    if (valence >= .5f) tags += "feel good" else tags += "melancholy"
    if (energy > .75f) tags += "dance"
    if (valence < .25f) tags += "sad"
    if (energy < .25f) tags += "ambient"
    return tags
}

private fun String.lowercaseFirst(): String = replaceFirstChar { it.lowercaseChar() }

@Composable
private fun PlayWaveButton(loading: Boolean, onClick: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .clickable(enabled = !loading, onClick = onClick),
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(10.dp))
            Text(stringResource(Res.string.mood_matrix_loading))
        } else {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(8.dp))
            Text(
                text = stringResource(Res.string.mood_matrix_play),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun WaveChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color? = null,
) {
    val shape = CircleShape
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = .22f) else chipSurface)
            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = .06f), shape)
            .clickable(onClick = onClick),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = tint ?: MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun RoundChip(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    tint: Color,
) {
    val shape = CircleShape
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(52.dp)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = .22f) else chipSurface)
            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = .06f), shape)
            .clickable(onClick = onClick),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

private val chipSurface = Color(0xFF17181E)

@Composable
private fun MoodMatrix(
    valence: Float,
    energy: Float,
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    var lastCell by remember { mutableIntStateOf(-1) }
    // Кругляшок стоит строго на узле сетки: позиция квантуется до точки,
    // а между точками едет пружиной, без «свободного» плавания.
    val snapV by animateFloatAsState(
        targetValue = (valence * (DOTS - 1)).roundToInt() / (DOTS - 1f),
        animationSpec = spring(dampingRatio = .8f, stiffness = 500f),
        label = "thumbV",
    )
    val snapE by animateFloatAsState(
        targetValue = (energy * (DOTS - 1)).roundToInt() / (DOTS - 1f),
        animationSpec = spring(dampingRatio = .8f, stiffness = 500f),
        label = "thumbE",
    )

    fun moveTo(position: Offset, size: Size) {
        if (size.width <= 0f || size.height <= 0f) return
        val v = (position.x / size.width).coerceIn(0f, 1f)
        val e = (1f - position.y / size.height).coerceIn(0f, 1f)
        val cell = (v * (DOTS - 1)).toInt() + (e * (DOTS - 1)).toInt() * DOTS
        if (cell != lastCell) {
            lastCell = cell
            haptics.play(Haptic.Tick)
        }
        onMove(v, e)
    }

    BoxWithConstraints(
        modifier
            .aspectRatio(.92f)
            .clip(RoundedCornerShape(28.dp)),
    ) {
        val canvasSize = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())

        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(canvasSize) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        moveTo(down.position, canvasSize)
                        var event: PointerEvent
                        do {
                            event = awaitPointerEvent()
                            event.changes.forEach { change ->
                                if (change.pressed) {
                                    moveTo(change.position, canvasSize)
                                    change.consume()
                                }
                            }
                        } while (event.changes.any { it.pressed })
                    }
                },
        ) {
            val w = size.width
            val h = size.height
            drawRect(Color(0xFF15161C))
            cornerGlow(Offset(0f, 0f), Color(0xFFC25468), w * .95f)
            cornerGlow(Offset(w, 0f), Color(0xFF3D8F84), w * .95f)
            cornerGlow(Offset(0f, h), Color(0xFF6A4E9E), w * .95f)
            cornerGlow(Offset(w, h), Color(0xFF357562), w * .95f)

            val insetX = 20.dp.toPx()
            val insetY = 34.dp.toPx()
            // Тот же узел, что и точка сетки: thumb живёт на пересечении.
            val thumb = Offset(insetX + snapV * (w - insetX * 2), insetY + (1f - snapE) * (h - insetY * 2))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = .18f), Color.Transparent),
                    center = thumb,
                    radius = w * .45f,
                ),
                radius = w * .45f,
                center = thumb,
            )

            val stepX = (w - insetX * 2) / (DOTS - 1)
            val stepY = (h - insetY * 2) / (DOTS - 1)
            for (row in 0 until DOTS) {
                for (col in 0 until DOTS) {
                    drawCircle(
                        color = Color.White.copy(alpha = .22f),
                        radius = 1.6.dp.toPx(),
                        center = Offset(insetX + col * stepX, insetY + row * stepY),
                    )
                }
            }

            drawCircle(Color.Black.copy(alpha = .30f), radius = 24.dp.toPx(), center = thumb + Offset(0f, 4.dp.toPx()))
            drawCircle(Color(0xFFF4F4F6), radius = 21.dp.toPx(), center = thumb)
        }

        Text(
            text = stringResource(Res.string.mood_corner_energetic),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = .85f),
            modifier = Modifier.align(Alignment.TopStart).padding(14.dp),
        )
        Text(
            text = stringResource(Res.string.mood_corner_happy),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = .85f),
            modifier = Modifier.align(Alignment.TopEnd).padding(14.dp),
        )
        Text(
            text = stringResource(Res.string.mood_corner_sad),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = .85f),
            modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
        )
        Text(
            text = stringResource(Res.string.mood_corner_calm),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = .85f),
            modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.cornerGlow(
    center: Offset,
    color: Color,
    radius: Float,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = .50f), Color.Transparent),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

private const val MATRIX_LEVELS = 5

private fun matrixLevel(value: Float): Int = (value.coerceIn(0f, 1f) * (MATRIX_LEVELS - 1)).toInt().coerceIn(0, MATRIX_LEVELS - 1)

private fun valenceLabelResource(index: Int) = when (index) {
    0 -> Res.string.mood_matrix_valence_0
    1 -> Res.string.mood_matrix_valence_1
    2 -> Res.string.mood_matrix_valence_2
    3 -> Res.string.mood_matrix_valence_3
    else -> Res.string.mood_matrix_valence_4
}

private fun energyLabelResource(index: Int) = when (index) {
    0 -> Res.string.mood_matrix_energy_0
    1 -> Res.string.mood_matrix_energy_1
    2 -> Res.string.mood_matrix_energy_2
    3 -> Res.string.mood_matrix_energy_3
    else -> Res.string.mood_matrix_energy_4
}
