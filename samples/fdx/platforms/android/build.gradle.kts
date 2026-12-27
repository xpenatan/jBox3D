import java.io.File
import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
}

val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean

android {
    enableKotlin = false
    namespace = "com.github.xpenatan.box3d.sample.fdx.android"
    compileSdk = libs.versions.androidCompileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.github.xpenatan.box3d.sample.fdx.android"
        minSdk = libs.versions.androidModernMinSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
        isCoreLibraryDesugaringEnabled = true
    }
}

val box3dRuntime = if (examplesUseMavenArtifacts) libs.jbox3dJni.get() else {
    dependencies.project(":box3d:bindings:jni").apply {
        attributes {
            attribute(Attribute.of("com.github.xpenatan.jparser.target", String::class.java), "bindings")
        }
    }
}

val androidAbi = providers.gradleProperty("androidAbi").orNull
require(androidAbi == null || androidAbi in setOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")) {
    "Unsupported Android ABI: $androidAbi"
}

fun box3dNative(abi: String): Any = when {
    androidAbi != null && androidAbi != abi -> files()
    examplesUseMavenArtifacts -> dependencies.variantOf(libs.jbox3dJni) { classifier("android-$abi") }
    else -> files(project(":box3d:bindings:jni").tasks.named("jni_android_${abi.replace('-', '_')}_jar"))
}

dependencies {
    coreLibraryDesugaring(libs.androidDesugar)

    implementation(project(":samples:fdx:core"))
    implementation(box3dRuntime)
    runtimeOnly(box3dNative("arm64-v8a"))
    runtimeOnly(box3dNative("armeabi-v7a"))
    runtimeOnly(box3dNative("x86"))
    runtimeOnly(box3dNative("x86_64"))
    implementation(libs.bundles.fdxAndroid)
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

fun registerAndroidBuildTask(name: String, descriptionText: String) {
    tasks.register(name) {
        group = "samples"
        description = descriptionText
        dependsOn("assembleDebug")
    }
}

fun registerAndroidRunTask(name: String, activityName: String) {
    tasks.register<Exec>(name) {
        group = "samples"
        description = "Installs and launches the jBox3D libfdx Android sample."
        dependsOn("installDebug")
        val command = mutableListOf(
            adbExecutable(),
            "shell",
            "am",
            "start",
            "-n",
            "com.github.xpenatan.box3d.sample.fdx.android/$activityName"
        )
        command.addAll(System.getProperties().stringPropertyNames()
            .filter { it.startsWith("jbox3d.sample.") && !System.getProperty(it).isNullOrBlank() }
            .sorted()
            .flatMap { listOf("--es", it, System.getProperty(it)) })
        commandLine(command)
    }
}

registerAndroidBuildTask(
    "box3d_fdx_android_gles_build",
    "Builds the jBox3D libfdx Android OpenGL ES sample."
)
registerAndroidBuildTask(
    "box3d_fdx_android_wgpu_jni_build",
    "Builds the jBox3D libfdx Android WGPU JNI sample."
)
registerAndroidBuildTask(
    "box3d_fdx_android_vulkan_build",
    "Builds the jBox3D libfdx Android Vulkan JNI sample."
)

registerAndroidRunTask(
    "box3d_fdx_android_gles_run",
    "com.github.xpenatan.box3d.sample.fdx.android.Box3DAndroidGlesActivity"
)
registerAndroidRunTask(
    "box3d_fdx_android_wgpu_jni_run",
    "com.github.xpenatan.box3d.sample.fdx.android.Box3DAndroidWgpuActivity"
)
registerAndroidRunTask(
    "box3d_fdx_android_vulkan_run",
    "com.github.xpenatan.box3d.sample.fdx.android.Box3DAndroidVulkanActivity"
)
