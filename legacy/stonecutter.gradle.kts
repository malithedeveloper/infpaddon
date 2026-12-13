stonecutter active "1.12.2-forge"

stonecutter parameters {
    properties { tags(current.version) }
    // Forge 1.7.10 still had its loader under the old cpw package.
    replacements.string(current.parsed < "1.8") { replace("net.minecraftforge.fml.", "cpw.mods.fml.") }
    // Names the mappings changed, as in the port's legacy build.
    replacements.regex(current.parsed < "1.12") { replace("\\bsetTranslationKey\\(", "setUnlocalizedName("); reverse("(?!)", "") }
    replacements.regex(current.parsed < "1.11") { replace("\\.getWorld\\(", ".worldServerForDimension("); reverse("(?!)", "") }
    replacements.regex(current.parsed < "1.10") { replace("\\.spawnEntity\\(", ".spawnEntityInWorld("); reverse("(?!)", "") }
    replacements.regex(current.parsed < "1.11") { replace("\\(EntityItem\\) (\\w+)\\)\\.getItem\\(\\)", "(EntityItem) $1).getEntityItem()"); reverse("(?!)", "") }
    replacements.regex(current.parsed < "1.9") { replace("\\bCreativeTabs\\.TOOLS\\b", "CreativeTabs.tabTools"); reverse("(?!)", "") }
    replacements.regex(current.parsed < "1.9") { replace("net\\.minecraft\\.util\\.math\\.", "net.minecraft.util."); reverse("(?!)", "") }
    // Forge 1.7.10 posts the events of its loader, ticks among them, on a bus of their own.
    replacements.regex(current.parsed < "1.8") {
        replace("\\bMinecraftForge\\.EVENT_BUS\\.register\\(", "cpw.mods.fml.common.FMLCommonHandler.instance().bus().register("); reverse("(?!)", "")
    }
    // Their blocks and items were named in lower case.
    for (name in listOf("Blocks.PORTAL", "Blocks.OBSIDIAN", "Blocks.AIR", "Items.WRITABLE_BOOK", "Items.IRON_INGOT", "Items.FLINT", "Items.ENDER_PEARL")) {
        replacements.regex(current.parsed < "1.9") { replace("\\b" + Regex.escape(name) + "\\b", name.lowercase().replaceFirstChar { it.uppercase() }); reverse("(?!)", "") }
    }
}

// One folder with every release jar, next to the main build's.
tasks.register<Copy>("collectJars") {
    for (node in subprojects) {
        dependsOn("${node.path}:build")
        // Unimined also leaves a "-dev" jar with readable names next to the release jar; that one is not for players.
        from(node.layout.buildDirectory.dir("libs")) {
            include("infiniteportalsfixes-forge-*.jar")
            exclude("*-dev.jar")
        }
    }
    into(layout.projectDirectory.dir("../build/release"))
}
