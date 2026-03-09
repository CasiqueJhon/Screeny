# Configuración de Gradle Requerida

## 1. Actualizar `app/build.gradle.kts`

Cambiar namespace y añadir configuración:

```kotlin
android {
    namespace = "com.tmdb.app"  // Cambiar de com.example.screeny
    // ... resto igual
    
    defaultConfig {
        applicationId = "com.tmdb.app"  // Cambiar
        // ... resto igual
        buildConfigField("String", "TMDB_API_KEY", "\"85897e800ec749478f4296b2bede60f2\"")
        buildConfigField("String", "TMDB_TOKEN", "\"eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiI4NTg5N2U4MDBlYzc0OTQ3OGY0Mjk2YjJiZWRlNjBmMiIsIm5iZiI6MTYwMDk1MTEyMC4zODIwMDAyLCJzdWIiOiI1ZjZjOTM1MGQyYzBjMTAwMzQ2ZmI0ZjkiLCJzY29wZXMiOlsiYXBpX3JlYWQiXSwidmVyc2lvbiI6MX0.It7k9YBVbcf4It09YRSp0HrwU9DrYJQuYd6S7WbatxE\"")
    }
    
    buildFeatures {
        compose = true
        buildConfig = true  // Añadir esta línea
    }
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android") version "2.57.1"
}
```

## 2. Añadir dependencias en `app/build.gradle.kts`

```kotlin
dependencies {
    // ... dependencias existentes ...
    
    // Navigation
    implementation("androidx.navigation:navigation-compose:2.8.4")
    
    // Hilt (según documentación oficial)
    implementation("com.google.dagger:hilt-android:2.57.1")
    ksp("com.google.dagger:hilt-compiler:2.57.1")
    
    // Hilt Navigation Compose (requerido para hiltViewModel() en screens)
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    
    // Retrofit + OkHttp
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    
    // Coil
    implementation("io.coil-kt:coil-compose:2.7.0")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    
    // Lifecycle
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    
    // YouTube Player
    implementation("com.pierfrancescosoffritti.androidyoutubeplayer:core:12.1.0")
    
    // Splash Screen (REQUERIDO para MainActivity)
    implementation("androidx.core:core-splashscreen:1.0.1")
    
    // Paging
    implementation("androidx.paging:paging-runtime:3.3.4")
    implementation("androidx.paging:paging-compose:3.3.4")
    
    // Material Icons Extended
    implementation("androidx.compose.material:material-icons-extended")
}
```

## 3. Actualizar `build.gradle.kts` (project level)

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.dagger.hilt.android") version "2.57.1" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.27" apply false
}
```
