import com.github.xpenatan.jparser.gradle.NativeBuild
import java.security.MessageDigest

plugins {
    alias(libs.plugins.jParser)
}

version = project(":box3d:core").version
val box3dSourceRoot = file("../download/build/box3d-source")
val box3dIncludeDir = box3dSourceRoot.resolve("include")
val box3dCustomSourceDir = file("src/main/cpp/custom")
val box3dDumpSource = box3dCustomSourceDir.resolve("box3d_dump.c")
val box3dWrapperSource = box3dCustomSourceDir.resolve("jBox3D.cpp")
val box3dIdlSource = file("src/main/cpp/box3d.idl")

jParser {
    shared {
        libName.set("box3d")
        packageName.set("com.github.xpenatan.box3d")
        facadeName.set("JBox3D")
        mavenGroup.set(libs.versions.jbox3dGroup)
        apiArtifact.set("core")
        idlFile.set(box3dIdlSource)
        nativeHeader.set("jBox3D.h")
        cppSourcePath(box3dCustomSourceDir)
        baseSourceDir.set(file("../base/src/bindings/java"))
        cmake("-DBOX3D_SOURCE=${box3dSourceRoot.invariantSeparatorsPath}")
        cmake("-DCMAKE_BUILD_TYPE=Release", "-DCMAKE_POSITION_INDEPENDENT_CODE=ON")
        android {
            architectures("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
            androidNdkToolchain()
            cmake("-G", "Ninja", "-DANDROID_ABI=@ARCH@", "-DANDROID_PLATFORM=android-${libs.versions.androidMinSdk.get()}")
        }
        web {
            emscriptenToolchain()
            cmake("-G", "Ninja")
        }
    }

    jni("release") {
        cmake("-DBUILD_SHARED_LIBS=ON")
        windows {}
        linux {}
        macos {}
        android {}
    }

    ffm("release") {
        cmake("-DBUILD_SHARED_LIBS=ON")
        windows {}
        linux {}
        macos {}
    }

    web("release") {
        primaryArtifact()
        cppFlags("-fexceptions")
        linkerFlags("-fexceptions", "--no-entry", "-msimd128")
        linkerFlags("-sMODULARIZE=1", "-sEXPORT_NAME=jp_box3d")
        linkerFlags("-sALLOW_MEMORY_GROWTH=1", "-sALLOW_TABLE_GROWTH=1")
        linkerFlags("-sEXPORTED_RUNTIME_METHODS=HEAP8,UTF8ToString,addFunction,removeFunction")
    }
}

val verifyBox3dApiCoverage = tasks.register("verifyBox3dApiCoverage") {
    group = "verification"
    description = "Fails when a public Box3D C API has no WebIDL-reachable native wrapper."
    dependsOn(":box3d:download:box3d_download_source")
    inputs.dir(box3dIncludeDir)
    inputs.files(box3dWrapperSource, box3dDumpSource, box3dIdlSource)

    doLast {
        val apiPattern = Regex("""(?m)^\s*B3_API\s+[^;]*?\b(b3[A-Za-z0-9_]+)\s*\(""")
        val publicApis = File(box3dIncludeDir, "box3d")
            .walkTopDown()
            .filter { it.isFile && it.extension == "h" }
            .flatMap { header -> apiPattern.findAll(header.readText()).map { it.groupValues[1] } }
            .toSortedSet()
        check(publicApis.isNotEmpty()) {
            "No B3_API declarations were found under ${box3dIncludeDir.invariantSeparatorsPath}"
        }

        val normalizedApiSignatures = File(box3dIncludeDir, "box3d")
            .walkTopDown()
            .filter { it.isFile && it.extension == "h" }
            .flatMap { header ->
                Regex("""(?ms)^\s*B3_API\s+.*?\);""").findAll(header.readText()).map { match ->
                    match.value.replace(Regex("""\s+"""), " ").trim()
                }
            }
            .sorted()
            .toList()
        check(normalizedApiSignatures.size == publicApis.size) {
            "Parsed ${normalizedApiSignatures.size} public signatures for ${publicApis.size} API names"
        }
        val publicApiFingerprint = MessageDigest.getInstance("SHA-256")
            .digest(normalizedApiSignatures.joinToString("\n").toByteArray())
            .joinToString("") { byte -> "%02x".format(byte) }
        val auditedPublicApiFingerprint = "7f3e6175ffb7268c75b7d64e03482c10a77267c804e236f89ebe349234cdbebb"
        check(publicApiFingerprint == auditedPublicApiFingerprint) {
            "The upstream Box3D public API signatures changed.\n" +
                "Expected audited fingerprint: $auditedPublicApiFingerprint\n" +
                "Current fingerprint:          $publicApiFingerprint\n" +
                "Audit the changed signatures, update the wrapper/WebIDL, and then update this fingerprint."
        }

        val wrapperImplementation = box3dWrapperSource.readText()
        val nativeImplementation = listOf(box3dWrapperSource, box3dDumpSource)
            .joinToString("\n") { source -> source.readText() }
        val missing = publicApis.filter { api ->
            !Regex("""\b${Regex.escape(api)}\s*\(""").containsMatchIn(nativeImplementation)
        }
        check(missing.isEmpty()) {
            "${missing.size} public Box3D C APIs have no native wrapper call site:\n" +
                missing.joinToString("\n")
        }

        val idlText = box3dIdlSource.readText()
        val idlInterfaces = Regex("""(?s)interface\s+([A-Za-z_]\w*)\s*(?:\:\s*[A-Za-z_]\w*)?\s*\{(.*?)\};""")
            .findAll(idlText)
            .associate { match -> match.groupValues[1] to match.groupValues[2] }
        val wrapperMethods = Regex(
            """(?m)^\s*(?:[A-Za-z_][\w:<>,*&]*\s+)*([A-Za-z_]\w*)::(~?[A-Za-z_]\w*)\s*\("""
        ).findAll(wrapperImplementation).toList()

        // These APIs live in private bridge helpers, but each helper is reached by
        // the listed WebIDL entry point. Everything else must be called directly
        // from the WebIDL-exposed wrapper method containing its first call site.
        val indirectIdlAdapters = mapOf(
            "b3CreateCompound" to ("B3Compound" to "CreateFromDef"),
            "b3CreateMesh" to ("B3Mesh" to "CreateFromDef"),
            "b3DefaultDebugDraw" to ("B3DebugDrawEm" to "B3DebugDrawEm"),
            "b3GetCompoundChild" to ("B3DebugDrawEm" to "DrawWorld"),
            "b3QueryCompound" to ("B3DebugDrawEm" to "DrawWorld"),
            "b3QueryHeightField" to ("B3DebugDrawEm" to "DrawWorld")
        )

        fun isIdlExposed(className: String, methodName: String): Boolean {
            val interfaceBody = idlInterfaces[className] ?: return false
            if(methodName.startsWith("~")) {
                // Disposal of any bound interface invokes its native destructor.
                return true
            }
            return Regex("""\b${Regex.escape(methodName)}\s*\(""").containsMatchIn(interfaceBody)
        }

        val notIdlReachable = publicApis.mapNotNull { api ->
            val explicitAdapter = indirectIdlAdapters[api]
            if(explicitAdapter != null) {
                return@mapNotNull if(isIdlExposed(explicitAdapter.first, explicitAdapter.second)) {
                    null
                }
                else {
                    "$api -> ${explicitAdapter.first}::${explicitAdapter.second}"
                }
            }

            val call = Regex("""\b${Regex.escape(api)}\s*\(""").find(wrapperImplementation)
                ?: return@mapNotNull "$api -> no call in jBox3D.cpp"
            val wrapperMethod = wrapperMethods.lastOrNull { method ->
                method.range.first <= call.range.first
            } ?: return@mapNotNull "$api -> no enclosing wrapper method"
            val className = wrapperMethod.groupValues[1]
            val methodName = wrapperMethod.groupValues[2]
            if(isIdlExposed(className, methodName)) {
                null
            }
            else {
                "$api -> $className::$methodName"
            }
        }
        check(notIdlReachable.isEmpty()) {
            "${notIdlReachable.size} public Box3D C APIs are not reachable through WebIDL:\n" +
                notIdlReachable.joinToString("\n")
        }


        val publicInlineApis = File(box3dIncludeDir, "box3d")
            .walkTopDown()
            .filter { it.isFile && it.extension == "h" }
            .flatMap { header ->
                Regex("""(?m)^\s*B3_(?:FORCE_)?INLINE\s+[^\n{;]*?\b(b3[A-Za-z0-9_]+)\s*\(""")
                    .findAll(header.readText())
                    .map { match -> match.groupValues[1] }
            }
            .toSortedSet()
        val inlineWithoutCallSite = publicInlineApis.filter { inlineApi ->
            !Regex("""\b${Regex.escape(inlineApi)}\s*\(""").containsMatchIn(wrapperImplementation)
        }
        check(inlineWithoutCallSite.isEmpty()) {
            "${inlineWithoutCallSite.size} public inline Box3D APIs have no wrapper call site:\n" +
                inlineWithoutCallSite.joinToString("\n")
        }
        val inlineNotIdlReachable = publicInlineApis.filter { inlineApi ->
            Regex("""\b${Regex.escape(inlineApi)}\s*\(""").findAll(wrapperImplementation).none { call ->
                val wrapperMethod = wrapperMethods.lastOrNull { method -> method.range.first <= call.range.first }
                wrapperMethod != null && isIdlExposed(wrapperMethod.groupValues[1], wrapperMethod.groupValues[2])
            }
        }
        check(inlineNotIdlReachable.isEmpty()) {
            "${inlineNotIdlReachable.size} public inline Box3D APIs are not reachable through WebIDL:\n" +
                inlineNotIdlReachable.joinToString("\n")
        }

        val enumEntries = File(box3dIncludeDir, "box3d")
            .walkTopDown()
            .filter { it.isFile && it.extension == "h" }
            .flatMap { header ->
                Regex("""(?s)typedef\s+enum(?:\s+b3[A-Za-z0-9_]+)?\s*\{(.*?)\}\s*b3[A-Za-z0-9_]+\s*;""")
                    .findAll(header.readText())
                    .flatMap { enumBlock ->
                        val uncommented = enumBlock.groupValues[1]
                            .replace(Regex("""(?s)/\*.*?\*/"""), "")
                            .replace(Regex("""(?m)//.*$"""), "")
                        Regex("""\b(b3_[A-Za-z0-9_]+)\b\s*(?:=[^,]+)?(?:,|$)""")
                            .findAll(uncommented)
                            .map { entry -> entry.groupValues[1] }
                    }
            }
            .toSortedSet()
        val enumInterface = idlInterfaces["B3Enums"] ?: error("B3Enums is missing from WebIDL")
        val missingEnumBindings = enumEntries.filter { enumEntry ->
            val unprefixed = enumEntry.removePrefix("b3_")
            val methodName = unprefixed.replaceFirstChar { character -> character.uppercase() }
            !Regex("""\b${Regex.escape(enumEntry)}\b""").containsMatchIn(wrapperImplementation) ||
                !Regex("""\b${Regex.escape(methodName)}\s*\(""").containsMatchIn(enumInterface)
        }
        check(missingEnumBindings.isEmpty()) {
            "${missingEnumBindings.size} public Box3D enum values are not exposed by B3Enums:\n" +
                missingEnumBindings.joinToString("\n")
        }

        val requiredConstantAccessors = setOf(
            "ValidationEnabled", "Pi", "DegreesToRadians", "RadiansToDegrees", "MinimumScale", "Huge", "MaximumWorkers",
            "MaximumTasks", "GraphColorCount", "ContactManifoldCountBuckets", "LinearSlop",
            "MinimumCapsuleLength", "MinimumFrictionWeight", "OverlapSlop", "MaximumWorlds",
            "MaximumRotation", "SpeculativeDistance", "MeshRestOffset", "ContactRecycleDistance",
            "ContactRecycleAngularDistance", "MaximumAABBMargin", "AABBMarginFraction", "TimeToSleep",
            "MaximumManifoldPoints", "GyroscopicIterations", "MaximumHullVertices", "MaximumHullFaces",
            "MaximumHullEdges", "ParallelEdgeTolerance", "MaximumShapeCastPoints", "ShapePower",
            "ChildPower", "MaximumShapes", "MaximumChildShapes", "RestitutionIterations", "HeightFieldHole",
            "MaximumCompoundMeshMaterials", "NullIndex", "HashInitialValue", "DefaultCategoryBits",
            "DefaultMaskBits", "DynamicTreeVersion", "HullVersion", "MeshVersion", "HeightFieldVersion",
            "CompoundVersion", "NullWorldId", "NullBodyId", "NullShapeId", "NullJointId", "NullContactId",
            "EmptyDistanceCache", "Vec3Zero", "Vec3One", "Vec3AxisX", "Vec3AxisY", "Vec3AxisZ",
            "QuatIdentity", "TransformIdentity", "Matrix3Zero", "Matrix3Identity", "PositionZero",
            "WorldTransformIdentity"
        )
        val constantInterface = idlInterfaces["B3Constants"] ?: error("B3Constants is missing from WebIDL")
        val missingConstantBindings = requiredConstantAccessors.filter { accessor ->
            !Regex("""\b${Regex.escape(accessor)}\s*\(""").containsMatchIn(constantInterface)
        }
        check(missingConstantBindings.isEmpty()) {
            "${missingConstantBindings.size} audited Box3D constants are not exposed by B3Constants:\n" +
                missingConstantBindings.joinToString("\n")
        }

        val requiredCallbackInterfaces = setOf(
            "B3AllocatorEm", "B3AssertCallbackEm", "B3CastResultCallbackEm", "B3CompoundQueryCallbackEm",
            "B3CustomFilterEm", "B3DebugDrawEm", "B3FrictionCallbackEm", "B3LogCallbackEm",
            "B3MeshQueryCallbackEm", "B3MoverFilterCallbackEm", "B3OverlapResultCallbackEm",
            "B3PlaneResultCallbackEm", "B3PreSolveCallbackEm", "B3RestitutionCallbackEm",
            "B3TaskSchedulerEm", "B3TreeBoxCastCallbackEm", "B3TreeClosestCallbackEm",
            "B3TreeQueryCallbackEm", "B3TreeRayCastCallbackEm"
        )
        val missingCallbackInterfaces = requiredCallbackInterfaces.filterNot(idlInterfaces::containsKey)
        check(missingCallbackInterfaces.isEmpty()) {
            "Missing portable WebIDL callback interfaces:\n" + missingCallbackInterfaces.joinToString("\n")
        }

        logger.lifecycle(
            "Verified ${publicApis.size}/${publicApis.size} exported APIs, " +
                "${publicInlineApis.size}/${publicInlineApis.size} inline APIs, and " +
                "${enumEntries.size}/${enumEntries.size} enum values through WebIDL."
        )
    }
}

tasks.withType<NativeBuild>().configureEach {
    dependsOn(verifyBox3dApiCoverage)
    inputs.dir(box3dSourceRoot.resolve("src"))
    inputs.dir(box3dIncludeDir)
    inputs.file(box3dSourceRoot.resolve("samples/tiny_obj_loader.h"))

    if (name.startsWith("web_")) return@configureEach

    val bridge = name.substringBefore('_')
    val target = request.map { build ->
        val platform = build.platform
        val library = when (platform) {
            "windows-x86_64" -> "bin/box3d.dll"
            "macos-x86_64", "macos-aarch64" -> "lib/libbox3d.dylib"
            else -> "lib/libbox3d.so"
        }
        val path = if (platform.startsWith("android-")) {
            "android/" + platform.removePrefix("android-")
        } else {
            "$bridge/META-INF/jparser/native/$platform"
        }
        library to layout.buildDirectory.file("staged/$path/" + library.substringAfterLast('/')).get().asFile
    }
    outputs.file(target.map { it.second })
    doLast {
        val (library, output) = target.get()
        destination.file(library).get().asFile.copyTo(output, overwrite = true)
    }
}

tasks.named("check") {
    dependsOn(verifyBox3dApiCoverage)
}
