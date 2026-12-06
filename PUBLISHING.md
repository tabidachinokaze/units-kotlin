# Publishing units-kotlin

The release coordinates are `moe.tabidachi.units:units-kotlin:<version>`. Gradle builds the Kotlin Multiplatform modules and signs them. Sonatype's official `org.sonatype.central:central-publishing-maven-plugin` packages them into one deployment for the Central Portal. The Portal holds a validated deployment for manual release. [Sonatype Maven plugin](https://central.sonatype.org/publish/publish-portal-maven/) · [Sonatype Gradle guidance](https://central.sonatype.org/publish/publish-portal-gradle/)

## Local development

Run `./gradlew publishToMavenLocal` to try the library in another project. Use `mavenLocal()` before `mavenCentral()` in the consuming project. This workflow works without release credentials.

## Release setup

1. Verify that your Central Portal account can publish under `moe.tabidachi.units` or its parent namespace, and generate a Portal user token. The token supplies a username and password. [Namespace verification](https://central.sonatype.org/register/namespace/) · [Portal tokens](https://central.sonatype.org/publish/generate-portal-token/)
2. Prepare an ASCII-armored PGP signing key and distribute its **public** key as described by Central. Gradle uses the private key to sign release artifacts. [Central signing requirements](https://central.sonatype.org/publish/requirements/gpg/)
3. Set the signing properties in your **user** `~/.gradle/gradle.properties`. For example:

   ```properties
   signingKeyFile=/absolute/path/to/private-signing-key.asc
   signingPassword=YOUR_KEY_PASSPHRASE
   ```

   For CI, set `ORG_GRADLE_PROJECT_signingKey` to the multiline ASCII-armored private key and `ORG_GRADLE_PROJECT_signingPassword` to its passphrase using your secret store. For a signing subkey, you can also supply `signingKeyId`. An unencrypted signing key needs no passphrase property.

4. Add this server to the `<servers>` element of your **user** Maven settings file (`~/.m2/settings.xml`). Set the two environment variables to the values issued for the Portal token.

   ```xml
   <server>
     <id>central</id>
     <username>${env.CENTRAL_TOKEN_USERNAME}</username>
     <password>${env.CENTRAL_TOKEN_PASSWORD}</password>
   </server>
   ```

## Stage and inspect a release

Set the release version in `build.gradle.kts` and run the following from the repository root. The Gradle and Apache Maven wrappers download their pinned tool versions when needed.

```sh
./gradlew stageCentralPublication -PcentralRelease
./publishing/mvnw -f publishing/pom.xml deploy -DskipUpload=true
```

The first command stages the signed root publication and platform modules under `build/central-staging/`. Each POM carries the project, developer, Apache-2.0 license, and SCM metadata. The sources and documentation JARs accompany the artifacts. The documentation JAR contains the English and Chinese user guides.

The second command builds `build/central-bundle/central-bundle.zip` locally. Inspect its contents with `unzip -l build/central-bundle/central-bundle.zip`. The bundle should contain the root module plus the JVM, JS, Linux x64, iOS arm64, and iOS simulator arm64 modules for one version. Documentation, sources, Gradle module metadata, binaries, POMs, signatures, and checksums travel together.

## Submit to Central

After inspecting the bundle, use the same staged inputs and run:

```sh
./publishing/mvnw -f publishing/pom.xml deploy
```

This command uploads a deployment and waits for validation. Review the deployment in the Portal and click **Publish** to release the version. Maven Central release coordinates are immutable. [Central Portal deployments](https://central.sonatype.com/publishing)
