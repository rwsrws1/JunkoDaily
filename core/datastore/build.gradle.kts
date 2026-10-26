plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.custom.android.environment)
}

android {
    namespace = "com.junko.junkodaily.core.datastore"
}

dependencies {
    implementation(projects.core.model)
    implementation(libs.androidx.datastore.preferences)
}
