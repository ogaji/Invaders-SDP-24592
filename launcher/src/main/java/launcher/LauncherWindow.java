package launcher;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.Properties;
import playtest.PlaytestOptions;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

final class LauncherWindow {
    private final Installation installation;
    private final Updater updater;
    private final LaunchOptions options;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final LauncherState state = new LauncherState();
    private final JFrame frame = new JFrame("Space Invaders Launcher");
    private final LauncherView view;
    private boolean firstCheck = true;

    LauncherWindow(Installation installation, Updater updater, LaunchOptions options) {
        this.installation = installation;
        this.updater = updater;
        this.options = options;
        view = new LauncherView(options.repository());
    }

    void open() {
        view.prereleases.setSelected(options.prereleases() || LauncherPreferences.prereleases(installation.directory));
        view.prereleases.addActionListener(event -> check());
        view.refresh.addActionListener(event -> check());
        view.play.addActionListener(event -> play(null));
        view.debug.addActionListener(event -> {
            if (!state.canPlay()) return;
            PlaytestOptions setup = PlaytestDialog.show(frame);
            if (setup != null) play(setup);
        });
        frame.setContentPane(view);
        LauncherIcon.applyTo(frame);
        frame.getRootPane().setDefaultButton(view.play);
        frame.setMinimumSize(new Dimension(640, 480));
        frame.pack();
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setSize(Math.min(frame.getWidth(), screen.width), Math.min(frame.getHeight(), screen.height));
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) {
                if (state.closed()) return;
                if (!state.close()) {
                    JOptionPane.showMessageDialog(frame, "Close the game before closing its launcher.");
                    return;
                }
                frame.dispose();
                worker.shutdownNow();
                new Thread(() -> {
                    try {
                        while (!worker.awaitTermination(1, TimeUnit.SECONDS)) { /* Keep the install lock until IO stops. */ }
                        installation.close();
                    } catch (Exception e) { System.err.println(e.getMessage()); }
                }, "launcher-close").start();
            }
        });
        frame.setVisible(true);
        check();
    }

    private void check() {
        if (!state.beginCheck()) return;
        view.actions(state);
        view.updating(UpdateProgress.activity(UpdateProgress.Stage.VERIFYING, null));
        boolean candidates = view.prereleases.isSelected();
        worker.submit(() -> {
            try {
                try { savePrereleases(candidates); }
                catch (IOException e) { System.err.println("Could not save launcher preferences: " + e.getMessage()); }
                Updater.Result result = updater.refresh(options.offline(), candidates, ignored -> { },
                        progress -> SwingUtilities.invokeLater(() -> {
                            if (!state.closed()) view.updating(progress);
                        }));
                SwingUtilities.invokeLater(() -> {
                    if (state.closed()) return;
                    state.checked(result.installed());
                    view.ready(result, options.offline());
                    view.actions(state);
                    if (firstCheck) view.play.requestFocusInWindow();
                    firstCheck = false;
                });
            } catch (IOException | RuntimeException e) {
                SwingUtilities.invokeLater(() -> {
                    if (state.closed()) return;
                    state.checkFailed();
                    view.failed(message(e));
                    view.actions(state);
                    if (firstCheck) view.refresh.requestFocusInWindow();
                    firstCheck = false;
                });
            }
        });
    }

    private void play(PlaytestOptions setup) {
        if (!state.beginPlay()) return;
        Installation.Installed game = state.game();
        view.actions(state);
        view.running();
        if (setup != null) {
            view.status.setText("Test game is running");
            view.details.setText("Assisted Stage " + setup.stage() + ". Separate test saves are in playtests/"
                    + setup.profileName() + ". Close the game to choose another setup.");
        }
        worker.submit(() -> {
            String failure = null;
            try {
                int code = GameRunner.start(game, installation.directory, setup).waitFor();
                if (code != 0) failure = "The game exited with code " + code + ". Try Play again. See "
                        + (setup == null ? installation.directory.resolve("game.log")
                                : installation.directory.resolve("playtests").resolve(setup.profileName()).resolve("game.log"));
            } catch (IOException | RuntimeException e) {
                failure = "Could not start the game. Try Play again. " + message(e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                failure = "Waiting for the game was interrupted. Close the game before trying again.";
            }
            String error = failure;
            SwingUtilities.invokeLater(() -> {
                if (state.closed()) return;
                state.gameClosed();
                view.gameClosed(error);
                view.actions(state);
            });
        });
    }

    private static String message(Exception error) {
        return error.getMessage() == null ? error.toString() : error.getMessage();
    }

    private void savePrereleases(boolean value) throws IOException {
        Properties values = new Properties();
        values.setProperty("prereleases", Boolean.toString(value));
        try (OutputStream output = Files.newOutputStream(installation.directory.resolve("settings.properties"))) {
            values.store(output, "Launcher preferences");
        }
    }
}
