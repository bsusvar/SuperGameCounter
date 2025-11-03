package com.example.myfirstcompose

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myfirstcompose.ui.theme.MyFirstComposeTheme

class EndGameActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Retrieve the score, level and username from the intent
        val score = intent.getIntExtra(MainActivity.SCORE_KEY, 0)
        val level = intent.getIntExtra(MainActivity.LEVEL_KEY, 0)
        val username = intent.getStringExtra(MainActivity.USERNAME_KEY) ?: "Player"
        val reachedLevel10 = level >= 10

        setContent {
            MyFirstComposeTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { CenterAlignedTopAppBar(title = { Text(text = stringResource(id = R.string.end_game_title)) }) }
                ) { innerPadding ->

                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Spacer(modifier = Modifier.height(16.dp))

                        // Display the appropriate message based on the level reached
                        Text(
                            text = if (reachedLevel10) {
                                stringResource(id = R.string.congratulations_level_10)
                            } else {
                                stringResource(id = R.string.game_over_start_again)
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Display the score and level
                        Text(
                            text = stringResource(id = R.string.score_display, score),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = stringResource(id = R.string.level_display, level),
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            // Display the image
                            Image(
                                painter = painterResource(id = R.drawable.happy),
                                contentDescription = stringResource(id = R.string.game_image_description),
                                modifier = Modifier.size(80.dp)
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            // Display the button to send data
                            Button(onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(
                                        Intent.EXTRA_SUBJECT,
                                        getString(R.string.email_subject, username)
                                    )
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        getString(R.string.email_body, username, score, level)
                                    )
                                    type = "text/plain"
                                }

                                val shareIntent = Intent.createChooser(sendIntent, null)
                                startActivity(shareIntent)
                            }) {
                                Text(text = stringResource(id = R.string.send_data))
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Display the button to play again
                        Button(onClick = {
                            val intent = Intent(this@EndGameActivity, MainActivity::class.java)
                            intent.putExtra(MainActivity.USERNAME_KEY, username)
                            startActivity(intent)
                            finish()
                        }) {
                            Text(text = stringResource(id = R.string.play_again))
                        }

                    }
                }
            }
        }
    }
}

