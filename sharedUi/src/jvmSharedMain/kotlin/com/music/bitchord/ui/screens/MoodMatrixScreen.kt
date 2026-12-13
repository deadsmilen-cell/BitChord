package com.music.bitchord.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.music.bitchord.sharedui.resources.Res
import com.music.bitchord.sharedui.resources.mood_matrix_bottom_left
import com.music.bitchord.sharedui.resources.mood_matrix_bottom_right
import com.music.bitchord.sharedui.resources.mood_matrix_energy_0
import com.music.bitchord.sharedui.resources.mood_matrix_energy_1
import com.music.bitchord.sharedui.resources.mood_matrix_energy_2
import com.music.bitchord.sharedui.resources.mood_matrix_energy_3
import com.music.bitchord.sharedui.resources.mood_matrix_energy_4
import com.music.bitchord.sharedui.resources.mood_matrix_hint
import com.music.bitchord.sharedui.resources.mood_matrix_intro
import com.music.bitchord.sharedui.resources.mood_matrix_loading
import com.music.bitchord.sharedui.resources.mood_matrix_play
import com.music.bitchord.sharedui.resources.mood_matrix_top_left
import com.music.bitchord.sharedui.resources.mood_matrix_top_right
import com.music.bitchord.sharedui.resources.mood_matrix_valence_0
import com.music.bitchord.sharedui.resources.mood_matrix_valence_1
import com.music.bitchord.sharedui.resources.mood_matrix_valence_2
import com.music.bitchord.sharedui.resources.mood_matrix_valence_3
import com.music.bitchord.sharedui.resources.mood_matrix_valence_4
import com.music.bitchord.ui.components.PAGE_GUTTER
import com.music.bitchord.ui.haptics.Haptic
import com.music.bitchord.ui.haptics.rememberHaptics
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The grid is square; these are the values a point is rounded to for its label. */
private const val MATRIX_LEVELS = 5

/**
 * The mood matrix: two axes, one point.
 *
 * Across is how the listener feels — sad on the left, happy on the right —
 * and up is how much energy they want, from calm at the bottom to a full
 * room at the top. The point can be dragged anywhere between the 25 cells,
 * and [onPlay] receives it as two 0..1 values; the station is built for that
 * exact point rather than for the cell it happens to sit in.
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
    val valenceIndex = matrixLevel(valence)
    val energyIndex = matrixLevel(energy)
    val valenceLabel = stringResource(valenceLabelResource(valenceIndex))
    val energyLabel = stringResource(energyLabelResource(energyIndex))

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = PAGE_GUTTER),
    ) {
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.mood_matrix_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))

        CornerLabels(
            start = stringResource(Res.string.mood_matrix_top_left),
            end = stringResource(Res.string.mood_matrix_top_right),
        )
        Spacer(Modifier.height(8.dp))

        MoodMatrix(
            valence = valence,
            energy = energy,
            onMove = { v, e ->
                valence = v
                energy = e
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(8.dp))
        CornerLabels(
            start = stringResource(Res.string.mood_matrix_bottom_left),
            end = stringResource(Res.string.mood_matrix_bottom_right),
        )

        Spacer(Modifier.height(24.dp))
        Text(
            text = "$valenceLabel · $energyLabel",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(Res.string.mood_matrix_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(22.dp))
        Button(
            onClick = { onPlay(valence, energy) },
            enabled = !loading,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            if (loading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(stringResource(Res.string.mood_matrix_loading))
            } else {
                Text(
                    text = stringResource(Res.string.mood_matrix_play),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun CornerLabels(start: String, end: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = start,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = end,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MoodMatrix(
    valence: Float,
    energy: Float,
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    var lastCell by remember { mutableIntStateOf(-1) }

    fun moveTo(position: Offset, size: Size) {
        if (size.width <= 0f || size.height <= 0f) return
        val v = (position.x / size.width).coerceIn(0f, 1f)
        val e = (1f - position.y / size.height).coerceIn(0f, 1f)
        val cell = matrixLevel(v) + matrixLevel(e) * MATRIX_LEVELS
        if (cell != lastCell) {
            lastCell = cell
            haptics.play(Haptic.Tick)
        }
        onMove(v, e)
    }

    BoxWithConstraints(
        modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0xFF0D1018)),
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
            drawMoodMatrix(valence, energy)
        }
    }
}

private fun DrawScope.drawMoodMatrix(valence: Float, energy: Float) {
    val gap = 3.dp.toPx()
    val cell = (size.width - gap * (MATRIX_LEVELS + 1)) / MATRIX_LEVELS
    val radius = CornerRadius(cell * .18f)
    val selectedColumn = matrixLevel(valence)
    val selectedRow = MATRIX_LEVELS - 1 - matrixLevel(energy)

    for (row in 0 until MATRIX_LEVELS) {
        for (column in 0 until MATRIX_LEVELS) {
            val x = gap + column * (cell + gap)
            val y = gap + row * (cell + gap)
            val v = (column + .5f) / MATRIX_LEVELS
            val e = 1f - (row + .5f) / MATRIX_LEVELS
            val selected = column == selectedColumn && row == selectedRow
            drawRoundRect(
                color = matrixColor(v, e).copy(alpha = if (selected) 1f else .52f),
                topLeft = Offset(x, y),
                size = Size(cell, cell),
                cornerRadius = radius,
            )
            if (selected) {
                drawRoundRect(
                    color = Color.White.copy(alpha = .92f),
                    topLeft = Offset(x, y),
                    size = Size(cell, cell),
                    cornerRadius = radius,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }
    }

    val centre = Offset(valence * size.width, (1f - energy) * size.height)
    val glow = 36.dp.toPx()
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = .40f), Color.Transparent),
            center = centre,
            radius = glow,
        ),
        radius = glow,
        center = centre,
    )
    drawCircle(Color.White, radius = 10.dp.toPx(), center = centre)
    drawCircle(
        color = Color.Black.copy(alpha = .35f),
        radius = 10.dp.toPx(),
        center = centre,
        style = Stroke(width = 2.dp.toPx()),
    )
}

/**
 * The matrix's colour at a point: cool when calm, hot when energetic, and
 * from blue-violet to orange as the mood lifts. The four corners are mixed
 * bilinearly, so a cell never looks out of place beside its neighbours.
 */
private fun matrixColor(valence: Float, energy: Float): Color {
    val calm = lerp(Color(0xFF33447A), Color(0xFF2E6F66), valence)
    val lively = lerp(Color(0xFF74336E), Color(0xFFCF6E30), valence)
    return lerp(calm, lively, energy)
}

private fun matrixLevel(value: Float): Int =
    (value * MATRIX_LEVELS).toInt().coerceIn(0, MATRIX_LEVELS - 1)

private fun valenceLabelResource(index: Int): StringResource = when (index) {
    0 -> Res.string.mood_matrix_valence_0
    1 -> Res.string.mood_matrix_valence_1
    2 -> Res.string.mood_matrix_valence_2
    3 -> Res.string.mood_matrix_valence_3
    else -> Res.string.mood_matrix_valence_4
}

private fun energyLabelResource(index: Int): StringResource = when (index) {
    0 -> Res.string.mood_matrix_energy_0
    1 -> Res.string.mood_matrix_energy_1
    2 -> Res.string.mood_matrix_energy_2
    3 -> Res.string.mood_matrix_energy_3
    else -> Res.string.mood_matrix_energy_4
}
