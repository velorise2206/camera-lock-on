plugins {
	id("dev.kikugie.stonecutter")
	id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT" apply false
	id("net.fabricmc.fabric-loom-remap") version "1.19-SNAPSHOT" apply false
	id("net.neoforged.moddev") version "2.0.148" apply false
	id("net.neoforged.moddev.legacyforge") version "2.0.148" apply false
	id("net.minecraftforge.gradle") version "7.0.40" apply false
}

// Keep active version at 26.3 (one-way renames below translate 26.3 -> older versions).
stonecutter active "26.3"

stonecutter parameters {
	val loader = when {
		current.project.endsWith("-neoforge") -> "neoforge"
		current.project.endsWith("-forge") -> "forge"
		else -> "fabric"
	}
	constants.match(loader, "fabric", "neoforge", "forge")

	// One-way API renames from 26.3 -> older versions
	val before263 = listOf(
		"\\.keycode\\(\\)" to ".scancode()",
	)

	val before262 = listOf(
		"\\.gui\\.setScreen\\(" to ".setScreen(",
		"\\.gui\\.screen\\(\\)" to ".screen",
		"\\.mainCamera\\(\\)" to ".getMainCamera()",
		"\\bEntityTypes\\.([A-Z][A-Z0-9_]*)" to "EntityType.$1",
		"import net\\.minecraft\\.world\\.entity\\.EntityTypes;" to "import net.minecraft.world.entity.EntityType;",
	)

	val before261 = listOf(
		"\\bGuiGraphicsExtractor\\b" to "GuiGraphics",
		"\\bextractRenderState\\(" to "render(",
		"\\bextractBackground\\(" to "renderBackground(",
		"\\b(guiGraphics|graphics)\\.text\\(" to "$1.drawString(",
		"\\b(guiGraphics|graphics)\\.centeredText\\(" to "$1.drawCenteredString(",
		"\\b(guiGraphics|graphics)\\.outline\\(" to "$1.renderOutline(",
	)

	val before1_21_11 = listOf(
		"\\bIdentifier\\b" to "ResourceLocation",
		"net\\.minecraft\\.world\\.entity\\.projectile\\.arrow\\.AbstractArrow" to "net.minecraft.world.entity.projectile.AbstractArrow",
		"(BuiltInRegistries\\.[A-Z_]+)\\.getValue\\(" to "$1.get(",
	)

	for ((renamedIn, renames) in listOf(
		"26.3" to before263,
		"26.2" to before262,
		"26.1" to before261,
		"1.21.11" to before1_21_11,
	)) {
		for ((pattern, older) in renames) {
			replacements.regex(current.parsed < renamedIn) {
				replace(pattern, older, "(?!)", "never")
			}
		}
	}

	// Forward API renames for 26.4+
	replacements.regex(current.parsed >= "26.4") {
		replace("net\\.minecraft\\.client\\.renderer\\.RenderPipelines\\.GUI_TEXTURED", "net.minecraft.client.gui.GuiPipeline.TEXTURED", "(?!)", "never")
		replace("\\bMth\\.clamp\\(", "Math.clamp(", "(?!)", "never")
	}
}

if (gradle.startParameter.taskNames.any { "active project" in it }) evaluationDependsOnChildren()
