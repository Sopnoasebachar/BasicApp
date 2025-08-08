package com.example.demoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                EnhancedMoodTracker()
            }
        }
    }
}

data class Mood(val emoji: String, val description: String, val color: Color)

@Composable
fun EnhancedMoodTracker() {
    val moods = listOf(
        Mood("😄", "Happy", Color(0xFFFFE082)),
        Mood("😐", "Neutral", Color(0xFFB0BEC5)),
        Mood("😢", "Sad", Color(0xFF90CAF9)),
        Mood("😠", "Angry", Color(0xFFEF9A9A)),
        Mood("😴", "Tired", Color(0xFFCE93D8))
    )

    var selectedMood by remember { mutableStateOf<Mood?>(null) }
    var note by remember { mutableStateOf(TextFieldValue("")) }
    val moodEntries = remember { mutableStateListOf<Pair<Mood, String>>() }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Select your mood", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            moods.forEach { mood ->
                Text(
                    text = mood.emoji,
                    modifier = Modifier
                        .size(70.dp)
                        .background(
                            if (mood == selectedMood) mood.color else Color.Transparent,
                            shape = MaterialTheme.shapes.medium
                        )
                        .clickable { selectedMood = mood }
                        .padding(8.dp),
                    style = MaterialTheme.typography.displayMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedMood != null) {
            Text("Write a note (optional):", style = MaterialTheme.typography.titleMedium)
            TextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("How do you feel?") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                selectedMood?.let {
                    moodEntries.add(it to note.text)
                    note = TextFieldValue("")
                    selectedMood = null
                }
            },
            enabled = selectedMood != null,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Add Mood")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Mood Entries", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(8.dp))

        if (moodEntries.isEmpty()) {
            Text("No entries yet", style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyColumn {
                items(moodEntries) { entry ->
                    val (mood, noteText) = entry
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .background(mood.color.copy(alpha = 0.3f), shape = MaterialTheme.shapes.small)
                            .padding(12.dp)
                    ) {
                        Text(mood.emoji, style = MaterialTheme.typography.displaySmall)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(mood.description, style = MaterialTheme.typography.titleMedium)
                            if (noteText.isNotBlank()) {
                                Text(noteText, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Mood Stats
        Text("Mood Stats", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(8.dp))

        val counts = moods.associateWith { mood ->
            moodEntries.count { it.first == mood }
        }

        counts.forEach { (mood, count) ->
            Text("${mood.emoji} ${mood.description}: $count", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
