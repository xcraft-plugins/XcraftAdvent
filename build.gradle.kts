import com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask
import org.gradle.api.tasks.testing.logging.TestLogEvent
import fr.il_totore.manadrop.Permission
import de.groovybyte.spigot.xcraftadvent.PluginConstants as BuildPluginConstants
import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.ErrorProneOptions
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.tasks.Jar

plugins {
    java
    alias(libs.plugins.spigot.manadrop)

    alias(libs.plugins.versions.updater)
    alias(libs.plugins.errorprone)
    idea
}

val packageRoot = "de.groovybyte.spigot.xcraftadvent"
group = packageRoot
version = "2.1.0"

repositories {
    mavenCentral()
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    mavenLocal()
}

// PluginConstants lives in src/main/java for runtime use.
// The build script uses the same literal values via buildSrc constants
// (kept in sync manually — see buildSrc/PluginConstants.java).

dependencies {
    compileOnly(libs.spigot)

    compileOnly(libs.google.guava)
    compileOnly(libs.apache.commons.lang3)

    implementation(libs.jspecify)

    errorprone(libs.error.prone.core)
    errorprone(libs.nullaway)

    // spigot is compileOnly for the plugin jar, but the tests need the API
    testImplementation(libs.spigot)

    testImplementation(platform(libs.junit.platform))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockito.core)
    testRuntimeOnly(libs.junit.launcher)
}

tasks {
    spigot {
        desc {
            // Reverted to match the released 2.0.0-alpha2 JAR metadata
            authors("ShirleyNekoDev")
            description("Advent calendar plugin.")

            main("de.groovybyte.spigot.xcraftadvent.XcraftAdvent")
            // valid api-versions are 1.13 up to the running server version
            // (see the PaperMC plugin.yml docs); 26.3 matches the spigot-api
            apiVersion("26.3")

            command {
                named(BuildPluginConstants.COMMAND_LABEL)
                aliases(*BuildPluginConstants.COMMAND_ALIASES)
                description(BuildPluginConstants.COMMAND_DESCRIPTION)
                usage(BuildPluginConstants.COMMAND_USAGE)
                // Backward compatibility: the 2.0.0-alpha2 JAR used "calendar.ownAndShow"
                // as the command permission. Existing servers may have granted this exact
                // node via LuckPerms or similar. At runtime, the plugin checks both
                // calendar.own AND calendar.show individually (see CalendarCommandExecutor).
                permission(BuildPluginConstants.PERMISSION_OWN_AND_SHOW)
            }

            // Combined permission for backward compatibility with 2.0.0-alpha2 JAR.
            // Acts as an alternative to having both calendar.own AND calendar.show.
            permission {
                named(BuildPluginConstants.PERMISSION_OWN_AND_SHOW)
                description("Kombinierte Berechtigung für Kalender-Zugriff (Rückwartkompatibilität)")
                defaultType(Permission.DefaultType.DENY_PLAYER)
            }

            permission {
                named(BuildPluginConstants.PERMISSION_OWN_CALENDAR)
                description(BuildPluginConstants.PERMISSION_OWN_CALENDAR_DESCRIPTION)
                defaultType(Permission.DefaultType.GRANT_PLAYER)
            }

            permission {
                named(BuildPluginConstants.PERMISSION_SHOW_CALENDAR)
                description(BuildPluginConstants.PERMISSION_SHOW_CALENDAR_DESCRIPTION)
                defaultType(Permission.DefaultType.GRANT_PLAYER)
            }

            permission {
                named(BuildPluginConstants.PERMISSION_OPEN_CALENDAR_DOORS)
                description(BuildPluginConstants.PERMISSION_OPEN_CALENDAR_DOORS_DESCRIPTION)
                defaultType(Permission.DefaultType.GRANT_OP)
            }
        }
    }

    buildTools {
        versions("26.3")
        workDir = projectDir.resolve("server/")
    }

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    named<Jar>("jar") {
        dependsOn("spigotPlugin")
        from(rootProject.file("CHANGELOG.md"))
    }

    withType<JavaCompile>().configureEach {
        (options as ExtensionAware).extensions.configure(ErrorProneOptions::class.java) {
            check("NullAway", CheckSeverity.ERROR)
            option("NullAway:AnnotatedPackages", packageRoot)
            option("NullAway:JSpecifyMode", "true")
        }
    }

    withType<DependencyUpdatesTask> {
        gradleReleaseChannel = "current"
    }

    test {
        useJUnitPlatform()
        val mockitoCore = configurations.testRuntimeClasspath.get().files
            .single { it.name.startsWith("mockito-core-") }
        jvmArgs("-javaagent:${mockitoCore.absolutePath}")

        testLogging {
            showStandardStreams = true
            events(
                TestLogEvent.PASSED,
                TestLogEvent.SKIPPED,
                TestLogEvent.FAILED
            )
        }
    }
}

idea {
    module {
        isDownloadJavadoc = true
        isDownloadSources = true
    }
}
