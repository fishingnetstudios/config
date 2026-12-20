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

To publish, push a tag matching the Maven version, for example `v2.0.0-beta.3`. CI verifies the build, deploys the libraries and their parent POM, then creates the GitHub Release. Versions with a qualifier are marked as prereleases.

Check out the [wiki](https://github.com/anhcraft/config/wiki/) for installation guide, tutorials and code examples.

## Contribution
See [CONTRIBUTING.md](CONTRIBUTING.md)
