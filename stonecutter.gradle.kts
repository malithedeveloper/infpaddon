stonecutter active "1.21.4-fabric"

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)
    properties { tags(version, loader) }
    constants { match(loader, "fabric", "forge", "neoforge") }
    // Each loader's entry points live in a package of their own and are left out of the other builds.
    for (other in listOf("fabric", "forge", "neoforge")) files.disable(loader != other, "com/malidev/infiniteportalsfixes/$other/")
    replacements.string(current.parsed >= "1.21.11") { replace("ResourceLocation", "Identifier") }
    // The port's way of writing for older games, for the few calls the addon shares with it. The reverse patterns
    // match nothing in the sources, which are written for a newer game.
    // Before 1.19.3 Registry held both the built-in registries and the keys of all registries.
    replacements.regex(current.parsed < "1.19.3") {
        replace("import net\\.minecraft\\.core\\.registries\\.(BuiltInRegistries|Registries);", "import net.minecraft.core.Registry;")
        reverse("(?!)", "")
    }
    replacements.regex(current.parsed < "1.19.3") {
        replace("\\bBuiltInRegistries\\.", "Registry.")
        reverse("(?!)", "")
    }
    replacements.regex(current.parsed >= "1.16" && current.parsed < "1.19.3") {
        replace("\\bRegistries\\.([A-Z_]+)", "Registry.\$1_REGISTRY")
        reverse("(?!)", "")
    }
    // Before 1.16 registries had no keys and the game's own levels were found through their dimension types.
    replacements.regex(current.parsed < "1.16") {
        replace("\\bRegistries\\.([A-Z_]+)", "Registry.\$1")
        reverse("(?!)", "")
    }
    replacements.regex(current.parsed < "1.16") {
        replace("import net\\.minecraft\\.world\\.item\\.context\\.UseOnContext;", "import net.minecraft.world.item.UseOnContext;")
        reverse("(?!)", "")
    }
    replacements.regex(current.parsed < "1.15") {
        replace("\\bnet\\.minecraft\\.nbt\\.StringTag\\.valueOf\\(", "new net.minecraft.nbt.StringTag(")
        reverse("(?!)", "")
    }
    replacements.regex(current.parsed < "1.16") {
        replace("\\.overworld\\(\\)", ".getLevel(net.minecraft.world.level.dimension.DimensionType.OVERWORLD)")
        reverse("(?!)", "")
    }
    replacements.regex(current.parsed < "1.16") {
        replace("\\.is\\((Blocks\\.\\w+|NeitherPortalBlock\\.BLOCK)\\)", ".getBlock().equals(\$1)")
        reverse("(?!)", "")
    }
    // Fabric's client game test API names the client's world a level in 26.1 and calls it the connection from 26.2.
    replacements.string(current.parsed >= "26.1" && current.parsed < "26.2") { replace("getClientWorld()", "getClientLevel()") }
    replacements.string(current.parsed >= "26.2") { replace("getClientWorld()", "getConnection()") }
    // 26.4 only takes command arguments of its own; Brigadier's string argument is wrapped in StringArgument.
    replacements.string(current.parsed >= "26.4") { replace("com.mojang.brigadier.arguments.StringArgumentType", "net.minecraft.commands.arguments.StringArgument") }
    replacements.string(current.parsed >= "26.4") { replace("StringArgumentType.", "StringArgument.") }
    // 26.4 drops the named permission checks of Commands; the gamemaster one is a check of the permission itself.
    replacements.string(current.parsed >= "26.4") {
        replace("Commands.LEVEL_GAMEMASTERS", "new net.minecraft.server.permissions.PermissionCheck.Require(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)")
    }
}

// One folder with every release jar, ready to upload.
tasks.register<Copy>("collectJars") {
    val version = providers.gradleProperty("mod_version").get()
    for (node in subprojects) {
        dependsOn("${node.path}:build")
        from(node.layout.buildDirectory.dir("libs")) { include("infiniteportalsfixes-*-$version.jar") }
    }
    into(layout.buildDirectory.dir("release"))
}
