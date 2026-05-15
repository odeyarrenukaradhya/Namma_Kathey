# Namma-Kathey ("Our Story")

## Setup Guide

### 1. Project Import
1. Download this project as a ZIP archive using the **Export to ZIP** option in your current development environment.
2. Open Android Studio and select **Open**.
3. Select the extracted `app` folder (or the root directory containing `settings.gradle.kts` if you initialize one, Android Studio will guide you).
4. Wait for Gradle to perform the initial sync. Note that `gradle/libs.versions.toml` configures all dependency versions.

### 2. Adding Drawable Resources
Since the codebase references several image resources via dummy string names or placeholders (e.g., `image_res`: `sangolli_p1`), you need to:
1. Navigate to `app/src/main/res/drawable/` in Android Studio.
2. Drop in your images (PNG or WebP) with matching names like `sangolli_p1.webp`, `tipu_p1.webp`, etc.
3. In `StoryPagecard.kt`, replace the gray placeholder `Box` with an actual `Image()` using this dynamic lookup:
```kotlin
val context = LocalContext.current
val imageId = context.resources.getIdentifier(imageResName, "drawable", context.packageName)
if (imageId != 0) {
    Image(painter = painterResource(id = imageId), contentDescription = null)
}
```

### 3. Adding the Gemini API Key
You can use the Gemini API to add more dynamic content (such as dynamic quiz generation or extra historical facts) using the configured Retrofit dependency:
1. Obtain an API key from Google AI Studio.
2. Store your API key securely (e.g., in `local.properties`).
3. Set up your Retrofit instance in a new `GeminiRepository` using `https://generativelanguage.googleapis.com/v1beta/`.
4. Inject your API key as a header or via the URI string (`?key=YOUR_API_KEY`) when making requests for text generation based on a prompt.

### 4. Running the Project
1. Make sure you have an emulator set up or an Android device connected with USB debugging enabled.
2. In Android Studio, select the `app` configuration.
3. Click the **Run** (Play) button in the toolbar.
4. When testing the Statue Finder screen, ensure that Location is enabled on the device to properly fetch GPS coordinates using the Fused Location Provider.
