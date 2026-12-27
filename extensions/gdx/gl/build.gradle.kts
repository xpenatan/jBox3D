plugins {
    id("java-library")
}

val moduleName = "gdx-gl"

base {
    archivesName.set(moduleName)
}

dependencies {
    compileOnly(project(":box3d:core"))
    api(libs.gdxCore)

    testImplementation(project(":box3d:bindings:jni"))
    testImplementation(libs.junit)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
}

java {
    withJavadocJar()
    withSourcesJar()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = moduleName
            from(components["java"])
        }
    }
}

sourceSets.test {
    java.srcDir(rootProject.file("box3d/base/src/support/java"))
}

tasks.test {
    dependsOn(":box3d:bindings:jni:jni_desktop_jar")
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}
