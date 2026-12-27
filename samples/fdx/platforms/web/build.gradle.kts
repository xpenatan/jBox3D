plugins {
    id("java")
    alias(libs.plugins.fdx)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
}

val examplesUseMavenArtifacts = rootProject.extra["examplesUseMavenArtifacts"] as Boolean

val box3dRuntime = if (examplesUseMavenArtifacts) libs.jbox3dWebWasm.get() else project(":box3d:bindings:web")

dependencies {
    implementation(libs.teavmJso)
    implementation(project(":samples:fdx:core"))
    implementation(box3dRuntime)
    implementation(libs.bundles.fdxWeb)
}

val sharedSampleResources = project(":samples:shared").tasks.named("processResources")

libfdx {
    assets(sharedSampleResources)

    web {
        serverPort.set(8092)
        mainClass.set("com.github.xpenatan.box3d.sample.fdx.web.Box3DFdxWebLauncher")
        htmlTitle.set("jBox3D libFDX - WebAssembly")
        canvasId.set("libfdx-canvas")
        htmlWidth.set(0)
        htmlHeight.set(0)
        target("webgl") {
            buildDescription.set("Builds the jBox3D libfdx WebGL Wasm sample.")
            runDescription.set("Builds and serves the jBox3D libfdx WebGL Wasm sample.")
        }
        target("webgpu") {
            defaultPath.set("/?graphics=webgpu")
            buildDescription.set("Builds the jBox3D libfdx WebGPU Wasm sample.")
            runDescription.set("Builds and serves the jBox3D libfdx WebGPU Wasm sample.")
        }
    }
}
