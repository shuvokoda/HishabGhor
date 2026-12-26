package com.example

/**
 * Easy-to-edit configuration for In-App Update Checker (GitHub Releases).
 *
 * How to release a new update:
 * 1. Bump CURRENT_VERSION here and versionName / versionCode in app/build.gradle.kts.
 * 2. Build your APK and create a new GitHub Release with tag e.g. "v1.1".
 * 3. Attach the built `.apk` file as a release asset.
 */
object AppConfig {
    const val GITHUB_OWNER = "shuvokoda"
    // Change this value if your GitHub repository name changes
    const val GITHUB_REPO = "HishabGhor"
    // Keep matched with versionName in app/build.gradle.kts
    const val CURRENT_VERSION = "1.0"

    val latestReleaseApiUrl: String
        get() = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"

    val releasesPageUrl: String
        get() = "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
}
