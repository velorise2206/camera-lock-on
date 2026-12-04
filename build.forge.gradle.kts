plugins {
	id("net.neoforged.moddev.legacyforge")
}

version = "${property("mod_version")}+forge-${findProperty("minecraft_label") ?: sc.current.version}"
group = property("mod_group") as String
base.archivesName = "camera-lock-on"

val main = sourceSets.main.get()

legacyForge {
	version = "${property("minecraft_version")}-${property("forge_version")}"
	addModdingDependenciesTo(sourceSets.test.get())
	mods {
		register("camera_lockon") { sourceSet(main) }
	}
	runs {
		register("client") {
			client()
			gameDirectory = project.file("run")
			loadedMods = listOf(mods["camera_lockon"])
			programArguments.addAll("--mixin.config", "camera_lockon.mixins.json")
		}
	}
}

mixin {
	add(main, "camera_lockon.refmap.json")
	config("camera_lockon.mixins.json")
}

tasks.named<Jar>("jar") {
	manifest.attributes("MixinConfigs" to "camera_lockon.mixins.json")
}

dependencies {
	annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
}

apply(from = rootProject.file("gradle/common.gradle.kts"))

sourceSets.configureEach {
	java.exclude(
		"com/velorise/cameralockon/ModMenuIntegration.java",
		"com/velorise/cameralockon/NeoForgeClientEvents.java",
		"com/velorise/cameralockon/mixin/GameRendererMixin.java",
		"com/velorise/cameralockon/mixin/MouseHandlerMixin.java",
		"com/velorise/cameralockon/mixin/KeyboardHandlerMixin.java",
	)
}

tasks.withType<ProcessResources>().configureEach {
	exclude("fabric.mod.json", "META-INF/neoforge.mods.toml")
}
