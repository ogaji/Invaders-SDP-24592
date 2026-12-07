package launcher;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import playtest.PlaytestOptions;

/** Explicit setup dialog; none of these choices are saved as normal Play defaults. */
final class PlaytestDialog extends JPanel {
    final JComboBox<Integer> stage = new JComboBox<>(new Integer[] {5, 7, 8});
    final JComboBox<String> ship = new JComboBox<>(new String[] {"Standard", "Speedster", "Heavy Tank"});
    final JComboBox<String> difficulty = new JComboBox<>(new String[] {"Easy", "Normal", "Hard"});
    final JComboBox<String> lives = new JComboBox<>(new String[] {"Maximum", "1", "2", "3", "4", "5", "6", "7", "8"});
    final JComboBox<Integer> upgrades = new JComboBox<>(new Integer[] {0, 1, 2, 3});
    final JComboBox<String> item = new JComboBox<>(new String[] {"None", "Hyperfire", "Cluster Grenade", "Choose in game"});
    final JCheckBox cleared = new JCheckBox("Seed a previous Campaign clear");

    PlaytestDialog() {
        super(new BorderLayout(0, 16));
        difficulty.setSelectedIndex(1);
        upgrades.setSelectedItem(3);
        stage.addActionListener(event -> {
            boolean lateStage = !stage.getSelectedItem().equals(5);
            ship.setSelectedIndex(lateStage ? 2 : 0);
            lives.setSelectedItem(lateStage ? "2" : "Maximum");
            cleared.setSelected(lateStage);
        });
        JPanel intro = new JPanel(new GridLayout(0, 1, 0, 4));
        intro.add(new JLabel("Test progress stays separate from normal Play."));
        intro.add(new JLabel("The same setup reuses its saved test profile."));
        add(intro, BorderLayout.NORTH);
        JPanel fields = new JPanel(new GridLayout(0, 2, 12, 8));
        addField(fields, "Starting stage", stage);
        addField(fields, "Ship", ship);
        addField(fields, "Difficulty", difficulty);
        addField(fields, "Starting lives", lives);
        addField(fields, "Hull / Engine / Reloader tier", upgrades);
        addField(fields, "Prepared item", item);
        addField(fields, "Initial progress", cleared);
        add(fields, BorderLayout.CENTER);
        add(new JLabel("Direct Stage 8 entry does not verify the normal unlock condition."), BorderLayout.SOUTH);
    }

    PlaytestOptions selection() {
        String selectedShip = PlaytestOptions.SHIPS.get(ship.getSelectedIndex());
        int tier = (Integer) upgrades.getSelectedItem();
        int count = lives.getSelectedIndex() == 0 ? PlaytestOptions.maximumLives(selectedShip, tier)
                : Integer.parseInt((String) lives.getSelectedItem());
        return new PlaytestOptions((Integer) stage.getSelectedItem(), selectedShip,
                PlaytestOptions.DIFFICULTIES.get(difficulty.getSelectedIndex()), count,
                cleared.isSelected(), tier, PlaytestOptions.LOADOUTS.get(item.getSelectedIndex()));
    }

    static PlaytestOptions show(Component parent) {
        PlaytestDialog form = new PlaytestDialog();
        String[] actions = {"Start test", "Cancel"};
        while (JOptionPane.showOptionDialog(parent, form, "Campaign test setup",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, actions, actions[1]) == 0) {
            try { return form.selection(); }
            catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(parent, e.getMessage(), "Check test setup", JOptionPane.WARNING_MESSAGE);
            }
        }
        return null;
    }

    private static void addField(JPanel panel, String text, Component input) {
        JLabel label = new JLabel(text);
        label.setLabelFor(input);
        panel.add(label);
        panel.add(input);
    }
}
