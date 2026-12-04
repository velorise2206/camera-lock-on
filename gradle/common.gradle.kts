val targetJavaVer = (project.property("java_version") as String).toInt()
val mcVer = project.property("minecraft_version").toString()
val minLoaderVersion = project.findProperty("min_loader_version")?.toString() ?: project.property("loader_version").toString()
val packFormat = if (mcVer == "1.20.1") "15" else "34"
val neoforgeIconKey = if (mcVer in setOf("26.2", "26.3", "26.4") || mcVer.startsWith("26.4-")) "iconFile" else "logoFile"
val isForge = project.name.endsWith("-forge")
// Forge 26.x bundles mixin-0.8.7 whose CompatibilityLevel enum maxes out at JAVA_21.
val mixinJavaLevel = if (isForge && targetJavaVer >= 25) "JAVA_21" else "JAVA_$targetJavaVer"

val resourceProps = mapOf(
	"mod_id" to project.property("mod_id").toString(),
	"mod_name" to project.property("mod_name").toString(),
	"mod_version" to project.property("mod_version").toString(),
	"mod_license" to project.property("mod_license").toString(),
	"mod_authors" to project.property("mod_authors").toString(),
	"mod_description" to project.property("mod_description").toString(),
	"minecraft_version" to mcVer,
	"minecraft_version_range" to (project.findProperty("minecraft_version_range")?.toString() ?: project.property("minecraft_dep").toString()),
	"minecraft_dep" to (project.findProperty("minecraft_dep")?.toString() ?: mcVer),
	"loader_version" to project.property("loader_version").toString(),
	"min_loader_version" to minLoaderVersion,
	"loader_version_range" to (project.findProperty("loader_version_range")?.toString() ?: "[4,)"),
	"java_version" to targetJavaVer.toString(),
	"java_compatibility_level" to mixinJavaLevel,
	"pack_format" to packFormat,
	"neoforge_icon_key" to neoforgeIconKey,
) + listOfNotNull(
	project.findProperty("neo_version_range")?.let { "neo_version_range" to it.toString() },
	project.findProperty("forge_version_range")?.let { "forge_version_range" to it.toString() },
)

tasks.named<ProcessResources>("processResources") {
	val props = resourceProps
	inputs.properties(props)
	inputs.property("mcVer", mcVer)
	inputs.property("isForge", isForge)
	filesMatching(listOf(
		"fabric.mod.json",
		"pack.mcmeta",
		"META-INF/neoforge.mods.toml",
		"META-INF/mods.toml",
		"camera_lockon.mixins.json",
	)) {
		expand(props)
	}
	doLast {
		val mixinsFile = destinationDir.resolve("camera_lockon.mixins.json")
		if (mixinsFile.isFile) {
			val clientMixins = mutableListOf("CameraPositionMixin", "EntityOutlineMixin")
			if (!(isForge && mcVer == "1.20.1")) {
				clientMixins.add("GameRendererMixin")
				clientMixins.add("MouseHandlerMixin")
			}
			if ((mcVer == "1.20.1" || mcVer == "1.21.1") && !(isForge && mcVer == "1.20.1")) {
				clientMixins.add("KeyboardHandlerMixin")
			}
			val refmapLine = if (isForge && mcVer == "1.20.1") "  \"refmap\": \"camera_lockon.refmap.json\",\n" else ""
			val clientJson = clientMixins.joinToString(",\n") { "    \"$it\"" }
			mixinsFile.writeText(
				"{\n" +
					"  \"required\": true,\n" +
					"  \"minVersion\": \"0.8\",\n" +
					"  \"package\": \"com.velorise.cameralockon.mixin\",\n" +
					"  \"compatibilityLevel\": \"$mixinJavaLevel\",\n" +
					refmapLine +
					"  \"client\": [\n" +
					"$clientJson\n" +
					"  ],\n" +
					"  \"injectors\": {\n" +
					"    \"defaultRequire\": 1\n" +
					"  }\n" +
					"}\n",
				Charsets.UTF_8
			)
		}
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release.set(targetJavaVer)
	options.encoding = "UTF-8"
	options.compilerArgs.addAll(listOf("-Xmaxerrs", "5000"))
}

val javaToolchains = project.extensions.getByType(JavaToolchainService::class.java)
tasks.withType<JavaExec>().configureEach {
	javaLauncher.set(javaToolchains.launcherFor {
		languageVersion.set(JavaLanguageVersion.of(targetJavaVer))
	})
}

configure<JavaPluginExtension> {
	withSourcesJar()
	sourceCompatibility = JavaVersion.toVersion(targetJavaVer)
	targetCompatibility = JavaVersion.toVersion(targetJavaVer)
}

dependencies {
	"testImplementation"("org.junit.jupiter:junit-jupiter:5.11.4")
	"testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test>().configureEach {
	useJUnitPlatform()
	javaLauncher.set(javaToolchains.launcherFor {
		languageVersion.set(JavaLanguageVersion.of(targetJavaVer))
	})
}
