package com.ruqiazaitoon.kidsalphbetwriting.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ruqiazaitoon.kidsalphbetwriting.R

@Composable
fun PlayfulScreen(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Paper, BubbleBlue, Color(0xFFFFF8E5))
                )
            )
    ) {
        ConfettiPattern()
        content()
    }
}

@Composable
fun PlayfulHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    onLeadingClick: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (leadingIcon != null && onLeadingClick != null) {
            IconButton(
                onClick = onLeadingClick,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Chalk)
            ) {
                Icon(leadingIcon, contentDescription = null, tint = Ink)
            }
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_pencil_star),
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = Color.Unspecified
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Ink
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Grape
            )
        }

        action?.invoke()
    }
}

@Composable
fun PrimaryFunButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = Sky
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Chalk,
            disabledContainerColor = Color(0xFFD7DDE8),
            disabledContentColor = Color(0xFF7C8798)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        Text(text = text, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun SecondaryFunButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, Sky),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Sky)
    ) {
        Text(text = text, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun KidMessageDialog(
    title: String,
    message: String,
    iconRes: Int,
    primaryText: String,
    onPrimary: () -> Unit,
    secondaryText: String? = null,
    onSecondary: (() -> Unit)? = null
) {
    Dialog(onDismissRequest = onPrimary) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Chalk),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(74.dp),
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Ink,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = message,
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF526070),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                PrimaryFunButton(
                    text = primaryText,
                    onClick = onPrimary,
                    modifier = Modifier.fillMaxWidth(),
                    color = Coral
                )
                if (secondaryText != null && onSecondary != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    SecondaryFunButton(
                        text = secondaryText,
                        onClick = onSecondary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfettiPattern() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val marks = listOf(
            Triple(0.12f, 0.10f, Sunshine),
            Triple(0.84f, 0.13f, Coral),
            Triple(0.18f, 0.44f, Mint),
            Triple(0.78f, 0.52f, Sky),
            Triple(0.30f, 0.86f, Grape),
            Triple(0.90f, 0.82f, Sunshine)
        )
        marks.forEachIndexed { index, (x, y, color) ->
            drawLine(
                color = color.copy(alpha = 0.35f),
                start = androidx.compose.ui.geometry.Offset(size.width * x, size.height * y),
                end = androidx.compose.ui.geometry.Offset(size.width * x + 28f, size.height * y + if (index % 2 == 0) 18f else -18f),
                strokeWidth = 10f,
                cap = StrokeCap.Round
            )
        }
    }
}
