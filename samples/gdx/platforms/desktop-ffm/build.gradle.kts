import org.gradle.jvm.toolchain.JavaLanguageVersion

plugins {
    id("java")
}

val box3dRuntimeName = "ffm"
val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean

val desktopClassifier = rootProject.extra["desktopClassifier"] as String
val box3dRuntime = if (examplesUseMavenArtifacts) libs.jbox3dDesktopFFM.get() else project(":box3d:bindings:ffm")
val box3dNative = if (examplesUseMavenArtifacts) {
    dependencies.variantOf(libs.jbox3dDesktopFFM) { classifier(desktopClassifier) }
} else files()

dependencies {
    implementation(project(":samples:gdx:core"))
    implementation(libs.gdxBackendLwjgl3)
    implementation(variantOf(libs.gdxPlatform) { classifier("natives-desktop") })
    implementation(box3dRuntime)
    runtimeOnly(box3dNative)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
}

val sampleMainClass = "com.github.xpenatan.box3d.sample.gdx.desktop.Box3DGdxDesktopLauncher"

fun JavaExec.useJava25Launcher() {
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(libs.versions.javaFFM.get().toInt()))
    })
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

tasks.register("box3d_gdx_desktop_${box3dRuntimeName}_build") {
    group = "samples"
    description = "Builds the jBox3D libGDX desktop sample with Box3D ${box3dRuntimeName.uppercase()}."
    dependsOn("classes")
    if (!examplesUseMavenArtifacts) dependsOn(":box3d:bindings:ffm:ffm_desktop_jar")
}

tasks.register<JavaExec>("box3d_gdx_desktop_${box3dRuntimeName}_run") {
    group = "samples"
    description = "Runs the jBox3D libGDX desktop sample with Box3D ${box3dRuntimeName.uppercase()}."
    dependsOn("box3d_gdx_desktop_${box3dRuntimeName}_build")
    mainClass.set(sampleMainClass)
    classpath = sourceSets["main"].runtimeClasspath
    useJava25Launcher()
    systemProperties(System.getProperties().stringPropertyNames()
        .filter { it.startsWith("jbox3d.sample.") && !it.startsWith("jbox3d.sample.graphics") }
        .associateWith { System.getProperty(it) })
}
