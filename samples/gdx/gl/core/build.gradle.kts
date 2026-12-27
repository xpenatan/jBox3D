plugins {
    id("java-library")
}

val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean

val gdxExtension = if (examplesUseMavenArtifacts) libs.jbox3dGdxGl.get() else project(":extensions:gdx:gl")

dependencies {
    api(project(":samples:gdx:core"))
    api(gdxExtension)
    api(libs.gdxCore)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
}
