# BenjiLabs-TabStats

Shows server time, memory usage and one-minute TPS above the player list.

[Releases](https://github.com/BenJaminL11-AU/BenjiLabs-TabStats/releases) · Paper 26.4 · Java 25

## Install or upgrade

Stop the server and back up the world and plugin data together. Remove previous TabStats and BenjiLabs-TabStats JARs, place `BenjiLabs-TabStats-1.3.2.jar` in `plugins/` and restart Paper. This plugin runs independently.

On the first run, if `plugins/BenjiLabs-TabStats/` is absent or empty, the plugin copies the original `plugins/TabStats/` data there. The old folder is retained. For later changes, edit the BenjiLabs folder.

## Join messages and updates

On each join the player sees **BenjiLabs-TabStats has loaded.** The message is private. To hide it, set `show-load-message` to `false`.

The following defaults are in `plugins/BenjiLabs-TabStats/config.yml`.

```yaml
show-load-message: true
updates:
  enabled: false
  github-repository: 'BenJaminL11-AU/BenjiLabs-TabStats'
  check-interval-hours: 6
  notify-on-join: true
```

To enable update checks, change `updates.enabled` to `true` and restart. The plugin checks GitHub in the background on startup and every six hours. Players with `tabstats.update-notify` (operators by default) get a clickable alert on join only when a cached release is newer. Joins never trigger network requests. No updates are installed automatically.

## Plugin features

Edit `plugins/BenjiLabs-TabStats/config.yml` and restart Paper. Your existing title, note and URL carry over on upgrade. Another plugin controlling the same header or footer may overwrite the display.

The default timezone is `Australia/Brisbane`. Set `timezone` to a Java time zone ID and edit `title`, `website` and `note` to customise your server. The website starts blank.

Everyone sees the same configured timezone, JVM heap usage against the maximum heap and one-minute server TPS. The URL is plain text. Use empty strings to hide individual lines. TPS colours use the displayed number, green at 19.0 and above, amber at 17.0 to 18.9 and red below 17.0.

On the default settings the first join starts a shared 100-tick timer. Later joins reuse the current display. When all players leave, the next check stops the timer. The clock may roll over a few seconds late. Enabling show-seconds changes the interval to 20 ticks.


## Build and release

Use JDK 25 with `.\gradlew.bat clean build` in PowerShell or `sh gradlew clean build` on Linux and macOS. The build runs assertion checks and writes the JAR to `build/libs/`. The compile target is Paper API 26.4 build 64 alpha.

For a new release, update the version in `src/main/resources/plugin.yml`, build and commit. Publish a GitHub release tagged `vX.Y.Z` with its matching JAR attached.

## Compatibility

This is an independent Paper plugin. It is not affiliated with Mojang or Microsoft. The build targets an alpha Paper API. Test on a copy of your world before deployment.
