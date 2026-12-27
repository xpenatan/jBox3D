plugins {
    alias(libs.plugins.androidLibrary)
}

val moduleName = "android-jni"

android {
    enableKotlin = false
    namespace = "com.github.xpenatan.box3d.android.jni"
    compileSdk = libs.versions.androidCompileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.androidMinSdk.get().toInt()
    }

    sourceSets {
        named("main") {
            jniLibs.directories.add(file("$projectDir/../../builder/build/staged/android").absolutePath)
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
            withJavadocJar()
        }
    }
}

// AGP 9.1's bundled Dokka cannot parse JDK 25 versions. This packaging-only
// module has no Java or Kotlin sources, so retain the empty javadoc artifact
// while skipping the incompatible documentation generation work.
tasks.matching { task -> task.name == "javaDocReleaseGeneration" }.configureEach {
    enabled = false
}

dependencies {
    api(project(":box3d:bindings:jni"))
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = moduleName
        }
    }
}

afterEvaluate {
    publishing {
        publications.named<MavenPublication>("maven") {
            from(components["release"])
        }
    }
}

tasks.matching { it.name == "mergeDebugJniLibFolders" || it.name == "mergeReleaseJniLibFolders" }.configureEach {
    mustRunAfter(":box3d:builder:jni_android_release")
}
