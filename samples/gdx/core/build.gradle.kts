plugins {
    id("java-library")
}

val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean

val box3dApi = if (examplesUseMavenArtifacts) libs.jbox3dCore.get() else project(":box3d:core")

dependencies {
    implementation(project(":samples:shared"))
    compileOnlyApi(box3dApi)
    api(libs.gdxCore)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
}
