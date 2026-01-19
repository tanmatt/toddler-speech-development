# GitHub Pages Deployment for Android App

While GitHub Pages is primarily for static websites, you can use it to host your project's documentation, privacy policy, or a landing page for your app. You can also host the APK file as a release asset.

## Steps to Deploy

1.  **Create a `gh-pages` branch:**
    *   In your terminal, run: `git checkout -b gh-pages`
    *   This branch will contain the content you want to serve on GitHub Pages.

2.  **Create an `index.html` file:**
    *   Create an `index.html` file in the root of your project (on the `gh-pages` branch).
    *   Add content describing your app, screenshots, and a link to download the APK (once you create a release).

3.  **Push the branch to GitHub:**
    *   `git add index.html`
    *   `git commit -m "Initial GitHub Pages site"`
    *   `git push origin gh-pages`

4.  **Configure GitHub Pages:**
    *   Go to your repository on GitHub.
    *   Go to **Settings** > **Pages**.
    *   Under **Source**, select **Deploy from a branch**.
    *   Select the `gh-pages` branch and the `/ (root)` folder.
    *   Click **Save**.

5.  **Create a Release (to host the APK):**
    *   Build your APK in Android Studio: **Build** > **Build Bundle(s) / APK(s)** > **Build APK(s)**.
    *   Go to your repository on GitHub.
    *   Click on **Releases** > **Draft a new release**.
    *   Tag the version (e.g., `v1.0`).
    *   Upload the APK file generated in `app/build/outputs/apk/debug/app-debug.apk` (or release build).
    *   Publish the release.
    *   Copy the link to the APK and add it to your `index.html` on the `gh-pages` branch.

## GitHub Actions (Optional - for automated building)

You can set up a GitHub Action to automatically build your APK and deploy it to Releases.

Create a file `.github/workflows/android.yml`:

```yaml
name: Android CI

on:
  push:
    branches: [ "main" ]
  pull_request:
    branches: [ "main" ]

jobs:
  build:

    runs-on: ubuntu-latest

    steps:
    - uses: actions/checkout@v3
    - name: set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
        cache: gradle

    - name: Grant execute permission for gradlew
      run: chmod +x gradlew

    - name: Build with Gradle
      run: ./gradlew build

    - name: Upload APK
      uses: actions/upload-artifact@v3
      with:
        name: app-debug
        path: app/build/outputs/apk/debug/app-debug.apk
```
