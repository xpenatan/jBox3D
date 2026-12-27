plugins {
    id("java-library")
}

val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean

val box3dApi = if (examplesUseMavenArtifacts) libs.jbox3dCore.get() else project(":box3d:core")
val fdxExtension = if (examplesUseMavenArtifacts) libs.jbox3dFdx.get() else project(":extensions:fdx")

dependencies {
    implementation(project(":samples:shared"))
    compileOnlyApi(box3dApi)
    api(fdxExtension)
    api(libs.bundles.fdxCore)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
}
