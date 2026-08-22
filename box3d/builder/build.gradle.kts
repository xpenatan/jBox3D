import com.github.xpenatan.jParser.builder.targets.AndroidTarget
import com.github.xpenatan.jParser.builder.targets.SourceLanguage
import com.github.xpenatan.jParser.gradle.JParserTargets
import java.io.File
import java.security.MessageDigest

plugins {
    id("java-library")
    alias(libs.plugins.jParser)
}

fun File.normalizedPath(): String {
    return absolutePath.replace('\\', '/')
}

val downloadBuildDir = file("../download/build")
val box3dSourceRoot = File(downloadBuildDir, "box3d-source")
val box3dIncludeDir = File(box3dSourceRoot, "include")
val box3dPrivateSourceDir = File(box3dSourceRoot, "src")
val box3dCustomSourceDir = file("src/main/cpp/custom")
val box3dSourcePattern = "${box3dPrivateSourceDir.normalizedPath()}/*.c"
val box3dTimerSource = File(box3dPrivateSourceDir, "timer.c")
val box3dWebTimerSource = File(box3dCustomSourceDir, "box3d_web_timer.c")
val box3dDumpSource = File(box3dCustomSourceDir, "box3d_dump.c")
val box3dWrapperSource = File(box3dCustomSourceDir, "jBox3D.cpp")
val box3dIdlSource = file("src/main/cpp/box3d.idl")

fun patchGeneratedTaskSchedulerWrappers() {
    val generatedRoots = listOf(
        file("../core/src/main/java"),
        file("../shared/jni/src/main/java"),
        file("../desktop/ffm/src/main/java"),
        file("../shared/c/src/main/java"),
        file("../web/wasm/src/main/java/gen/web")
    )
    val schedulerFiles = generatedRoots
        .filter(File::isDirectory)
        .flatMap { root -> root.walkTopDown().filter { it.name == "B3TaskSchedulerEm.java" }.toList() }

    schedulerFiles.forEach { schedulerFile ->
        var generated = schedulerFile.readText()
        if(generated.contains("taskWrappers")) {
            return@forEach
        }

        val classDeclaration = "public class B3TaskSchedulerEm extends NativeObject {"
        check(generated.contains(classDeclaration)) {
            "The generated task scheduler class declaration changed in ${schedulerFile.normalizedPath()}"
        }
        generated = generated.replace(
            classDeclaration,
            "$classDeclaration\n\n" +
                "    private final java.util.Map<Long, B3Task> taskWrappers = " +
                "java.util.Collections.synchronizedMap(new java.util.HashMap<>());"
        )
        generated = generated.replace(
            Regex("""(?m)^\s*static private B3Task B3Task_TEMP_STATIC_GEN_[01];\r?\n(?:\r?\n)?"""),
            ""
        )

        val enqueuePattern = Regex(
            """(?ms)^    private void internal_Enqueue\((long|int) task_addr, (String taskName_addr|java\.lang\.foreign\.MemorySegment taskName_addr_seg)\) \{.*?^    \}"""
        )
        val enqueueMatch = enqueuePattern.find(generated)
            ?: error("The generated Enqueue callback changed in ${schedulerFile.normalizedPath()}")
        val addressType = enqueueMatch.groupValues[1]
        val taskNameParameter = enqueueMatch.groupValues[2]
        val taskNameConversion = if(taskNameParameter.endsWith("taskName_addr_seg")) {
            "        String taskName_addr = taskName_addr_seg.reinterpret(Long.MAX_VALUE).getString(0);\n"
        }
        else {
            ""
        }
        generated = generated.replaceRange(
            enqueueMatch.range,
            "    private void internal_Enqueue($addressType task_addr, $taskNameParameter) {\n" +
                taskNameConversion +
                "        B3Task task = B3Task.native_new();\n" +
                "        task.internal_reset(task_addr, false);\n" +
                "        taskWrappers.put((long)task_addr, task);\n" +
                "        Enqueue(task, taskName_addr);\n" +
                "    }"
        )

        val finishPattern = Regex(
            """(?ms)^    private void internal_Finish\((long|int) task_addr\) \{.*?^    \}"""
        )
        val finishMatch = finishPattern.find(generated)
            ?: error("The generated Finish callback changed in ${schedulerFile.normalizedPath()}")
        val finishAddressType = finishMatch.groupValues[1]
        generated = generated.replaceRange(
            finishMatch.range,
            "    private void internal_Finish($finishAddressType task_addr) {\n" +
                "        B3Task task = taskWrappers.remove((long)task_addr);\n" +
                "        if (task == null) {\n" +
                "            task = B3Task.native_new();\n" +
                "            task.internal_reset(task_addr, false);\n" +
                "        }\n" +
                "        Finish(task);\n" +
                "    }"
        )
        schedulerFile.writeText(generated)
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
            "No B3_API declarations were found under ${box3dIncludeDir.normalizedPath()}"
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
            "b3DefaultDebugDraw" to ("B3DebugDrawImplCustom" to "B3DebugDrawImplCustom"),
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

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
}

val jParserTargetNames = listOf(
    JParserTargets.WEB_WASM,
    JParserTargets.WINDOWS64_JNI,
    JParserTargets.LINUX64_JNI,
    JParserTargets.MAC64_JNI,
    JParserTargets.MAC_ARM_JNI,
    JParserTargets.ANDROID_JNI,
    JParserTargets.IOS_JNI,
    JParserTargets.WINDOWS64_FFM,
    JParserTargets.LINUX64_FFM,
    JParserTargets.MAC64_FFM,
    JParserTargets.MAC_ARM_FFM,
    JParserTargets.WINDOWS64_TEAVM_C,
    JParserTargets.LINUX64_TEAVM_C,
    JParserTargets.MAC64_TEAVM_C,
    JParserTargets.MAC_ARM_TEAVM_C,
    JParserTargets.ANDROID_TEAVM_C
)
val windowsTargetNames = setOf(
    JParserTargets.WINDOWS64_JNI,
    JParserTargets.WINDOWS64_FFM,
    JParserTargets.WINDOWS64_TEAVM_C
)
val linuxTargetNames = setOf(
    JParserTargets.LINUX64_JNI,
    JParserTargets.LINUX64_FFM,
    JParserTargets.LINUX64_TEAVM_C
)
val androidArmV7Target = AndroidTarget.Target.armeabi_v7a

jParser {
    libName.set("box3d")
    modulePrefix.set("")
    modulePath(file(".."))
    moduleBuildSuffix.set("builder")
    moduleBaseSuffix.set("base")
    moduleCoreSuffix.set("core")
    moduleJNISuffix.set("shared/jni")
    moduleFFMSuffix.set("desktop/ffm")
    moduleWebSuffix.set("web/wasm")
    moduleCSuffix.set("shared/c")
    packageName.set("com.github.xpenatan.box3d")
    cppSourcePath(box3dSourceRoot)
    sourceLanguage.set(SourceLanguage.C)
    cStandard.set("c17")

    native {
        dependsOn(":box3d:download:box3d_download_source")
        headerDir(box3dIncludeDir)
        headerDir(box3dPrivateSourceDir)
        headerDir(box3dCustomSourceDir)
        cppInclude(box3dSourcePattern)
        includeDefaultSources.set(false)
        includeCustomSources.set(false)

        jParserTargetNames.forEach { targetName ->
            target(targetName) {
                includeDefaultSources.set(false)
                includeCustomSources.set(false)
                cppInclude(box3dDumpSource)
                if(targetName in windowsTargetNames) {
                    compileFlag("/MP2")
                    compileFlag("/Zm200")
                }
                else {
                    compileFlag("-ffp-contract=off")
                }
                if(targetName in linuxTargetNames) {
                    linkerFlag("-lm")
                }
                if(targetName == JParserTargets.ANDROID_JNI || targetName == JParserTargets.ANDROID_TEAVM_C) {
                    androidTarget(androidArmV7Target) {
                        compileFlag("-DBOX3D_DISABLE_SIMD")
                    }
                }
                if(targetName == JParserTargets.WEB_WASM) {
                    cppExclude(box3dTimerSource)
                    cppInclude(box3dWebTimerSource)
                    // Emscripten 6.0.3's LLVM WebAssembly selector crashes on an
                    // SLP-generated min/max pattern in shape.c. Keep -O3 and explicit
                    // SIMD, but disable automatic SLP until the LLVM fix is released.
                    compileFlag("-fno-slp-vectorize")
                    compileFlag("-msimd128")
                    compileFlag("-msse2")
                    linkerFlag("-msimd128")
                    linkerFlag("-msse2")
                }
            }
        }
    }
}

tasks.matching { it.name == "jParser_build_web_wasm" }.configureEach {
    doLast {
        val generatedWebDir = project.file(
            "../web/wasm/src/main/java/gen/web/com/github/xpenatan/box3d"
        )
        val jsBigInt = "org.teavm.jso.core.JSBigInt"

        fun patchCallback(fileName: String, replacements: List<Pair<String, String>>) {
            val callbackFile = File(generatedWebDir, fileName)
            var generated = callbackFile.readText()
            replacements.forEach { (before, after) ->
                check(generated.contains(before)) {
                    "The generated web callback signature changed in $fileName: $before"
                }
                generated = generated.replace(before, after)
            }
            callbackFile.writeText(generated)
        }

        patchCallback(
            "B3CustomFilterEm.java",
            listOf(
                "public boolean Filter(int shapeIdA, int shapeIdB) {" to
                    "public boolean Filter($jsBigInt shapeIdA, $jsBigInt shapeIdB) {",
                "return internal_Filter(shapeIdA, shapeIdB);" to
                    "return internal_Filter(shapeIdA.longValue(), shapeIdB.longValue());",
                "boolean Filter(int shapeIdA, int shapeIdB);" to
                    "boolean Filter($jsBigInt shapeIdA, $jsBigInt shapeIdB);"
            )
        )
        patchCallback(
            "B3TreeQueryCallbackEm.java",
            listOf(
                "public boolean Query(int proxyId, int userData) {" to
                    "public boolean Query(int proxyId, $jsBigInt userData) {",
                "return internal_Query(proxyId, userData);" to
                    "return internal_Query(proxyId, userData.longValue());",
                "boolean Query(int proxyId, int userData);" to
                    "boolean Query(int proxyId, $jsBigInt userData);"
            )
        )
        patchCallback(
            "B3TreeClosestCallbackEm.java",
            listOf(
                "public float QueryClosest(float distanceSquaredMin, int proxyId, int userData) {" to
                    "public float QueryClosest(float distanceSquaredMin, int proxyId, $jsBigInt userData) {",
                "return internal_QueryClosest(distanceSquaredMin, proxyId, userData);" to
                    "return internal_QueryClosest(distanceSquaredMin, proxyId, userData.longValue());",
                "float QueryClosest(float distanceSquaredMin, int proxyId, int userData);" to
                    "float QueryClosest(float distanceSquaredMin, int proxyId, $jsBigInt userData);"
            )
        )
        patchCallback(
            "B3TreeRayCastCallbackEm.java",
            listOf(
                "public float RayCast(int input_addr, int proxyId, int userData) {" to
                    "public float RayCast(int input_addr, int proxyId, $jsBigInt userData) {",
                "return internal_RayCast(input_addr, proxyId, userData);" to
                    "return internal_RayCast(input_addr, proxyId, userData.longValue());",
                "float RayCast(int input_addr, int proxyId, int userData);" to
                    "float RayCast(int input_addr, int proxyId, $jsBigInt userData);"
            )
        )
        patchCallback(
            "B3TreeBoxCastCallbackEm.java",
            listOf(
                "public float BoxCast(int input_addr, int proxyId, int userData) {" to
                    "public float BoxCast(int input_addr, int proxyId, $jsBigInt userData) {",
                "return internal_BoxCast(input_addr, proxyId, userData);" to
                    "return internal_BoxCast(input_addr, proxyId, userData.longValue());",
                "float BoxCast(int input_addr, int proxyId, int userData);" to
                    "float BoxCast(int input_addr, int proxyId, $jsBigInt userData);"
            )
        )
        patchCallback(
            "B3PreSolveCallbackEm.java",
            listOf(
                "public boolean PreSolve(int shapeIdA, int shapeIdB, int point_addr, int normal_addr) {" to
                    "public boolean PreSolve($jsBigInt shapeIdA, $jsBigInt shapeIdB, int point_addr, int normal_addr) {",
                "return internal_PreSolve(shapeIdA, shapeIdB, point_addr, normal_addr);" to
                    "return internal_PreSolve(shapeIdA.longValue(), shapeIdB.longValue(), point_addr, normal_addr);",
                "boolean PreSolve(int shapeIdA, int shapeIdB, int point_addr, int normal_addr);" to
                    "boolean PreSolve($jsBigInt shapeIdA, $jsBigInt shapeIdB, int point_addr, int normal_addr);"
            )
        )
        patchCallback(
            "B3FrictionCallbackEm.java",
            listOf(
                "public float MixFriction(float frictionA, int userMaterialIdA, float frictionB, int userMaterialIdB) {" to
                    "public float MixFriction(float frictionA, $jsBigInt userMaterialIdA, float frictionB, $jsBigInt userMaterialIdB) {",
                "return internal_MixFriction(frictionA, userMaterialIdA, frictionB, userMaterialIdB);" to
                    "return internal_MixFriction(frictionA, userMaterialIdA.longValue(), frictionB, userMaterialIdB.longValue());",
                "float MixFriction(float frictionA, int userMaterialIdA, float frictionB, int userMaterialIdB);" to
                    "float MixFriction(float frictionA, $jsBigInt userMaterialIdA, float frictionB, $jsBigInt userMaterialIdB);"
            )
        )
        patchCallback(
            "B3RestitutionCallbackEm.java",
            listOf(
                "public float MixRestitution(float restitutionA, int userMaterialIdA, float restitutionB, int userMaterialIdB) {" to
                    "public float MixRestitution(float restitutionA, $jsBigInt userMaterialIdA, float restitutionB, $jsBigInt userMaterialIdB) {",
                "return internal_MixRestitution(restitutionA, userMaterialIdA, restitutionB, userMaterialIdB);" to
                    "return internal_MixRestitution(restitutionA, userMaterialIdA.longValue(), restitutionB, userMaterialIdB.longValue());",
                "float MixRestitution(float restitutionA, int userMaterialIdA, float restitutionB, int userMaterialIdB);" to
                    "float MixRestitution(float restitutionA, $jsBigInt userMaterialIdA, float restitutionB, $jsBigInt userMaterialIdB);"
            )
        )
        patchCallback(
            "B3OverlapResultCallbackEm.java",
            listOf(
                "public boolean ReportShape(int shapeId) {" to
                    "public boolean ReportShape($jsBigInt shapeId) {",
                "return internal_ReportShape(shapeId);" to
                    "return internal_ReportShape(shapeId.longValue());",
                "boolean ReportShape(int shapeId);" to
                    "boolean ReportShape($jsBigInt shapeId);"
            )
        )
        patchCallback(
            "B3MoverFilterCallbackEm.java",
            listOf(
                "public boolean Filter(int shapeId) {" to
                    "public boolean Filter($jsBigInt shapeId) {",
                "return internal_Filter(shapeId);" to
                    "return internal_Filter(shapeId.longValue());",
                "boolean Filter(int shapeId);" to
                    "boolean Filter($jsBigInt shapeId);"
            )
        )
        patchCallback(
            "B3PlaneResultCallbackEm.java",
            listOf(
                "public boolean ReportPlanes(int shapeId, int collision_addr) {" to
                    "public boolean ReportPlanes($jsBigInt shapeId, int collision_addr) {",
                "return internal_ReportPlanes(shapeId, collision_addr);" to
                    "return internal_ReportPlanes(shapeId.longValue(), collision_addr);",
                "boolean ReportPlanes(int shapeId, int collision_addr);" to
                    "boolean ReportPlanes($jsBigInt shapeId, int collision_addr);"
            )
        )
        patchCallback(
            "B3AllocatorEm.java",
            listOf(
                "public long Allocate(int size, int alignment) {" to
                    "public int Allocate(int size, int alignment) {",
                "return internal_Allocate(size, alignment);" to
                    "return (int)internal_Allocate(size, alignment);",
                "public void Free(int address) {" to
                    "public void Free($jsBigInt address) {",
                "internal_Free(address);" to
                    "internal_Free(address.longValue());",
                "long Allocate(int size, int alignment);" to
                    "int Allocate(int size, int alignment);",
                "void Free(int address);" to
                    "void Free($jsBigInt address);"
            )
        )
    }
}

val repairGeneratedTaskSchedulerWrappers = tasks.register("repairGeneratedTaskSchedulerWrappers") {
    group = "jParser"
    description = "Repairs generated task callback wrappers after generation, including failed native builds."
    doLast {
        patchGeneratedTaskSchedulerWrappers()
    }
}

tasks.matching { it.name.startsWith("jParser_build_") }.configureEach {
    dependsOn(verifyBox3dApiCoverage)
    finalizedBy(repairGeneratedTaskSchedulerWrappers)
}

tasks.named("check") {
    dependsOn(verifyBox3dApiCoverage)
}
