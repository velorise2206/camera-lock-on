plugins {
	id("java-library")
	id("net.minecraftforge.gradle")
}

version = "${property("mod_version")}+forge-${findProperty("minecraft_label") ?: sc.current.version}"
group = property("mod_group") as String
base.archivesName = "camera-lock-on"

repositories {
	minecraft.mavenizer(repositories)
	maven(fg.forgeMaven)
	maven(fg.minecraftLibsMaven)
	mavenCentral()
}

minecraft {
	mappings("official", property("minecraft_version").toString())
	runs {
		configureEach {
			workingDir.set(project.file("run"))
			mods {
				register("camera_lockon") {
					source(sourceSets.main.get())
				}
			}
		}
		register("client") {
			args("-mixin.config=camera_lockon.mixins.json")
		}
	}
}

dependencies {
	implementation(minecraft.dependency("net.minecraftforge:forge:${property("minecraft_version")}-${property("forge_version")}"))
}

tasks.named<Jar>("jar") {
	manifest.attributes("MixinConfigs" to "camera_lockon.mixins.json")
}

apply(from = rootProject.file("gradle/common.gradle.kts"))

sourceSets.configureEach {
	java.exclude(
		"com/velorise/cameralockon/ModMenuIntegration.java",
		"com/velorise/cameralockon/NeoForgeClientEvents.java",
	)
	val dir = layout.buildDirectory.dir("sourcesSets/$name")
	output.setResourcesDir(dir.get().asFile)
	java.destinationDirectory.set(dir)
}

tasks.named<ProcessResources>("processResources") {
	exclude("fabric.mod.json", "META-INF/neoforge.mods.toml")
	mustRunAfter(tasks.named("compileJava"))
	doNotTrackState("Shares output directory with compileJava for ForgeGradle 7")
}
