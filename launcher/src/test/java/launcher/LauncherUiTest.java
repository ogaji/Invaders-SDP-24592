package launcher;

import org.junit.jupiter.api.Test;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.*;

class LauncherUiTest {
    private final Installation.Installed game = new Installation.Installed("0.3.0", Path.of("game.jar"), "hash");

    @Test void actionsCannotOverlapAndGameClosureRestoresControls() {
        LauncherState state = new LauncherState();
        assertFalse(state.beginPlay());
        assertTrue(state.beginCheck());
        assertFalse(state.beginCheck());
        assertFalse(state.beginPlay());
        state.checked(game);
        assertTrue(state.beginPlay());
        assertFalse(state.beginPlay());
        assertFalse(state.beginCheck());
        assertFalse(state.close());
        state.gameClosed();
        assertTrue(state.canPlay());
        assertTrue(state.beginCheck());
    }

    @Test void failedRecheckCannotPlayAnUnverifiedPreviousSelection() {
        LauncherState state = new LauncherState();
        state.beginCheck();
        state.checked(game);
        assertTrue(state.canPlay());
        state.beginCheck();
        state.checkFailed();
        assertNull(state.game());
        assertFalse(state.canPlay());
        assertTrue(state.beginCheck());
        state.checked(game);
        assertTrue(state.canPlay());
    }

    @Test void closingDuringAnUpdateIgnoresItsLateCompletion() {
        LauncherState state = new LauncherState();
        state.beginCheck();
        assertTrue(state.close());
        assertFalse(state.close());
        state.checked(game);
        state.checkFailed();
        assertTrue(state.closed());
        assertFalse(state.canPlay());
        assertFalse(state.beginCheck());
        assertNull(state.game());
    }

    @Test void progressAndFailuresPresentTheRightNextAction() throws Exception {
        onEdt(() -> {
            LauncherView view = new LauncherView("test/game");
            LauncherState state = new LauncherState();
            state.beginCheck();
            view.actions(state);
            view.updating(new UpdateProgress(UpdateProgress.Stage.DOWNLOADING, "0.4.0", 4_194_304, 8_388_608));
            assertEquals("Downloading game", view.status.getText());
            assertEquals(50, view.progress.getValue());
            assertFalse(view.progress.isIndeterminate());
            assertTrue(view.transfer.getText().contains("4.0 / 8.0 MiB"));
            assertTrue(view.transfer.getText().contains("50%"));
            assertFalse(view.play.isEnabled());
            assertFalse(view.debug.isEnabled());
            assertFalse(view.refresh.isEnabled());
            assertFalse(view.prereleases.isEnabled());

            view.updating(UpdateProgress.activity(UpdateProgress.Stage.VERIFYING, "0.4.0"));
            assertTrue(view.progress.isIndeterminate());
            assertFalse(view.transfer.getText().contains("50%"));
            state.checkFailed();
            view.failed("No game is installed. Connect to download a release.");
            view.actions(state);
            assertEquals("Not installed", view.version.getText());
            assertEquals("Try again", view.refresh.getText());
            assertFalse(view.play.isEnabled());
            assertFalse(view.debug.isEnabled());
            assertTrue(view.refresh.isEnabled());
            assertFalse(view.progress.isIndeterminate());
            assertFalse(view.progress.isVisible());
        });
    }

    @Test void verifiedOfflineFallbackKeepsPlayAndRetryAvailable() throws Exception {
        onEdt(() -> {
            LauncherView view = new LauncherView("test/game");
            LauncherState state = new LauncherState();
            state.beginCheck();
            state.checked(game);
            view.ready(new Updater.Result(game, "Ready", "Update unavailable: download failed."), false);
            view.actions(state);
            assertEquals("Ready to play offline", view.status.getText());
            assertEquals("Retry update", view.refresh.getText());
            assertTrue(view.play.isEnabled());
            assertTrue(view.debug.isEnabled());
            assertTrue(view.details.getText().contains("installed game is available"));

            state.beginPlay();
            view.running();
            view.actions(state);
            assertEquals("Game running", view.play.getText());
            assertFalse(view.refresh.isEnabled());
            assertFalse(view.prereleases.isEnabled());
            state.gameClosed();
            view.gameClosed("The game exited with code 1. Try Play again.");
            view.actions(state);
            assertTrue(view.play.isEnabled());
            assertTrue(view.debug.isEnabled());
            assertNotEquals("Ready to play", view.status.getText());
            assertTrue(view.details.getText().contains("Try Play again"));
        });
    }

    @Test void readyStateClearsFailureAndIndeterminateAnimation() throws Exception {
        onEdt(() -> {
            LauncherView view = new LauncherView("test/game");
            view.failed("An earlier error");
            view.updating(UpdateProgress.activity(UpdateProgress.Stage.CHECKING, null));
            view.ready(new Updater.Result(game, "Ready", null), false);
            assertEquals("Ready to play", view.status.getText());
            assertEquals("0.3.0", view.version.getText());
            assertEquals("Check for updates", view.refresh.getText());
            assertFalse(view.details.getText().contains("earlier error"));
            assertFalse(view.progress.isIndeterminate());
        });
    }

    @Test void brandingAndNoticesAreAvailableInTheStandaloneLauncher() throws Exception {
        try (var jar = new java.util.jar.JarFile(System.getProperty("launcher.test.jar"))) {
            assertNotNull(jar.getJarEntry("launcher/theme/font.ttf"));
            assertNotNull(jar.getJarEntry("META-INF/licenses/space-invaders-font/license.txt"));
            assertNotNull(jar.getJarEntry("META-INF/licenses/space-invaders-font/readme.txt"));
            assertNotNull(jar.getJarEntry("META-INF/licenses/gson-LICENSE.txt"));
        }
    }

    @Test void compactAndNormalLayoutsKeepActionsAndStatusVisible() throws Exception {
        onEdt(() -> {
            LauncherView view = new LauncherView("ogaji/Invaders-SDP-24592");
            view.ready(new Updater.Result(game, "Ready", null), false);
            for (Dimension size : new Dimension[] { new Dimension(624, 441), new Dimension(740, 520) }) {
                view.setSize(size);
                layout(view);
                assertTrue(view.details.getParent().getHeight() >= 2 * view.details.getFontMetrics(view.details.getFont()).getHeight(),
                        "The status viewport must show at least two lines at minimum window size");
                for (Component component : new Component[] { view.play, view.debug, view.refresh, view.prereleases, view.status }) {
                    var bounds = SwingUtilities.convertRectangle(component.getParent(), component.getBounds(), view);
                    assertTrue(new java.awt.Rectangle(size).contains(bounds), component.toString());
                    assertTrue(bounds.height > 20, component.toString());
                }
                BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_RGB);
                var graphics = image.createGraphics();
                view.printAll(graphics);
                graphics.dispose();
                savePreview(image, "launcher-" + size.width + "x" + size.height + ".png");
            }
        });
    }

    @Test void testDialogPresetsAndEditedSelectionsReachTheLaunchContract() throws Exception {
        onEdt(() -> {
            PlaytestDialog form = new PlaytestDialog();
            assertEquals(playtest.PlaytestOptions.preset(5), form.selection());
            form.stage.setSelectedItem(7);
            assertEquals(playtest.PlaytestOptions.preset(7), form.selection());
            form.lives.setSelectedItem("1");
            form.cleared.setSelected(false);
            form.difficulty.setSelectedIndex(2);
            form.item.setSelectedIndex(2);
            assertEquals(new playtest.PlaytestOptions(7, "TANK", "HARD", 1, false, 3, "cluster-grenade"), form.selection());
            form.stage.setSelectedItem(8);
            form.ship.setSelectedIndex(1);
            form.upgrades.setSelectedItem(0);
            form.lives.setSelectedItem("8");
            assertThrows(IllegalArgumentException.class, form::selection);
            form.lives.setSelectedItem("Maximum");
            form.item.setSelectedIndex(3);
            assertEquals("choose", form.selection().loadout());
            assertEquals(3, form.selection().lives());
            form.setSize(form.getPreferredSize());
            layout(form);
            BufferedImage image = new BufferedImage(form.getWidth(), form.getHeight(), BufferedImage.TYPE_INT_RGB);
            var graphics = image.createGraphics();
            form.printAll(graphics);
            graphics.dispose();
            savePreview(image, "test-setup.png");
        });
    }

    private static void savePreview(BufferedImage image, String name) {
        try {
            Path folder = java.nio.file.Files.createDirectories(Path.of("build/reports/playtest-ui"));
            javax.imageio.ImageIO.write(image, "png", folder.resolve(name).toFile());
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }

    private static void layout(Container parent) {
        parent.doLayout();
        for (Component child : parent.getComponents()) if (child instanceof Container nested) layout(nested);
    }

    private static void onEdt(Runnable test) throws Exception {
        AtomicReference<Throwable> failure = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try { test.run(); } catch (Throwable error) { failure.set(error); }
        });
        if (failure.get() != null) throw new AssertionError(failure.get());
    }
}
