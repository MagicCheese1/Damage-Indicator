plugins {
    java
    id("com.gradleup.shadow") version "9.3.0"
    id("net.minecrell.plugin-yml.bukkit") version "0.5.3" // Generates plugin.yml
}

dependencies {
    implementation("com.tchristofferson:ConfigUpdater:2.2")
    compileOnly("org.jetbrains:annotations:22.0.0")
    compileOnly("org.spigotmc:spigot-api:1.17.1-R0.1-SNAPSHOT")
    implementation(project(":API"))
    implementation(project(":NMS:1_17_R1"))
    implementation(project(":NMS:1_18_R1"))
    implementation(project(":NMS:1_19_R1"))
    implementation(project(":NMS:1_19_R2"))
    implementation(project(":NMS:1_19_R3"))
    implementation(project(":NMS:1_20_R1"))
    implementation(project(":NMS:1_20_R2"))
    implementation(project(":NMS:1_20_R3"))
    implementation(project(":NMS:1_20_R4"))
    implementation(project(":NMS:1_21_R1"))
    implementation(project(":NMS:1_21_R2"))
    implementation(project(":NMS:1_21_R3"))
    implementation(project(":NMS:1_21_R4"))
    implementation(project(":NMS:1_21_R5"))
    implementation(project(":NMS:1_21_R6"))
    implementation(project(":NMS:1_21_R7"))
    implementation(project(":NMS:26_R1"))


    testImplementation("junit:junit:4.13.1")
    testImplementation("org.spigotmc:spigot-api:1.17.1-R0.1-SNAPSHOT")
}
tasks {
    test {
        useJUnit()
    }
    shadowJar {
        // The NMS modules rewrite their jar in place (Mojang -> Spigot names) with their "remap" task.
        // Without this the jars could be bundled before being remapped, breaking the plugin on Spigot.
        rootProject.subprojects.filter { it.path.startsWith(":NMS:") }.forEach { nms ->
            dependsOn(nms.tasks.matching { it.name == "remap" })
        }
        relocate("com.tchristofferson.ConfigUpdater", "io.github.magiccheese1.damageindicator.ConfigUpdater")
    }
    build {
        dependsOn(shadowJar)
    }
}

bukkit {
    main = "io.github.magiccheese1.damageindicator.DamageIndicatorImpl"
    apiVersion = "1.17"
    commands {
        register("damageindicator") {
            description = "Reload"
            permission = "Damageindicator.admin"
        }
    }
}
