package com.savsir.kronoxpressive.ui

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.Morph
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.savsir.kronoxpressive.R
import com.savsir.kronoxpressive.StopwatchState
import com.savsir.kronoxpressive.StopwatchViewModel
import com.savsir.kronoxpressive.ui.theme.KronoxpressiveTheme
import kotlin.math.roundToInt

@Composable
fun StopwatchScreen(viewModel: StopwatchViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StopwatchContent(
        state = state,
        onToggle = viewModel::toggle,
        onReset = viewModel::reset,
    )
}

@Composable
private fun StopwatchContent(
    state: StopwatchState,
    onToggle: () -> Unit,
    onReset: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(16.dp),
        ) {
            val landscape = maxWidth > maxHeight
            val heroHeight = maxHeight / 2
            Column(modifier = Modifier.fillMaxSize()) {
                if (landscape) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Time stays centred; reset rises from the bottom edge of the column.
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clipToBounds(),
                        ) {
                            TimeDisplay(
                                state = state,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.Center),
                            )
                            ResetButton(
                                visible = state.canReset,
                                onClick = onReset,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter),
                            )
                        }
                        StartPauseButton(
                            running = state.running,
                            onClick = onToggle,
                            modifier = Modifier
                                .weight(1.2f)
                                .fillMaxHeight(),
                        )
                    }
                } else {
                    // Top half: the time is fixed in the middle; reset sits right on top of the
                    // hero and rises up out of its edge (clipped, so it never covers the hero).
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clipToBounds(),
                    ) {
                        TimeDisplay(
                            state = state,
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.Center),
                        )
                        ResetButton(
                            visible = state.canReset,
                            onClick = onReset,
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter),
                            bottomSpacing = 16.dp,
                        )
                    }
                    // Bottom half: the hero is held to exactly half the screen.
                    StartPauseButton(
                        running = state.running,
                        onClick = onToggle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(heroHeight),
                    )
                }
            }
        }
    }
}

/** Big elapsed time; updates once per frame while running, and not at all while paused or hidden. */
@Composable
private fun TimeDisplay(state: StopwatchState, modifier: Modifier = Modifier) {
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(state.running) {
        now = SystemClock.elapsedRealtime()
        while (state.running) {
            withFrameMillis { now = SystemClock.elapsedRealtime() }
        }
    }
    val elapsed = state.elapsedAt(now)

    val color by animateColorAsState(
        targetValue = if (state.running || elapsed == 0L) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "timeColor",
    )

    val text = remember(elapsed / 10) { formatElapsed(elapsed) }
    Text(
        text = text,
        modifier = modifier,
        color = color,
        maxLines = 1,
        textAlign = TextAlign.Center,
        // Tabular figures keep the digits from jittering sideways as they change.
        style = MaterialTheme.typography.displayLargeEmphasized.copy(
            fontFeatureSettings = "tnum",
            letterSpacing = (-1).sp,
        ),
        autoSize = TextAutoSize.StepBased(minFontSize = 40.sp, maxFontSize = 112.sp),
    )
}

/** `MM:SS` (or `H:MM:SS` after an hour) with smaller hundredths. */
private fun formatElapsed(ms: Long) = buildAnnotatedString {
    val hours = ms / 3_600_000
    val minutes = (ms / 60_000) % 60
    val seconds = (ms / 1_000) % 60
    val hundredths = (ms / 10) % 100
    if (hours > 0) append("$hours:")
    append(minutes.toString().padStart(2, '0'))
    append(':')
    append(seconds.toString().padStart(2, '0'))
    withStyle(SpanStyle(fontSize = 0.5.em)) {
        append('.')
        append(hundredths.toString().padStart(2, '0'))
    }
}

/**
 * The screen's single hero: a big rounded rectangle filling the bottom of the screen.
 * Its corners morph with state (soft while paused, tighter while running) and squish on
 * press; inside, a circle morphs into a slowly turning 9-sided cookie while running.
 */
@Composable
private fun StartPauseButton(running: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    val colors = MaterialTheme.colorScheme

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val corner by animateDpAsState(
        targetValue = when {
            pressed -> 24.dp
            running -> 40.dp
            else -> 64.dp
        },
        animationSpec = motion.fastSpatialSpec(),
        label = "corner",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = motion.fastSpatialSpec(),
        label = "pressScale",
    )
    val container by animateColorAsState(
        targetValue = if (running) colors.tertiary else colors.primary,
        animationSpec = motion.defaultEffectsSpec(),
        label = "container",
    )
    val content by animateColorAsState(
        targetValue = if (running) colors.onTertiary else colors.onPrimary,
        animationSpec = motion.defaultEffectsSpec(),
        label = "content",
    )

    val label = stringResource(if (running) R.string.action_pause else R.string.action_start)

    BoxWithConstraints(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                shape = RoundedCornerShape(corner)
                clip = true
            }
            .drawBehind { drawRect(container) }
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = content),
                role = Role.Button,
                onClick = {
                    haptics.performHapticFeedback(
                        if (running) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn
                    )
                    onClick()
                },
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        val blobSize = min(min(maxWidth, maxHeight) * 0.5f, 220.dp)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            MorphingBlob(running = running, size = blobSize, color = content.copy(alpha = 0.16f)) {
                AnimatedContent(
                    targetState = running,
                    transitionSpec = {
                        (scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()))
                            .togetherWith(scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()))
                    },
                    label = "icon",
                ) { isRunning ->
                    Icon(
                        painter = painterResource(if (isRunning) R.drawable.ic_pause else R.drawable.ic_play),
                        contentDescription = null,
                        tint = content,
                        modifier = Modifier.size(blobSize * 0.45f),
                    )
                }
            }
            AnimatedContent(
                targetState = label,
                transitionSpec = {
                    (slideInVertically(motion.defaultSpatialSpec()) { it } + fadeIn(motion.defaultEffectsSpec()))
                        .togetherWith(slideOutVertically(motion.defaultSpatialSpec()) { -it } + fadeOut(motion.fastEffectsSpec()))
                },
                label = "label",
            ) { text ->
                Text(
                    text = text,
                    color = content,
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                )
            }
        }
    }
}

/** Circle while paused that morphs into a slowly turning 9-sided cookie while running. */
@Composable
private fun MorphingBlob(
    running: Boolean,
    size: Dp,
    color: Color,
    content: @Composable () -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    val morph = remember { Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided) }
    val morphProgress by animateFloatAsState(
        targetValue = if (running) 1f else 0f,
        animationSpec = motion.slowSpatialSpec(),
        label = "morph",
    )

    // Turns while running and stays where it is when paused, so it never snaps back.
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(running) {
        while (running) {
            rotation.animateTo(
                targetValue = rotation.value + 360f,
                animationSpec = tween(durationMillis = 20_000, easing = LinearEasing),
            )
            rotation.snapTo(rotation.value % 360f)
        }
    }

    val matrix = remember { Matrix() }
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        // The shape is drawn in its own layer so only it rotates, not the icon.
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer { rotationZ = rotation.value }
                .drawBehind {
                    // MaterialShapes are normalised to a 1×1 box; stretch to the blob's size.
                    val path = morph.toPath(morphProgress)
                    matrix.reset()
                    matrix.scale(this.size.width, this.size.height)
                    path.transform(matrix)
                    drawPath(path, color)
                }
        )
        content()
    }
}

/**
 * Full-width, medium-size red (error-role) button with a choreographed entrance:
 *
 * 1. a small red circle springs up out of the hero's top edge,
 * 2. it stretches sideways from the centre into a pill that reaches both screen edges,
 * 3. once there is room, the label fades in and the restart icon spins back into place.
 *
 * Leaving plays the same steps in reverse: the label goes first, the pill folds back into a
 * circle, and the circle sinks out of sight. All spatial motion uses the theme's expressive
 * springs; its corners also squish on press through the expressive button shapes.
 */
@Composable
private fun ResetButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bottomSpacing: Dp = 0.dp,
) {
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    val colors = MaterialTheme.colorScheme
    val height = ButtonDefaults.MediumContainerHeight
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(motion.fastEffectsSpec()),
        exit = fadeOut(tween(durationMillis = 150, delayMillis = 200)),
    ) {
        val shown = { state: EnterExitState -> if (state == EnterExitState.Visible) 1f else 0f }
        val entering = { segment: Transition.Segment<EnterExitState> ->
            segment.targetState == EnterExitState.Visible
        }

        // 0 = hidden below the edge, 1 = in place. Small, scaled-down circle while rising.
        val rise by transition.animateFloat(
            transitionSpec = {
                if (entering(this)) motion.defaultSpatialSpec<Float>()
                else tween(durationMillis = 220, delayMillis = 160)
            },
            label = "rise",
        ) { shown(it) }
        // 0 = circle, 1 = edge-to-edge pill.
        val stretch by transition.animateFloat(
            transitionSpec = {
                if (entering(this)) motion.slowSpatialSpec<Float>() else motion.fastSpatialSpec()
            },
            label = "stretch",
        ) { shown(it) }
        val contentAlpha by transition.animateFloat(
            transitionSpec = {
                if (entering(this)) tween(durationMillis = 220, delayMillis = 140)
                else tween(durationMillis = 90)
            },
            label = "contentAlpha",
        ) { shown(it) }
        // Spins counter-clockwise into place, like a rewind.
        val iconTurn by transition.animateFloat(
            transitionSpec = {
                if (entering(this)) motion.slowSpatialSpec<Float>() else motion.fastSpatialSpec()
            },
            label = "iconTurn",
        ) { if (it == EnterExitState.Visible) 0f else 240f }

        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                onClick()
            },
            shapes = ButtonDefaults.shapesFor(height),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.error,
                contentColor = colors.onError,
            ),
            modifier = Modifier
                .padding(bottom = bottomSpacing)
                .graphicsLayer {
                    val travel = size.height + bottomSpacing.toPx()
                    translationY = (1f - rise) * travel
                    val s = 0.6f + 0.4f * rise
                    scaleX = s
                    scaleY = s
                }
                .layout { measurable, constraints ->
                    // Width grows from a circle (as wide as it is tall) to the full row,
                    // always centred. Springs may overshoot, so keep it inside the row.
                    val full = constraints.maxWidth
                    val circle = height.roundToPx().coerceAtMost(full)
                    val t = stretch.coerceIn(0f, 1f)
                    val w = (circle + (full - circle) * t).roundToInt()
                    val placeable = measurable.measure(
                        constraints.copy(minWidth = w, maxWidth = w)
                    )
                    layout(full, placeable.height) {
                        placeable.place((full - w) / 2, 0)
                    }
                }
                .heightIn(min = height),
            contentPadding = PaddingValues(0.dp),
        ) {
            // Laid out at its natural width and centred; the button's shape clips whatever
            // does not fit yet while the pill is still stretching.
            Row(
                modifier = Modifier
                    .wrapContentWidth(unbounded = true)
                    .padding(ButtonDefaults.contentPaddingFor(height))
                    .graphicsLayer { alpha = contentAlpha },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_restart),
                    contentDescription = null,
                    modifier = Modifier
                        .size(ButtonDefaults.iconSizeFor(height))
                        .graphicsLayer { rotationZ = iconTurn },
                )
                Spacer(Modifier.width(ButtonDefaults.iconSpacingFor(height)))
                Text(
                    text = stringResource(R.string.action_reset),
                    style = ButtonDefaults.textStyleFor(height),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StopwatchPausedPreview() {
    KronoxpressiveTheme(dynamicColor = false) {
        StopwatchContent(
            state = StopwatchState(running = false, accumulatedMs = 83_470L),
            onToggle = {},
            onReset = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 380)
@Composable
private fun StopwatchLandscapePreview() {
    KronoxpressiveTheme(dynamicColor = false) {
        StopwatchContent(
            state = StopwatchState(running = false, accumulatedMs = 4_000_120L),
            onToggle = {},
            onReset = {},
        )
    }
}
