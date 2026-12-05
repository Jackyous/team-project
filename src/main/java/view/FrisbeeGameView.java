package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import interface_adapter.frisbee_game.FrisbeeGameState;
import interface_adapter.frisbee_game.FrisbeeGameViewModel;
import interface_adapter.frisbee_game.FrisbeeGameViewModelListener;
import interface_adapter.frisbee_game.FrisbeeGameController;

public class FrisbeeGameView extends JPanel implements FrisbeeGameViewModelListener {

    public static final String VIEW_NAME = "frisbee game";

    private String username;
    private final JButton pauseButton = new JButton("Pause");
    private final JLabel timeLabel = new JLabel("Time: 0 seconds");
    private final PlayArea playArea = new PlayArea();
    private final JButton exitButton = new JButton("Exit");
    private final FrisbeeGameViewModel viewModel;
    private FrisbeeGameController controller;
    private final JButton startButton = new JButton("Start");
    private final javax.swing.Timer animationTimer =
            new javax.swing.Timer(16, event -> updateGame());

    private long previousFrameTime;
    private Runnable exitAction = () -> { };
    private boolean pauseMenuOpen;

    private boolean waitingForMouse;
    private boolean countingDown;
    private long countdownStarted;

    private final javax.swing.Timer countdownTimer =
            new javax.swing.Timer(50, event -> updateCountdown());

    public FrisbeeGameView(FrisbeeGameViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);
        exitButton.addActionListener(event -> exitAction.run());

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                "openPauseMenu"
        );

        getActionMap().put("openPauseMenu", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                if (isShowing()) {
                    showPauseMenu();
                }
            }
        });

        setLayout(new BorderLayout());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(startButton);
        toolbar.add(exitButton);
        toolbar.add(pauseButton);
        toolbar.add(timeLabel);

        startButton.addActionListener(event -> startRound());

        pauseButton.addActionListener(event -> showPauseMenu());

        add(toolbar, BorderLayout.NORTH);
        add(playArea, BorderLayout.CENTER);
        stateChanged();
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setExitAction(Runnable action) {
        exitAction = action;
    }

    public void setPauseAction(Runnable action) {
        pauseButton.addActionListener(event -> action.run());
    }

    public void setPetImage(Image image) {
        playArea.petImage = image;
        playArea.repaint();
    }

    public void setController(FrisbeeGameController controller) {
        this.controller = controller;
    }

    private void showPauseMenu() {
        if (controller == null || pauseMenuOpen
                || viewModel.getState().isGameOver()) {
            return;
        }

        countdownTimer.stop();
        waitingForMouse = false;
        countingDown = false;

        animationTimer.stop();
        controller.pause();
        pauseMenuOpen = true;

        int choice;

        try {
            String[] options = {"Continue", "Replay", "Exit"};

            choice = JOptionPane.showOptionDialog(
                    this,
                    "The game is paused.",
                    "Paused",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]
            );
        } finally {
            pauseMenuOpen = false;
        }

        if (choice == 0) {
            resumeRound();
        } else if (choice == 1) {
            startRound();
        } else if (choice == 2) {
            exitAction.run();
        }
        // Closing the dialog leaves the game paused.
    }

    private void resumeRound() {
        if (controller == null || viewModel.getState().isGameOver()) {
            return;
        }

        animationTimer.stop();
        countdownTimer.stop();

        waitingForMouse = true;
        countingDown = false;

        timeLabel.setText("Move your mouse onto the frisbee to continue.");
    }

    private boolean isMouseOnFrisbee(Point mouse) {
        if (mouse == null) {
            return false;
        }

        FrisbeeGameState state = viewModel.getState();

        return Math.hypot(
                mouse.x - state.getFrisbeeX(),
                mouse.y - state.getFrisbeeY()
        ) <= entity.FrisbeeGame.FRISBEE_RADIUS;
    }

    private void beginCountdown() {
        waitingForMouse = false;
        countingDown = true;
        countdownStarted = System.nanoTime();

        timeLabel.setText("Starting in 3...");
        countdownTimer.start();
    }

    private void updateCountdown() {
        Window window = SwingUtilities.getWindowAncestor(this);

        if (!isShowing()
                || window == null
                || !window.isFocused()
                || !isMouseOnFrisbee(playArea.getMousePosition())) {

            countdownTimer.stop();
            countingDown = false;
            waitingForMouse = true;

            timeLabel.setText("Move your mouse onto the frisbee to continue.");
            return;
        }

        double elapsed =
                (System.nanoTime() - countdownStarted) / 1_000_000_000.0;

        if (elapsed < 3) {
            int remaining = (int) Math.ceil(3 - elapsed);
            timeLabel.setText("Starting in " + remaining + "...");
            return;
        }

        countdownTimer.stop();
        countingDown = false;

        controller.resume();

        previousFrameTime = System.nanoTime();
        animationTimer.start();
    }

    private void startRound() {
        if (controller == null
                || playArea.getWidth() < 250
                || playArea.getHeight() < 250) {
            return;
        }

        animationTimer.stop();

        controller.start(
                username,
                120,
                playArea.getHeight() / 2.0,
                playArea.getWidth() - 70,
                playArea.getHeight() / 2.0
        );

        resumeRound();
    }

    private void updateGame() {
        long now = System.nanoTime();
        double elapsedSeconds =
                (now - previousFrameTime) / 1_000_000_000.0;

        previousFrameTime = now;
        controller.update(elapsedSeconds);
    }

    public void stopGame() {
        animationTimer.stop();
        countdownTimer.stop();

        waitingForMouse = false;
        countingDown = false;

        if (controller != null) {
            controller.exit();
        }
        // The same view is reused when the player opens the game again.
        viewModel.setState(new FrisbeeGameState(100, 100, 200, 200, true, false, 0));
        viewModel.notifyStateChanged();
    }

    private class PlayArea extends JPanel {

        private int frisbeeX = 200;
        private int frisbeeY = 200;
        private BufferedImage backgroundImage;
        private Image petImage;
        private double petX = 100;
        private double petY = 100;
        private static final int PET_RADIUS = (int) entity.FrisbeeGame.PET_RADIUS;
        private static final int FRISBEE_RADIUS = (int) entity.FrisbeeGame.FRISBEE_RADIUS;

        PlayArea() {
            setBackground(new Color(210, 235, 200));
            URL resource = FrisbeeGameView.class.getResource(
                    "/image/summer-park.jpg"
            );

            if (resource != null) {
                try {
                    backgroundImage = ImageIO.read(resource);
                } catch (IOException exception) {
                    System.err.println("Could not load the park background.");
                }
            }

            MouseAdapter mouseHandler = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent event) {
                    updateFrisbee(event);
                }

                @Override
                public void mouseDragged(MouseEvent event) {
                    updateFrisbee(event);
                }

                private void updateFrisbee(MouseEvent event) {
                    if (controller == null) {
                        return;
                    }

                    if (waitingForMouse) {
                        if (isMouseOnFrisbee(event.getPoint())) {
                            beginCountdown();
                        }
                        return;
                    }

                    if (countingDown) {
                        return;
                    }

                    controller.moveFrisbee(event.getX(), event.getY());
                }
            };

            addMouseMotionListener(mouseHandler);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g2 = (Graphics2D) graphics.create();

            try {
                if (backgroundImage != null) {
                    double scale = Math.max(
                            (double) getWidth() / backgroundImage.getWidth(),
                            (double) getHeight() / backgroundImage.getHeight()
                    );

                    int width = (int) Math.ceil(backgroundImage.getWidth() * scale);
                    int height = (int) Math.ceil(backgroundImage.getHeight() * scale);

                    int x = (getWidth() - width) / 2;
                    int y = (getHeight() - height) / 2;

                    g2.setRenderingHint(
                            RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR
                    );

                    g2.drawImage(backgroundImage, x, y, width, height, null);
                }
                int petLeft = (int) Math.round(petX) - PET_RADIUS;
                int petTop = (int) Math.round(petY) - PET_RADIUS;
                int petSize = PET_RADIUS * 2;

                Graphics2D petGraphics = (Graphics2D) g2.create();

                try {
                    // Display the pet inside a circle.
                    petGraphics.clip(new java.awt.geom.Ellipse2D.Double(
                            petLeft, petTop, petSize, petSize
                    ));

                    if (petImage != null) {
                        petGraphics.drawImage(
                                petImage,
                                petLeft, petTop,
                                petSize, petSize,
                                this
                        );
                    } else {
                        petGraphics.setColor(Color.GRAY);
                        petGraphics.fillOval(petLeft, petTop, petSize, petSize);
                    }
                } finally {
                    petGraphics.dispose();
                }

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3));
                g2.drawOval(petLeft, petTop, petSize, petSize);

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(Color.ORANGE);
                g2.fillOval(frisbeeX - FRISBEE_RADIUS, frisbeeY - FRISBEE_RADIUS,
                        FRISBEE_RADIUS * 2, FRISBEE_RADIUS * 2);

                g2.setColor(Color.WHITE);
                g2.drawOval(frisbeeX - 12, frisbeeY - 12, 24, 24);
            } finally {
                g2.dispose();
            }
        }
    }
    @Override
    public void stateChanged() {
        FrisbeeGameState state = viewModel.getState();

        playArea.petX = state.getPetX();
        playArea.petY = state.getPetY();

        playArea.frisbeeX = (int) Math.round(state.getFrisbeeX());
        playArea.frisbeeY = (int) Math.round(state.getFrisbeeY());

        pauseButton.setEnabled(!state.isGameOver());
        pauseButton.setText(state.isPaused() ? "Menu" : "Pause");

        if (state.isGameOver() || state.isPaused()) {
            animationTimer.stop();
        }

        startButton.setEnabled(state.isPaused() || state.isGameOver());

        int seconds = (int) state.getSurvivalSeconds();

        if (state.isGameOver()) {
            timeLabel.setText(
                    "Caught! Survived " + seconds + " seconds."
            );
        } else if (state.isPaused()) {
            timeLabel.setText(
                    "Ready / Paused — Time: " + seconds + " seconds"
            );
        } else {
            timeLabel.setText("Time: " + seconds + " seconds");
        }

        playArea.repaint();
    }
}
