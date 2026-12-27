plugins {
    alias(libs.plugins.gdxTeaVM)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaWeb.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaWeb.get())
}

val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean

val box3dRuntime = if (examplesUseMavenArtifacts) libs.jbox3dWebWasm.get() else project(":box3d:bindings:web")

dependencies {
    implementation(libs.teavmJso)
    implementation(project(":samples:gdx:gl:core"))
    implementation(box3dRuntime)
}

val sampleMainClass = "com.github.xpenatan.box3d.sample.gdx.web.Box3DGdxWebLauncher"

val sharedSampleResourcesDir = project(":samples:shared").layout.buildDirectory.dir("resources/main")

gdxTeaVM {
    assets.from(project(":samples:gdx:core").projectDir.resolve("src/main/resources"))
    assets.from(sharedSampleResourcesDir)

    wasm {
        mainClass.set(sampleMainClass)
        htmlTitle.set("jBox3D libGDX - Web Wasm")
        htmlWidth.set(0)
        htmlHeight.set(0)
        serverPort.set(8082)
        processMemory.set(2048)
        obfuscated.set(false)
        strict.set(false)
    }
}

tasks.named("generateWasmGC") {
    dependsOn(":samples:shared:processResources")
}

val pagesDirectory = layout.buildDirectory.dir("pages")
val fdxWebProject = project(":samples:fdx:platforms:web")

tasks.register<Sync>("box3d_web_samples_pages_build") {
    group = "samples"
    description = "Builds and stages all jBox3D browser samples for GitHub Pages."
    dependsOn(
        "gdx_teavm_web_wasm_build",
        ":samples:fdx:platforms:web:libfdx_web_webgl_build",
        ":samples:fdx:platforms:web:libfdx_web_webgpu_build"
    )

    into(pagesDirectory)
    exclude("WEB-INF/**")
    from(layout.buildDirectory.dir("dist/wasm/webapp")) {
        into("gdx/gl/wasm")
    }
    from(fdxWebProject.layout.buildDirectory.dir("dist/web/webapp")) {
        into("fdx/gl/wasm")
    }
    from(fdxWebProject.layout.buildDirectory.dir("dist/web/webapp")) {
        into("fdx/webgpu/wasm")
    }
    from(layout.projectDirectory.dir("src/main/pages"))

    doLast {
        val root = pagesDirectory.get().asFile
        val assets = listOf("index.html", "app.wasm", "app.wasm-runtime.js", "scripts/box3d.js", "scripts/box3d.wasm")
        val routes = listOf("gdx/gl/wasm", "fdx/gl/wasm", "fdx/webgpu/wasm")
        val required = listOf("index.html") + routes.flatMap { route -> assets.map { "$route/$it" } }
        val missing = required.filterNot { root.resolve(it).isFile }
        check(missing.isEmpty()) { "Incomplete GitHub Pages site. Missing: ${missing.joinToString()}" }
    }
}
