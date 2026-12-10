plugins {
    id("net.minecraftforge.gradle") version "[7.0.17,8)"
    id("me.modmuss50.mod-publish-plugin") version "1.1.0"
}

base {
    archivesName = "${property("mod.id")}"
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:${property("minecraft.version")}-${property("api.version")}"))
    annotationProcessor("net.minecraftforge:eventbus-validator:7.0.1")
    annotationProcessor("org.spongepowered:mixin:0.8.7:processor")
}

sourceSets {
    main {
        resources.srcDir(project.file("src/generated/resources"))
    }
}

minecraft {
    accessTransformers = files(project.file("src/main/resources/META-INF/accesstransformer.cfg").absolutePath)

    runs {
        configureEach {
            workingDir.convention(layout.projectDirectory.dir("run"))
            args("--mixin.config", "${property("mod.id")}.mixins.json")

            mods {
                create("${property("mod.id")}") {
                    source(sourceSets.main.get())
                }
            }
        }

        register("data") {
            args(
                "--all",
                "--mod", "${property("mod.id")}",
                "--output", project.file("src/generated/resources").absolutePath,
                "--existing", project.file("src/main/resources").absolutePath
            )
        }
    }
}

val requiredJava = JavaVersion.VERSION_25

java {
    withSourcesJar()

    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    version = "forge-${property("minecraft.version")}-${property("mod.version")}"
    group = "${property("mod.group")}"
}

tasks {
    processResources {
        val props = mapOf(
            "java_version" to project.property("java.version"),
            "minecraft_version" to project.property("minecraft.version"),
            "minecraft_version_range" to project.property("minecraft.version_range"),
            "api_version" to project.property("api.version"),
            "api_version_range" to project.property("api.version_range"),
            "loader_version" to project.property("loader.version"),
            "loader_version_range" to project.property("loader.version_range"),
            "mod_id" to project.property("mod.id"),
            "mod_name" to project.property("mod.name"),
            "mod_version" to project.property("mod.version"),
            "mod_author" to project.property("mod.author"),
            "mod_group" to project.property("mod.group"),
            "mod_description" to project.property("mod.description"),
            "mod_license" to project.property("mod.license")
        )
        inputs.properties(props)

        filesMatching(listOf("META-INF/mods.toml")) {
            expand(props)
        }
    }

    listOf("jar", "sourcesJar").forEach { name ->
        named<Jar>(name) {
            exclude(".cache")
            from(rootProject.file("LICENSE"))

            manifest {
                attributes["MixinConfigs"] = "${project.property("mod.id")}.mixins.json"
            }
        }
    }
}

val exportJar = tasks.named<org.gradle.jvm.tasks.Jar>("jar").get().archiveFile
val exportSourcesJar = tasks.named<org.gradle.jvm.tasks.Jar>("sourcesJar").get().archiveFile

val TaskContainer.buildAndCollect by tasks.registering(Copy::class) {
    group = "build"
    from(exportJar)
    from(exportSourcesJar) {
        into("sources")
    }
    into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
    dependsOn("build")
}

publishMods {
    dryRun = rootProject.extra["isDryRun"] as Boolean

    file = exportJar
    displayName = "${property("mod.name")} ${property("mod.version")} (Forge ${property("minecraft.version")})"
    version = "Forge-${property("minecraft.version")}-${property("mod.version")}"
    changelog = rootProject.file("CHANGELOG.md").readText()
    type = STABLE
    modLoaders.add("forge")

    modrinth {
        accessToken = providers.environmentVariable("MODRINTH_TOKEN")
        projectId = "${property("publish.modrinth.id")}"

        minecraftVersions.addAll(property("publish.version_range").toString().split(' '))

        announcementTitle = "Download from Modrinth"
    }

    curseforge {
        accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
        projectId = "${property("publish.curseforge.id")}"

        clientRequired = true
        serverRequired = false
        javaVersions.add(requiredJava)
        minecraftVersions.addAll(property("publish.version_range").toString().split(' '))

        projectSlug = "${property("mod.id")}"
        announcementTitle = "Download from CurseForge"
    }

    github {
        accessToken = providers.environmentVariable("GITHUB_TOKEN")
        repository = "${property("mod.author")}/${property("mod.name")}"

        additionalFiles.from(exportSourcesJar)
        displayName = "${property("mod.version")}"
        version = "${property("mod.version")}"
        tagName = "${property("mod.version")}"
        commitish = "master"

        allowEmptyFiles = true

        announcementTitle = "Download from GitHub"
    }

    discord {
        webhookUrl = providers.environmentVariable("DISCORD_WEBHOOK")
        dryRunWebhookUrl = providers.environmentVariable("DISCORD_WEBHOOK_DRY_RUN")

        content = changelog.map { "# Check out ${project.property("mod.name")} ${project.property("mod.version")}!\n" + it}

        username = "suikabot"

        style {
            look = "MODERN"
            thumbnailUrl = "https://cdn.modrinth.com/data/${project.property("publish.modrinth.id")}/icon.png"
        }
    }
}