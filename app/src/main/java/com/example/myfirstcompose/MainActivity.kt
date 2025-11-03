package com.example.myfirstcompose

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfirstcompose.ui.theme.MyFirstComposeTheme
import kotlin.random.Random

class MainActivity : ComponentActivity() {

    companion object {
        const val SCORE_KEY = "score"
        const val LEVEL_KEY = "level"
        const val USERNAME_KEY = "USER_NAME"
    }

    private var score: Int = 10
    private var level: Int = 1
    private var username: String = ""


    // Lambda function to go to EndGameActivity, passing the username, score and level
    private val goToEndGameActivity: () -> Unit = {
        val intent = Intent(this@MainActivity, EndGameActivity::class.java)
        intent.putExtra(USERNAME_KEY, username)
        intent.putExtra(SCORE_KEY, score)
        intent.putExtra(LEVEL_KEY, level)
        startActivity(intent)
        finish()
    }

    // Lambda function to increment the score and level
    private val incrementScoreAndLevel: (Int) -> Map<String, Int> = {
        score += if (level > 0) {
            Random.nextInt(1, level + 1)
        } else {
            1
        }
        level = score / 10
        mapOf(SCORE_KEY to score, LEVEL_KEY to level)
    }

    // Lambda function to decrease the score and level
    private val decreaseScoreAndLevel: (Int) -> Map<String, Int> = {
        score -= if (level > 0) {
            (level * 2)
        } else {
            1
        }
        level = score / 10
        mapOf(SCORE_KEY to score, LEVEL_KEY to level)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        username = intent.getStringExtra(USERNAME_KEY) ?: "Player"

        enableEdgeToEdge()

        savedInstanceState?.let { instance ->
            score = instance.getInt(SCORE_KEY, 0)
            level = instance.getInt(LEVEL_KEY, 0)
        }

        setContent {
            MyFirstComposeTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = stringResource(id = R.string.super_game_counter),
                                )
                            }
                        )
                    }) { innerPadding ->
                    GameStateDisplay(
                        username,
                        score,
                        level,
                        Modifier.padding(innerPadding),
                        incrementScoreAndLevel,
                        decreaseScoreAndLevel,
                        goToEndGameActivity
                    )
                }
            }
        }
    }

    // Save the score and level when the activity is destroyed
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SCORE_KEY, score)
        outState.putInt(LEVEL_KEY, level)
    }
}

// Main composable function
@Composable
fun GameStateDisplay(
    name: String,
    initScore: Int,
    initLevel: Int,
    modifier: Modifier = Modifier,
    incrementScoreAndLevel: (Int) -> Map<String, Int>,
    decreaseScoreAndLevel: (Int) -> Map<String, Int>,
    onEndGameButtonClick: () -> Unit
) {

    var score by remember { mutableIntStateOf(initScore) }
    var level by remember { mutableIntStateOf(initLevel) }
    val context = LocalContext.current

    // Set the background color based on the level
    val backgroundColor = when (level) {
        in 0..2 -> colorResource(id = R.color.level_low)
        in 3..6 -> colorResource(id = R.color.level_medium)
        else -> colorResource(id = R.color.level_high)
    }

    // Main column
    Column(
        modifier = modifier
            .fillMaxSize()
    ) {

        // First row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.Center

        ) {
            Greeting(name)
        }

        // Second row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(intrinsicSize = IntrinsicSize.Min)
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // First column of row 2
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(backgroundColor)
                    .padding(8.dp),
            ) {
                // Display the score and level
                ShowVariables(stringResource(id = R.string.score), score)
                Spacer(Modifier.height(8.dp))
                ShowVariables(stringResource(id = R.string.level), level)
            }

            // Second column of row 2
            Column(
                modifier = Modifier
                    .weight(2f)
                    .fillMaxHeight()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                // Buttons to increase and decrease the score
                StandardButton(label = stringResource(id = R.string.increase_score), onClick = {
                    val result = incrementScoreAndLevel(1)
                    score = result[MainActivity.SCORE_KEY]!!
                    level = result[MainActivity.LEVEL_KEY]!!

                    // Display a toast message cheering the user when they reach level 5
                    if (level == 5) {
                        Toast.makeText(
                            context,
                            R.string.cheering,
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    // End the game if the level is 10 or higher
                    if (level >= 10) {
                        onEndGameButtonClick()
                    }
                })
                // Button to decrease the score
                StandardButton(label = stringResource(id = R.string.decrease_score), onClick = {
                    val result = decreaseScoreAndLevel(1)
                    score = result[MainActivity.SCORE_KEY]!!
                    level = result[MainActivity.LEVEL_KEY]!!

                    // End the game if the level is 10 or higher
                    if (level >= 10) {
                        onEndGameButtonClick()
                    }
                })
            }
        }

        // Third row
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center
        ) {
            // Button that ends the game directly
            StandardButton(stringResource(id = R.string.end_game), onClick = {
                onEndGameButtonClick()
            })
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(id = R.string.hello_user, name),
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyFirstComposeTheme {
        Greeting("Android")
    }
}

@Composable
fun ShowVariables(
    name: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Text(
        text = stringResource(id = R.string.variable_display, name, value),
        modifier = modifier
    )
}

@Composable
fun StandardButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick
    ) {
        Text(
            text = label,
            modifier = modifier
        )
    }
}
