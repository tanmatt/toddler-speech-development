package com.example.toddlerspeechdevelopment

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.toddlerspeechdevelopment.viewmodel.StoryViewModel
import com.example.toddlerspeechdevelopment.viewmodel.StoryViewModelFactory
import com.example.toddlerspeechdevelopment.data.UserPreferencesRepository

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val userPreferencesRepository = remember { UserPreferencesRepository(context) }
    val viewModel: StoryViewModel = viewModel(factory = StoryViewModelFactory(userPreferencesRepository))
    
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (uiState.isAgeSet) {
            StoryGeneratorScreen(viewModel)
        } else {
            AgeInputScreen(viewModel)
        }
    }
}

@Composable
fun AgeInputScreen(viewModel: StoryViewModel) {
    var ageInput by remember { mutableStateOf("") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Welcome! Please enter your child's age:")
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = ageInput,
            onValueChange = { ageInput = it },
            label = { Text("Age") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { viewModel.saveAge(ageInput) }) {
            Text("Save Age")
        }
    }
}

@Composable
fun StoryGeneratorScreen(viewModel: StoryViewModel) {
    var promptInput by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Enter a story prompt:")
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = promptInput,
            onValueChange = { promptInput = it },
            label = { Text("Story Prompt") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { viewModel.generateStory(promptInput) }) {
            Text("Generate Story")
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else if (uiState.storyText.isNotEmpty()) {
            Text("Story:", style = MaterialTheme.typography.titleMedium)
            Text(uiState.storyText)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row {
                Button(onClick = { viewModel.playAudio(isMarathi = false) }) {
                    Text("Play English Audio")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { viewModel.playAudio(isMarathi = true) }) {
                    Text("Play Marathi Audio")
                }
            }
        }
    }
}
