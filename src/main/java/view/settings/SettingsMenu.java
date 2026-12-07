package view.settings;

import view.KeyShortcuts;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

public final class SettingsMenu {

    private static final String USER_INSTRUCTIONS = String.join("\n",
            "GETTING STARTED",
            "Sign up for an account, or log in if you already have one.",
            "",
            "YOUR PET",
            "- Select a picture and adopt your pet.",
            "- Use Play Frisbee, Feed and Give Medicine to look after your pet.",
            "- Check its hunger, happiness and health " +
                    "(each out of 10, note that the higher the hunger is, the more your pet feels hungry).",
            "- You can try to talk with your pet.",
            "",
            "YOUR BANK SYSTEM",
            "- Set a budget to plan your spending.",
            "- Record your transactions to keep track of your money.",
            "- View your budget progress and transaction history to see how you are doing with your money.",
            "- Earn reward coins and visit the pet shop.",
            "",
            "GAMBLING",
            "- You can win reward coins from gambling",
            "- Note that you can also get broken from it, be careful",
            "",
            "SETTINGS",
            "- Dark mode changes the colours of the app.",
            "- Background music turns the music on or off.");

    private SettingsMenu() {
    }

    public static void install(JFrame window) {
        MusicPlayer player = new MusicPlayer();
        JMenuBar menuBar = window.getJMenuBar();

        if (menuBar == null) {
            menuBar = new JMenuBar();
            window.setJMenuBar(menuBar);
        }

        JMenu settings = new JMenu("Settings");

        JCheckBoxMenuItem darkMode = new JCheckBoxMenuItem(
                "Dark mode", ThemeManager.isDarkMode());

        darkMode.addActionListener(event ->
                ThemeManager.setDarkMode(darkMode.isSelected()));

        JCheckBoxMenuItem music =
                new JCheckBoxMenuItem("Background music", false);

        music.addActionListener(event -> {
            boolean shouldPlay = music.isSelected();
            music.setEnabled(false);

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    if (shouldPlay) {
                        player.play();
                    } else {
                        player.stop();
                    }
                    return null;
                }

                @Override
                protected void done() {
                    music.setEnabled(true);

                    try {
                        get();
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        music.setSelected(false);
                    } catch (ExecutionException exception) {
                        music.setSelected(false);

                        if (window.isDisplayable()) {
                            JOptionPane.showMessageDialog(
                                    window,
                                    "Could not play music. Check the audio "
                                            + "file and your sound output.",
                                    "Music error",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }.execute();
        });

        JMenuItem instructions = new JMenuItem("User instructions");
        instructions.addActionListener(event -> showInstructions(window));

        settings.add(darkMode);
        settings.add(music);
        settings.addSeparator();
        settings.add(instructions);
        menuBar.add(settings);

        Runnable removeTabShortcut = KeyShortcuts.bindTabToMenu(window, settings);

        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                player.close();
            }

            @Override
            public void windowClosed(WindowEvent event) {
                player.close();
            }
        });
    }

    private static void showInstructions(JFrame window) {
        JTextArea text = new JTextArea(USER_INSTRUCTIONS, 18, 42);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setCaretPosition(0);

        JOptionPane.showMessageDialog(
                window,
                new JScrollPane(text),
                "User instructions",
                JOptionPane.PLAIN_MESSAGE);
    }
}