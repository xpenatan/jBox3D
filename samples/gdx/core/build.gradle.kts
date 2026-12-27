plugins {
    id("java-library")
}

val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean

val box3dApi = if (examplesUseMavenArtifacts) libs.jbox3dCore.get() else project(":box3d:core")
val gdxExtension = if (examplesUseMavenArtifacts) libs.jbox3dGdxGl.get() else project(":extensions:gdx:gl")

dependencies {
    implementation(project(":samples:shared"))
    compileOnlyApi(box3dApi)
    api(gdxExtension)
    api(libs.gdxCore)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
}
