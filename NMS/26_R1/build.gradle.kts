plugins {
    id("java")
}

// JDK 25 reads the 26.x server classes. Keep the root project's Java 17 output for older Paper remappers.
configure<JavaPluginExtension> {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

dependencies {
    val spigot = "org.spigotmc:spigot:26.4.1-R0.1-SNAPSHOT"
    compileOnly("org.jetbrains:annotations:22.0.0")
    compileOnly(spigot)

    implementation(project(":API"))

    testImplementation("junit:junit:4.13.1")
    testImplementation(spigot) {
        // Packet tests only need Spigot's compile dependencies.
        attributes { attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_API)) }
    }
}

tasks.test {
    // Minecraft writes logs when the tests bootstrap its metadata serializers.
    workingDir = temporaryDir
}
