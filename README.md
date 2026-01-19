# Toddler Speech Development App

This is an Android application designed to help toddlers with speech development by generating simple stories based on prompts and their age.

## Features

1.  **Age Persistence:** Asks for the child's age on the first run and saves it using DataStore.
2.  **Story Generation:** Takes a prompt and generates a simple story (currently mocked).
3.  **Bilingual Support:** Generates stories in English and Marathi (currently mocked).
4.  **Audio Playback:** Placeholder for playing narrated stories with background music.

## Project Structure

*   **UI:** Built with Jetpack Compose (`MainScreen.kt`).
*   **Architecture:** MVVM pattern with `StoryViewModel`.
*   **Data:** `UserPreferencesRepository` for persisting user settings.
*   **Theme:** Material 3.

## How to Run

1.  Open the project in Android Studio.
2.  Sync Gradle files.
3.  Run on an emulator or physical device.

## Implementation Notes

*   **AI Generation:** The story generation is currently mocked in `StoryViewModel.kt`. To make it real, you would integrate with an API like OpenAI (ChatGPT) or Google Gemini.
*   **Audio:** The audio playback is mocked. To implement this, you would use:
    *   **TTS:** Android's `TextToSpeech` engine or a Cloud TTS API.
    *   **Music:** `MediaPlayer` or `ExoPlayer` to play a background loop.
    *   **Mixing:** Play both streams simultaneously, ensuring the music volume is lower (ducking).

## GitHub Deployment

See `github-deployment.md` for instructions on how to use GitHub Pages and Releases for this project.

## Future Ideas

See `IDEAS.md` for more features to enhance speech development.
