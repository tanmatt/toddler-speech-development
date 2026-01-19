package com.example.toddlerspeechdevelopment.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.toddlerspeechdevelopment.BuildConfig
import com.example.toddlerspeechdevelopment.data.UserPreferencesRepository
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoryUiState(
    val isAgeSet: Boolean = false,
    val isLoading: Boolean = false,
    val storyText: String = "",
    val marathiStoryText: String = "",
    val error: String? = null
)

class StoryViewModel(private val userPreferencesRepository: UserPreferencesRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(StoryUiState())
    val uiState: StateFlow<StoryUiState> = _uiState.asStateFlow()

    private var childAge: Int? = null

    init {
        viewModelScope.launch {
            userPreferencesRepository.childAge.collect { age ->
                childAge = age
                if (age != null) {
                    _uiState.update { it.copy(isAgeSet = true) }
                }
            }
        }
    }

    fun saveAge(ageInput: String) {
        val age = ageInput.toIntOrNull()
        if (age != null) {
            viewModelScope.launch {
                userPreferencesRepository.saveChildAge(age)
            }
        }
    }

    fun generateStory(prompt: String) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        
        viewModelScope.launch {
            try {
                val generativeModel = GenerativeModel(
                    modelName = "gemini-pro",
                    apiKey = BuildConfig.API_KEY
                )

                val agePrompt = if (childAge != null) "for a $childAge year old child" else "for a toddler"
                
                val fullPrompt = """
                    Generate a short story $agePrompt based on this prompt: "$prompt".
                    The story should use simple words easy to grasp for this age.
                    
                    Also provide a Marathi translation of the same story.
                    
                    Format the output exactly like this:
                    ENGLISH_STORY: [The English story here]
                    MARATHI_STORY: [The Marathi translation here]
                """.trimIndent()

                val response = generativeModel.generateContent(fullPrompt)
                val responseText = response.text ?: ""

                val englishStory = responseText.substringAfter("ENGLISH_STORY:").substringBefore("MARATHI_STORY:").trim()
                val marathiStory = responseText.substringAfter("MARATHI_STORY:").trim()

                if (englishStory.isNotEmpty() && marathiStory.isNotEmpty()) {
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            storyText = englishStory,
                            marathiStoryText = marathiStory
                        ) 
                    }
                } else {
                     _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            storyText = responseText, // Fallback to full text if parsing fails
                            marathiStoryText = ""
                        ) 
                    }
                }

            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false, 
                        error = "Failed to generate story: ${e.message}"
                    ) 
                }
            }
        }
    }

    fun playAudio(isMarathi: Boolean) {
        // TODO: Implement Text-to-Speech or Audio playback logic
        // This would involve calling an API to get audio or using Android's TTS
    }
}

class StoryViewModelFactory(private val userPreferencesRepository: UserPreferencesRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StoryViewModel(userPreferencesRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
