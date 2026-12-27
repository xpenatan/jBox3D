plugins {
    id("java")
}

val box3dRuntimeName = "jni"
val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean

val box3dRuntime = if (examplesUseMavenArtifacts) libs.jbox3dDesktopJni.get() else project(":box3d:desktop:jni")

dependencies {
    implementation(project(":samples:gdx:gl:core"))
    implementation(libs.gdxBackendLwjgl3)
    implementation(variantOf(libs.gdxPlatform) { classifier("natives-desktop") })
    implementation(box3dRuntime)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
}

val sampleMainClass = "com.github.xpenatan.box3d.sample.gdx.desktop.Box3DGdxDesktopLauncher"
val isolatedNativeTemp = layout.buildDirectory.dir("tmp/jparser-native")

tasks.register("box3d_gdx_desktop_${box3dRuntimeName}_build") {
    group = "samples"
    description = "Builds the jBox3D libGDX desktop sample with Box3D ${box3dRuntimeName.uppercase()}."
    dependsOn("classes")
}

tasks.register<JavaExec>("box3d_gdx_desktop_${box3dRuntimeName}_run") {
    group = "samples"
    description = "Runs the jBox3D libGDX desktop sample with Box3D ${box3dRuntimeName.uppercase()}."
    dependsOn("box3d_gdx_desktop_${box3dRuntimeName}_build")
    mainClass.set(sampleMainClass)
    jvmArgs("--enable-native-access=ALL-UNNAMED")
    classpath = sourceSets["main"].runtimeClasspath
    doFirst {
        isolatedNativeTemp.get().asFile.mkdirs()
    }
    systemProperty("java.io.tmpdir", isolatedNativeTemp.get().asFile.absolutePath)
    systemProperties(System.getProperties().stringPropertyNames()
        .filter { it.startsWith("jbox3d.sample.") && !it.startsWith("jbox3d.sample.graphics") }
        .associateWith { System.getProperty(it) })
}
