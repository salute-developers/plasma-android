plugins {
    id("convention.android-lib")
    id("convention.maven-publish")
    id("convention.auto-bump")
}

group = "sdds-core"

android {
    namespace = "com.sdds.icons"
}

dependencies {
    compileOnly(libs.base.androidX.annotation)
}
