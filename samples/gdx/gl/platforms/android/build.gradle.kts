import java.io.File
import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
}

val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean
val stagedGdxJniLibsDir = layout.buildDirectory.dir("generated/gdxJniLibs")
val sharedSampleResourcesDir = project(":samples:shared").layout.buildDirectory.dir("resources/main")

val gdxNativeJars = configurations.create("androidNatives") {
    isCanBeConsumed = false
    isTransitive = false
}
val stageGdxJniLibs = tasks.register<Sync>("stageGdxJniLibs") {
    fun includeNative(abi: String) {
        from(gdxNativeJars.incoming.files.elements.map { files ->
            zipTree(files.single { it.asFile.name.endsWith("-natives-$abi.jar") }.asFile)
        }) {
            include("libgdx.so")
            into(abi)
        }
    }
    includeNative("arm64-v8a")
    includeNative("armeabi-v7a")
    includeNative("x86")
    includeNative("x86_64")
    into(stagedGdxJniLibsDir)
}

val box3dRuntime = if (examplesUseMavenArtifacts) libs.jbox3dAndroidJni.get() else project(":box3d:android:jni")

dependencies {
    implementation(project(":samples:gdx:gl:core"))
    implementation(box3dRuntime)
    implementation(libs.gdxBackendAndroid)

    gdxNativeJars(variantOf(libs.gdxPlatform) { classifier("natives-arm64-v8a") })
    gdxNativeJars(variantOf(libs.gdxPlatform) { classifier("natives-armeabi-v7a") })
    gdxNativeJars(variantOf(libs.gdxPlatform) { classifier("natives-x86") })
    gdxNativeJars(variantOf(libs.gdxPlatform) { classifier("natives-x86_64") })
}

android {
    enableKotlin = false
    namespace = "com.github.xpenatan.box3d.sample.gdx.android"
    compileSdk = libs.versions.androidCompileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.github.xpenatan.box3d.sample.gdx.android"
        minSdk = libs.versions.androidMinSdk.get().toInt()
        targetSdk = libs.versions.androidTargetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }

    sourceSets {
        named("main") {
            assets.directories.addAll(
                listOf(
                    project(":samples:gdx:core").projectDir.resolve("src/main/resources").absolutePath,
                    sharedSampleResourcesDir.get().asFile.absolutePath
                )
            )
            jniLibs.directories.add(stagedGdxJniLibsDir.get().asFile.absolutePath)
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    }
}

tasks.matching { task ->
    task.name == "mergeDebugJniLibFolders" || task.name == "mergeReleaseJniLibFolders"
}.configureEach {
    dependsOn(stageGdxJniLibs)
}

tasks.matching { task ->
    task.name == "mergeDebugAssets" || task.name == "mergeReleaseAssets"
}.configureEach {
    dependsOn(":samples:shared:processResources")
}

fun adbExecutable(): String {
    val executable = if(System.getProperty("os.name").lowercase().contains("win")) "adb.exe" else "adb"
    val sdkRoots = mutableListOf<String>()
    val localPropertiesFile = rootProject.file("local.properties")
    if(localPropertiesFile.isFile) {
        val localProperties = Properties()
        localPropertiesFile.inputStream().use { localProperties.load(it) }
        localProperties.getProperty("sdk.dir")?.let { sdkRoots += it }
    }
    System.getenv("ANDROID_HOME")?.let { sdkRoots += it }
    System.getenv("ANDROID_SDK_ROOT")?.let { sdkRoots += it }
    sdkRoots.asSequence()
            .map { file("$it/platform-tools/$executable") }
            .firstOrNull { it.isFile }
            ?.let { return it.absolutePath }

    System.getenv("PATH").orEmpty().split(File.pathSeparator)
            .asSequence()
            .map { File(it, executable) }
            .firstOrNull { it.isFile }
            ?.let { return it.absolutePath }

    throw GradleException(
        "Could not find $executable. Set sdk.dir in local.properties, set ANDROID_HOME or ANDROID_SDK_ROOT, or add adb to PATH."
    )
}

tasks.register("box3d_gdx_android_jni_build") {
    group = "samples"
    description = "Builds the jBox3D libGDX Android JNI sample."
    dependsOn("assembleDebug")
}

tasks.register<Exec>("box3d_gdx_android_jni_run") {
    group = "samples"
    description = "Installs and launches the jBox3D libGDX Android JNI sample."
    dependsOn("installDebug")
    val command = mutableListOf(
        adbExecutable(),
        "shell",
        "am",
        "start",
        "-n",
        "com.github.xpenatan.box3d.sample.gdx.android/.Box3DGdxAndroidActivity"
    )
    System.getProperties().stringPropertyNames()
            .filter { it.startsWith("jbox3d.sample.") }
            .sorted()
            .forEach { key ->
                val value = System.getProperty(key)
                if(!value.isNullOrBlank()) {
                    command.addAll(listOf("--es", key, value))
                }
            }
    commandLine(command)
}
