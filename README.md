# SoulFirePluginExample

This example adds a **Hack Jump Boost** page to project settings. Its two settings apply to each bot.
The plugin starts enabled with **Jump Boost Level** set to `2`.

## Build and load the example

Use JDK 25. This example was tested with [SoulFire 2.11.0](https://github.com/soulfiremc-com/SoulFire/releases/tag/2.11.0),
Minecraft 26.3 and Fabric Loader 0.20.1. Keep these versions together in [the version catalog](gradle/libs.versions.toml).

1. Run `./gradlew build`. On Windows, run `gradlew.bat build`.
2. Stop your test SoulFire server. Copy `build/libs/soulfire-plugin-example-1.0.0-SNAPSHOT.jar` to
   `minecraft/mods/` under that server's data directory. Keep only one version of the example there.
3. Restart the SoulFire server. Look for `soulfire-plugin-example` in the Fabric mod list.
4. Open a project and look for **Hack Jump Boost** in its plugins. Check **Enable Hack Jump Boost**
   and **Jump Boost Level**. You can inspect both settings without connecting a bot to a Minecraft server.

The CLI exposes the same settings as `--hack-jump-boost-enabled` and `--hack-jump-boost-jump-boost-level`.
See the [first plugin guide](https://soulfiremc.com/docs/development/first-plugin) and
[Java API reference](https://ci.codemc.io/job/AlexProgrammerDE/job/SoulFire/javadoc/com/soulfiremc/server/api/package-summary.html) to build your own plugin.

## Contributing and support

Read [CONTRIBUTING.md](CONTRIBUTING.md) for local setup and review expectations.
Use [SUPPORT.md](SUPPORT.md) for questions and issue routing.
Follow the [community code of conduct](https://github.com/soulfiremc-com/.github/blob/main/CODE_OF_CONDUCT.md) and report vulnerabilities through the [private security contacts](https://github.com/soulfiremc-com/.github/blob/main/SECURITY.md).
