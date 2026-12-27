import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    id("java-library")
}

val box3dSourceRoot = project(":box3d:download").layout.buildDirectory.dir("box3d-source")
val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean

val box3dApi = if (examplesUseMavenArtifacts) libs.jbox3dCore.get() else project(":box3d:core")

dependencies {
    compileOnly(box3dApi)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(":box3d:download:box3d_download_source")
    from(box3dSourceRoot) {
        include("data/**")
        include("samples/sample_issues.cpp")
    }
}

sourceSets.main {
    java.srcDir(rootProject.file("box3d/base/src/support/java"))
}
