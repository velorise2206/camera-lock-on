plugins {
	id("net.neoforged.moddev")
}

version = "${property("mod_version")}+neoforge-${findProperty("minecraft_label") ?: sc.current.version}"
group = property("mod_group") as String
base.archivesName = "camera-lock-on"

neoForge {
	version = property("neoforge_version") as String
	addModdingDependenciesTo(sourceSets.test.get())
	mods {
		register("camera_lockon") { sourceSet(sourceSets.main.get()) }
	}
	runs {
		register("client") {
			client()
			gameDirectory = project.file("run")
			loadedMods = listOf(mods["camera_lockon"])
		}
	}
}

apply(from = rootProject.file("gradle/common.gradle.kts"))

sourceSets.configureEach {
	java.exclude(
		"com/velorise/cameralockon/ModMenuIntegration.java",
		"com/velorise/cameralockon/ForgeClientEvents.java",
	)
}

tasks.withType<ProcessResources>().configureEach {
	exclude("fabric.mod.json", "META-INF/mods.toml")
}
