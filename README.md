# config

![Release](https://github.com/anhcraft/config/actions/workflows/maven.yml/badge.svg)
[![](https://jitpack.io/v/anhcraft/config.svg)](https://jitpack.io/#anhcraft/config) [![codecov](https://codecov.io/github/anhcraft/config/graph/badge.svg?token=DJJX0BNFNU)](https://codecov.io/github/anhcraft/config)<br>

A Java library for working with configuration.

> The library is currently **rewritten**. To view the latest stable code: see ver/1.2

![logo](./assets/logo.svg)

## Branches
- `main`: latest version (W.I.P, Java 11+)
- `ver/1.2`: 1.2.x versions (legacy, Java 8+)

## Features
- Lightweight and simple
- Support common Java data types
- Adaptable _with_ various configuration formats
- Extendable _using_ type adapter and processor
- [ConfigDoc JSON export](docs/ConfigDoc.md) and [standalone CLI](docs/ConfigDocCLI.md)

## Getting started
Releases publish `config-core`, `config-json` and `config-configdoc` under `io.github.fishingnetstudios.config` to [GitHub Packages](https://github.com/fishingnetstudios/config/packages). Use Maven repository `https://maven.pkg.github.com/fishingnetstudios/config` with GitHub Packages read credentials. The [ConfigDoc CLI](docs/ConfigDocCLI.md) is available from GitHub Releases.

Benchmark results are available at [fishingnetstudios.github.io/config/dev/bench](https://fishingnetstudios.github.io/config/dev/bench/).

### Maven

Add GitHub Packages as a repository in `pom.xml`:

```xml
<repositories>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/fishingnetstudios/config</url>
    </repository>
</repositories>
```

Then add the library you need. Replace `2.0.0-beta.3` with the release version you want.

```xml
<dependency>
    <groupId>io.github.fishingnetstudios.config</groupId>
    <artifactId>config-core</artifactId>
    <version>2.0.0-beta.3</version>
</dependency>
```

Use `config-json` or `config-configdoc` as the `artifactId` for those modules. Configure a GitHub Packages token with `read:packages` in `~/.m2/settings.xml`:

```xml
<settings>
    <servers>
        <server>
            <id>github</id>
            <username>YOUR_GITHUB_USERNAME</username>
            <password>YOUR_GITHUB_TOKEN</password>
        </server>
    </servers>
</settings>
```

### Gradle

Configure the repository credentials and dependency in `build.gradle`:

```groovy
repositories {
    maven {
        name = "GitHubPackages"
        url = uri("https://maven.pkg.github.com/fishingnetstudios/config")
        credentials {
            username = findProperty("gpr.user") ?: System.getenv("GITHUB_ACTOR")
            password = findProperty("gpr.key") ?: System.getenv("GITHUB_TOKEN")
        }
    }
}

dependencies {
    implementation "io.github.fishingnetstudios.config:config-core:2.0.0-beta.3"
    // implementation "io.github.fishingnetstudios.config:config-json:2.0.0-beta.3"
    // implementation "io.github.fishingnetstudios.config:config-configdoc:2.0.0-beta.3"
}
```

For local Gradle builds, put `gpr.user=YOUR_GITHUB_USERNAME` and `gpr.key=YOUR_GITHUB_TOKEN` in `~/.gradle/gradle.properties`. Keep the token out of source control.

To publish, push a tag matching the Maven version, for example `v2.0.0-beta.3`. CI verifies the build, deploys the libraries and their parent POM, then creates the GitHub Release. Versions with a qualifier are marked as prereleases.

Check out the [wiki](https://github.com/anhcraft/config/wiki/) for installation guide, tutorials and code examples.

## Contribution
See [CONTRIBUTING.md](CONTRIBUTING.md)
