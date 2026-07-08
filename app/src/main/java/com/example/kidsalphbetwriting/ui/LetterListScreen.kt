package com.ruqiazaitoon.kidsalphbetwriting.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LetterListScreen(
    unlockedLetterIndex: Int,
    onLetterSelected: (String) -> Unit,
    onHistoryClick: () -> Unit
) {
    val letters = ('A'..'Z').map { it.toString() }
    val nextLetter = ('A' + unlockedLetterIndex).toString()

    PlayfulScreen {
        Column(modifier = Modifier.fillMaxSize()) {
            PlayfulHeader(
                title = "Alphabet Studio",
                subtitle = "Next stop: letter $nextLetter",
                action = {
                    FunkyHistoryButton(onClick = onHistoryClick)
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuTile(
                    title = "Start",
                    subtitle = "Letter $nextLetter",
                    color = Coral,
                    modifier = Modifier.weight(1f),
                    onClick = { onLetterSelected(nextLetter) }
                )
                MenuTile(
                    title = "Practice",
                    subtitle = "A to Z",
                    color = Sky,
                    modifier = Modifier.weight(1f),
                    onClick = { onLetterSelected(nextLetter) }
                )
                MenuTile(
                    title = "Review",
                    subtitle = "Past tries",
                    color = Mint,
                    modifier = Modifier.weight(1f),
                    onClick = onHistoryClick
                )
            }

            Text(
                text = "Letter garden",
                modifier = Modifier.padding(start = 22.dp, top = 20.dp, bottom = 8.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Ink
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 78.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(letters) { index, letter ->
                    val unlocked = index <= unlockedLetterIndex
                    LetterCard(
                        letter = letter,
                        index = index,
                        unlocked = unlocked,
                        onClick = { if (unlocked) onLetterSelected(letter) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FunkyHistoryButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(86.dp)
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .width(76.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0x334D96FF))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(21.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xEFFFFFFF),
                            Color(0xDDE6F3FF),
                            Color(0xEE7BB7FF)
                        )
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
                    .fillMaxWidth(0.72f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.62f))
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(Sunshine.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("*", color = Chalk, fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text("History", color = Color(0xFF16335A), fontSize = 12.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun MenuTile(
    title: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(96.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Chalk.copy(alpha = 0.35f))
            )
            Column {
                Text(title, color = Chalk, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, color = Chalk.copy(alpha = 0.88f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun LetterCard(letter: String, index: Int, unlocked: Boolean, onClick: () -> Unit) {
    val colors = listOf(Sunshine, Coral, Sky, Mint, Grape)
    val color = if (unlocked) colors[index % colors.size] else Color(0xFFD6DCE7)

    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(enabled = unlocked, onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.dp, if (unlocked) Chalk else Color(0xFFAEB8C7)),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = if (unlocked) 5.dp else 1.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = letter,
                color = if (unlocked) Chalk else Color(0xFF7A8494),
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (unlocked) "trace" else "locked",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp),
                color = if (unlocked) Chalk.copy(alpha = 0.78f) else Color(0xFF7A8494),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
