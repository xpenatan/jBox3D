plugins {
    id("java-library")
}

val moduleName = "box3d-jni"

base.archivesName.set(moduleName)
val classifiers = layout.buildDirectory.dir("classifiers")

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    withJavadocJar()
    withSourcesJar()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = moduleName
            from(components["java"])
            fun nativeJar(platform: String) {
                val binary = classifiers.get().file("$platform.jar").asFile
                if(binary.isFile) artifact(binary) { classifier = platform }
            }
            nativeJar("windows-x86_64")
            nativeJar("linux-x86_64")
            nativeJar("macos-x86_64")
            nativeJar("macos-aarch64")
            nativeJar("android-arm64-v8a")
            nativeJar("android-armeabi-v7a")
            nativeJar("android-x86")
            nativeJar("android-x86_64")
        }
    }
}

dependencies {
    testImplementation(libs.junit)
}

sourceSets.test {
    java.srcDir(rootProject.file("box3d/base/src/support/java"))
}

tasks.test {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
    classpath += files(tasks.named("jni_desktop_jar"))
}
