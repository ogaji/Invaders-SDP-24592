SPACE INVADERS LAUNCHER

This package includes Java. No system Java installation is required.

Windows: extract the ZIP and open InvadersLauncher.exe.
macOS: open the DMG and copy InvadersLauncher.app to Applications.
Linux: extract the tar.gz and run InvadersLauncher/bin/InvadersLauncher.

Connect to the internet on the first run to install the game from GitHub Releases.
Enable Include pre-releases to install a release candidate when no stable release
is available. Later runs can play an installed game offline.

Game updates replace only the cached game JAR and preserve saved progress.
The launcher and its bundled Java are updated by downloading a new launcher
package. Existing launcher installations and saves are reused.

The full game ZIP remains available for offline installation with Java 17+.
The runtime's legal directory contains its license notices.

CLI options: --help, --offline, --check-only, --play, --include-prereleases,
--data-dir PATH and --repository OWNER/REPO. On Windows, use the additional
InvadersLauncher-console.exe for terminal output.
