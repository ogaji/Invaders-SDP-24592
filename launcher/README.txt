Space Invaders

Install Java 17 or later, then extract this entire ZIP.

Windows: double-click Launch.bat
macOS:   open Launch.command, or run: sh launch.sh
Linux:   run: sh launch.sh
Any OS:  java -jar space-invaders-launcher.jar

Release ZIPs check for launcher updates, then game updates. Press Play when ready.
If you are offline, the bundled or previously installed game can still run.
Enable "Include pre-releases" to receive release candidates.

Main build ZIPs always select their bundled commit and do not check for releases,
even when another build is already cached. Open the ZIP for the commit you want
to verify, then press Play. Main builds preserve the release launcher's version
selection and recovery history, along with the shared saves.

The launcher downloads the game JAR and verifies its SHA-256 checksum. Older
releases without JAR assets use the release ZIP instead. Saves stay outside the
version directories, and a failed update leaves the installed game available.
This launcher checks for compatible launcher JAR updates on startup. Failed
updates use a verified cached or bundled launcher and keep saved progress.
Older installations need a one-time download of a bootstrap-enabled package.
Changes to the bootstrap, native executable or Java runtime still need a new
package. Keep the same game-data directory when upgrading.

Separate native launcher packages include Java for Windows, macOS, and Linux.
They install the game on the first online run and reuse the same saved progress.
This full ZIP includes the game for offline use and requires Java 17 or later.

Run java -jar space-invaders-launcher.jar --help for command-line options.
The bin/space-invaders scripts run the bundled game directly without updating.

The launcher includes Gson (https://github.com/google/gson), licensed under
Apache License 2.0. Gson's license is retained inside the launcher JAR.

Test / Debug (development builds after v0.5.1):
Use the Test / Debug button for Campaign stages 5, 7 and 8 with isolated
persistent test progress. Normal Play uses your ordinary saves. The same
test setup reuses its progress; see docs/PLAYTEST_DEBUG.md in the source
repository for instructions and reporting rules. An updated game is required.
