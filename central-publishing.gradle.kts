import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.publish.maven.tasks.PublishToMavenRepository
import org.gradle.plugins.signing.SigningExtension

val publishing = extensions.getByType<PublishingExtension>()
val sourceUrl = "https://github.com/tabidachinokaze/units-kotlin"

tasks.withType<Jar>().configureEach {
    from("LICENSE") { into("META-INF") }
}

publishing.publications.withType<MavenPublication>().configureEach {
    val publicationName = name
    val moduleName = artifactId
    val guide = tasks.register<Jar>("${publicationName}DocumentationJar") {
        archiveBaseName.set(moduleName)
        archiveClassifier.set("javadoc")
        destinationDirectory.set(layout.buildDirectory.dir("publication-docs/$publicationName"))
        from("README.md", "README.zh-CN.md")
    }
    artifact(guide)

    pom {
        name.set("units-kotlin")
        description.set("Type-safe units, exact conversions, and dimensional arithmetic for Kotlin Multiplatform.")
        url.set(sourceUrl)
        licenses {
            license {
                name.set("Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("tabidachinokaze")
                name.set("tabidachinokaze")
                url.set("https://github.com/tabidachinokaze")
            }
        }
        scm {
            url.set(sourceUrl)
            connection.set("scm:git:$sourceUrl.git")
            developerConnection.set("scm:git:ssh://git@github.com/tabidachinokaze/units-kotlin.git")
        }
    }
}

// Opt in so local publication and tests also work on machines without a signing key.
val centralRelease = providers.gradleProperty("centralRelease")
    .map { it.isEmpty() || it.toBooleanStrict() }
    .orElse(false).get()
val repositoryDir = layout.buildDirectory.dir("central-repository")

if (centralRelease) {
    val stageCentral = tasks.register<Sync>("stageCentralPublication") {
        group = "publishing"
        description = "Stages the signed multiplatform release for the Sonatype Central publishing plugin."
        into(layout.buildDirectory.dir("central-staging"))
        from(repositoryDir)
        dependsOn("publishAllPublicationsToCentralStagingRepository")
    }
    require(!version.toString().endsWith("-SNAPSHOT")) { "Use a release version for the Central Portal bundle." }
    val key = providers.gradleProperty("signingKey").orNull
        ?: providers.gradleProperty("signingKeyFile").orNull?.let { file(it).readText() }
    require(!key.isNullOrBlank()) { "Set signingKeyFile or signingKey for a signed Central release." }
    extensions.configure<SigningExtension> {
        useInMemoryPgpKeys(
            providers.gradleProperty("signingKeyId").orNull,
            key,
            providers.gradleProperty("signingPassword").orElse("").get(),
        )
        sign(publishing.publications)
    }

    publishing.repositories.maven {
        name = "centralStaging"
        url = uri(repositoryDir)
    }
    val cleanRepository = tasks.register<Delete>("cleanCentralStagingRepository") {
        delete(repositoryDir)
    }
    tasks.withType<PublishToMavenRepository>().matching { it.name.endsWith("ToCentralStagingRepository") }.configureEach {
        dependsOn(cleanRepository)
    }
    publishing.publications.withType<MavenPublication>().configureEach {
        val versionDirectory = "${groupId.replace('.', '/')}/$artifactId/$version"
        stageCentral.configure { include("$versionDirectory/*") }
    }
} else {
    tasks.register("stageCentralPublication") {
        group = "publishing"
        description = "Stages a signed release when -PcentralRelease is supplied."
        doLast { throw GradleException("Enable signing with ./gradlew stageCentralPublication -PcentralRelease") }
    }
}
