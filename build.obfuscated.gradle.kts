plugins {
	id("net.fabricmc.fabric-loom-remap")
}

version = "${property("mod_version")}+fabric-${sc.current.version}"
group = property("mod_group") as String
base.archivesName = "camera-lock-on"

repositories {
	maven("https://maven.terraformersmc.com/releases/") { name = "TerraformersMC" }
}

loom {
	mods {
		register("camera_lockon") {
			sourceSet(sourceSets.main.get())
		}
	}
	runs {
		named("client") {
			ideConfigGenerated(true)
			runDir("run")
		}
	}
}

dependencies {
	minecraft("com.mojang:minecraft:${property("minecraft_version")}")
	mappings(loom.officialMojangMappings())
	modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")
	modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
	modCompileOnly("com.terraformersmc:modmenu:${property("modmenu_version")}")
}

apply(from = rootProject.file("gradle/common.gradle.kts"))

tasks.named<ProcessResources>("processResources") {
	exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml")
}

sourceSets.configureEach {
	java.exclude(
		"com/velorise/cameralockon/ForgeClientEvents.java",
		"com/velorise/cameralockon/NeoForgeClientEvents.java",
	)
}
