package com.example.rockpaperscissorsgame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rockpaperscissorsgame.ui.theme.*
import kotlin.random.Random

enum class Choice(val emoji: String, val color: Color) {
    ROCK("🪨", RockColor),
    PAPER("📄", PaperColor),
    SCISSORS("✂️", ScissorsColor)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RockPaperScissorsGameTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RockPaperScissorsScreen()
                }
            }
        }
    }
}

@Composable
fun RockPaperScissorsScreen() {
    var playerChoice by remember { mutableStateOf<Choice?>(null) }
    var computerChoice by remember { mutableStateOf<Choice?>(null) }
    var resultText by remember { mutableStateOf("Choose your move!") }
    var playerScore by remember { mutableIntStateOf(0) }
    var computerScore by remember { mutableIntStateOf(0) }
    var lastResultColor by remember { mutableStateOf(Color.Gray) }

    fun playRound(choice: Choice) {
        playerChoice = choice
        val choices = Choice.entries.toTypedArray()
        computerChoice = choices[Random.nextInt(choices.size)]

        when {
            playerChoice == computerChoice -> {
                resultText = "It's a Draw! 🤝"
                lastResultColor = DrawColor
            }
            (playerChoice == Choice.ROCK && computerChoice == Choice.SCISSORS) ||
            (playerChoice == Choice.PAPER && computerChoice == Choice.ROCK) ||
            (playerChoice == Choice.SCISSORS && computerChoice == Choice.PAPER) -> {
                playerScore++
                resultText = "You Win! 🎉"
                lastResultColor = WinColor
            }
            else -> {
                computerScore++
                resultText = "Computer Wins! 🤖"
                lastResultColor = LoseColor
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .padding(24.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Title Section
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "ROCK PAPER SCISSORS",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Classic Game",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        // Score Card Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScoreColumn("PLAYER", playerScore, MaterialTheme.colorScheme.primary)
                VerticalDivider(modifier = Modifier.height(40.dp), thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                ScoreColumn("COMPUTER", computerScore, MaterialTheme.colorScheme.secondary)
            }
        }

        // Play Area Section
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedContent(
                    targetState = computerChoice,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                    },
                    label = "ComputerChoiceAnimation"
                ) { choice ->
                    if (choice != null) {
                        ChoiceDisplay(choice, "Computer")
                    } else {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("?", fontSize = 48.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = resultText,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = lastResultColor
                )
            }
        }

        // Control Area Section
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "TAP TO PLAY",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ChoiceButton(Choice.ROCK) { playRound(it) }
                ChoiceButton(Choice.PAPER) { playRound(it) }
                ChoiceButton(Choice.SCISSORS) { playRound(it) }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            TextButton(
                onClick = {
                    playerScore = 0
                    computerScore = 0
                    playerChoice = null
                    computerChoice = null
                    resultText = "Choose your move!"
                    lastResultColor = Color.Gray
                },
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("RESET SCORES", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun ScoreColumn(label: String, score: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
            color = color
        )
    }
}

@Composable
fun ChoiceDisplay(choice: Choice, owner: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(choice.color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = choice.emoji, fontSize = 64.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "$owner chose ${choice.name}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ChoiceButton(choice: Choice, onChoice: (Choice) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledTonalButton(
            onClick = { onChoice(choice) },
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = choice.color.copy(alpha = 0.15f),
                contentColor = choice.color
            ),
            modifier = Modifier.size(90.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(text = choice.emoji, fontSize = 40.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = choice.name,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = choice.color
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GamePreview() {
    RockPaperScissorsGameTheme {
        RockPaperScissorsScreen()
    }
}
