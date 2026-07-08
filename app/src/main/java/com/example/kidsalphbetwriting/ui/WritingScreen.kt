package com.ruqiazaitoon.kidsalphbetwriting.ui

import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.Rect
import android.graphics.Region
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruqiazaitoon.kidsalphbetwriting.R
import kotlin.math.hypot
import kotlin.math.min

private enum class AttemptFeedback {
    Success,
    TryAgain,
    ScribblePenalty
}

@Composable
fun WritingScreen(
    letter: String,
    onBack: () -> Unit,
    onPracticeComplete: () -> Unit,
    onFinish: () -> Unit,
    onNextLetter: () -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current
    val paths = remember(letter) { mutableStateListOf<Path>() }
    var currentPath by remember(letter) { mutableStateOf<Path?>(null) }
    var lastPoint by remember(letter) { mutableStateOf<Offset?>(null) }
    var lastScoredPoint by remember(letter) { mutableStateOf<Offset?>(null) }
    var boardSize by remember(letter) { mutableStateOf(IntSize.Zero) }
    val letterRegion = remember(letter, boardSize) {
        if (boardSize.width > 0 && boardSize.height > 0) {
            buildLetterHitRegion(letter, boardSize.width, boardSize.height)
        } else {
            null
        }
    }
    var totalInk by remember(letter) { mutableFloatStateOf(0f) }
    var outsideInk by remember(letter) { mutableFloatStateOf(0f) }
    var pointCount by remember(letter) { mutableIntStateOf(0) }
    var hasSuccessfulAttempt by remember(letter) { mutableStateOf(false) }
    var savedThisLetter by remember(letter) { mutableStateOf(false) }
    var feedback by remember(letter) { mutableStateOf<AttemptFeedback?>(null) }

    fun clearBoard() {
        paths.clear()
        currentPath = null
        lastPoint = null
        lastScoredPoint = null
        totalInk = 0f
        outsideInk = 0f
        pointCount = 0
        hasSuccessfulAttempt = false
        savedThisLetter = false
    }

    fun penalizeScribble() {
        paths.clear()
        currentPath = null
        lastPoint = null
        lastScoredPoint = null
        totalInk = 0f
        outsideInk = 0f
        pointCount = 0
        hasSuccessfulAttempt = false
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        feedback = AttemptFeedback.ScribblePenalty
    }

    fun checkAttempt() {
        val success = totalInk >= 720f && pointCount >= 20 && paths.isNotEmpty()
        hasSuccessfulAttempt = success
        feedback = if (success) AttemptFeedback.Success else AttemptFeedback.TryAgain
        if (success && !savedThisLetter) {
            onPracticeComplete()
            savedThisLetter = true
        }
    }

    PlayfulScreen {
        Column(modifier = Modifier.fillMaxSize()) {
            PlayfulHeader(
                title = "Trace Letter $letter",
                subtitle = if (hasSuccessfulAttempt) "Great job. Next letter is open." else "Follow the big shadow letter",
                leadingIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onLeadingClick = onBack,
                action = {
                    SecondaryFunButton(text = "Clear", onClick = ::clearBoard)
                }
            )

            ProgressStrip(
                progress = (totalInk / 1100f).coerceIn(0f, 1f),
                isComplete = hasSuccessfulAttempt
            )

            Card(
                modifier = Modifier
                    .padding(horizontal = 18.dp, vertical = 12.dp)
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Chalk),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFFFFFCF4)),
                    contentAlignment = Alignment.Center
                ) {
                    GuideLines()
                    GuideLetter(letter = letter)
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .onSizeChanged { boardSize = it }
                            .pointerInput(letter, letterRegion) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        hasSuccessfulAttempt = false
                                        feedback = null
                                        lastPoint = offset
                                        val isOnLetter = letterRegion?.contains(offset.x.toInt(), offset.y.toInt()) == true
                                        lastScoredPoint = if (isOnLetter) offset else null
                                        if (isOnLetter) pointCount += 1
                                        currentPath = Path().apply { moveTo(offset.x, offset.y) }
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val next = change.position
                                        val previousRaw = lastPoint
                                        val segmentDistance = if (previousRaw != null) {
                                            hypot(next.x - previousRaw.x, next.y - previousRaw.y)
                                        } else {
                                            0f
                                        }
                                        val isOnLetter = letterRegion?.contains(next.x.toInt(), next.y.toInt()) == true
                                        val previousScored = lastScoredPoint
                                        if (isOnLetter) {
                                            if (previousScored != null) {
                                                totalInk += hypot(next.x - previousScored.x, next.y - previousScored.y)
                                            }
                                            pointCount += 1
                                            lastScoredPoint = next
                                        } else {
                                            outsideInk += segmentDistance
                                            lastScoredPoint = null
                                        }
                                        if (outsideInk > 460f && outsideInk > totalInk * 0.48f) {
                                            penalizeScribble()
                                        } else {
                                            lastPoint = next
                                            currentPath?.lineTo(next.x, next.y)
                                            val path = currentPath
                                            currentPath = null
                                            currentPath = path
                                        }
                                    },
                                    onDragEnd = {
                                        currentPath?.let { paths.add(it) }
                                        currentPath = null
                                        lastPoint = null
                                        lastScoredPoint = null
                                    }
                                )
                            }
                    ) {
                        paths.forEach { path ->
                            drawPath(path, Coral, style = Stroke(width = 18f, cap = StrokeCap.Round))
                            drawPath(path, Sunshine, style = Stroke(width = 8f, cap = StrokeCap.Round))
                        }
                        currentPath?.let { path ->
                            drawPath(path, Coral, style = Stroke(width = 18f, cap = StrokeCap.Round))
                            drawPath(path, Sunshine, style = Stroke(width = 8f, cap = StrokeCap.Round))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryFunButton(
                    text = "Check",
                    onClick = ::checkAttempt,
                    enabled = totalInk > 0f,
                    modifier = Modifier.weight(1f)
                )
                PrimaryFunButton(
                    text = "Done",
                    onClick = onFinish,
                    enabled = hasSuccessfulAttempt,
                    modifier = Modifier.weight(1f),
                    color = Mint
                )
                PrimaryFunButton(
                    text = "Next",
                    onClick = onNextLetter,
                    enabled = hasSuccessfulAttempt,
                    modifier = Modifier.weight(1f),
                    color = Coral
                )
            }
        }
    }

    when (feedback) {
        AttemptFeedback.Success -> KidMessageDialog(
            title = "Super tracing!",
            message = "You made a strong letter $letter. The next letter is ready.",
            iconRes = R.drawable.ic_trophy_star,
            primaryText = "Keep writing",
            onPrimary = { feedback = null },
            secondaryText = "Next letter",
            onSecondary = {
                feedback = null
                onNextLetter()
            }
        )
        AttemptFeedback.TryAgain -> KidMessageDialog(
            title = "Almost there",
            message = "Trace more of the big letter before moving ahead.",
            iconRes = R.drawable.ic_try_again,
            primaryText = "Try again",
            onPrimary = { feedback = null }
        )
        AttemptFeedback.ScribblePenalty -> KidMessageDialog(
            title = "Careful tracing",
            message = "Too much drawing went outside the letter, so the board was cleared. Follow the big shadow shape.",
            iconRes = R.drawable.ic_try_again,
            primaryText = "Trace again",
            onPrimary = { feedback = null }
        )
        null -> Unit
    }
}

@Composable
private fun GuideLetter(letter: String) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val paint = createLetterPaint(size.width, size.height).apply {
            color = android.graphics.Color.argb(30, 38, 50, 56)
            style = Paint.Style.FILL
        }
        val path = buildCenteredLetterPath(letter, size.width, size.height, paint)
        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawPath(path, paint)
        }
    }
}

@Composable
private fun ProgressStrip(progress: Float, isComplete: Boolean) {
    Column(modifier = Modifier.padding(horizontal = 22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isComplete) Mint else Sunshine),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isComplete) "OK" else "GO",
                    fontWeight = FontWeight.Black,
                    color = Chalk,
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text = if (isComplete) "Letter unlocked" else "Draw enough of the letter to unlock Next",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(50)),
            color = if (isComplete) Mint else Coral,
            trackColor = Color(0xFFE9EEF7)
        )
    }
}

private fun buildLetterHitRegion(letter: String, width: Int, height: Int): Region {
    val paint = createLetterPaint(width.toFloat(), height.toFloat())
    val letterPath = buildCenteredLetterPath(letter, width.toFloat(), height.toFloat(), paint)
    val hitPath = AndroidPath()
    Paint(paint).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        strokeWidth = min(width, height) * 0.16f
    }.getFillPath(letterPath, hitPath)
    hitPath.addPath(letterPath)

    val clip = Region(0, 0, width, height)
    return Region().apply {
        setPath(hitPath, clip)
    }
}

private fun createLetterPaint(width: Float, height: Float): Paint {
    return Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.LEFT
        textSize = min(width * 0.95f, height * 0.72f)
    }
}

private fun buildCenteredLetterPath(letter: String, width: Float, height: Float, paint: Paint): AndroidPath {
    val bounds = Rect()
    paint.getTextBounds(letter, 0, letter.length, bounds)
    val x = (width - bounds.width()) / 2f - bounds.left
    val y = (height + bounds.height()) / 2f - bounds.bottom
    return AndroidPath().apply {
        paint.getTextPath(letter, 0, letter.length, x, y, this)
    }
}

@Composable
private fun GuideLines() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val lineColor = Sky.copy(alpha = 0.18f)
        val top = size.height * 0.24f
        val middle = size.height * 0.50f
        val bottom = size.height * 0.76f
        listOf(top, middle, bottom).forEach { y ->
            drawLine(
                color = lineColor,
                start = Offset(size.width * 0.08f, y),
                end = Offset(size.width * 0.92f, y),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }
    }
}
