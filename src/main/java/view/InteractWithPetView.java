package view;

import interface_adapter.interact_with_pet.InteractWithPetState;
import interface_adapter.interact_with_pet.InteractWithPetViewModel;
import interface_adapter.interact_with_pet.InteractWithPetViewModelListener;
import view.settings.ThemeManager;

import javax.swing.*;
import java.awt.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.concurrent.ExecutionException;

public class InteractWithPetView extends JPanel
        implements InteractWithPetViewModelListener {

    private final InteractWithPetViewModel viewModel;

    private final JLabel nameLabel = new JLabel();
    private final JLabel speciesLabel = new JLabel();
    private final JLabel imageLabel =
            new JLabel("Pet picture will appear here.");
    private String displayedImageUrl = "";
    private final JLabel hungerLabel = new JLabel();
    private final JLabel happinessLabel = new JLabel();
    private final JLabel healthLabel = new JLabel();
    private final JButton feedButton = new JButton("Feed");
    private final JButton medicineButton = new JButton("Give Medicine");
    private final JLabel errorLabel = new JLabel();
    private final JButton backButton = new JButton("Back to Main Menu");
    private final JButton frisbeeButton = new JButton("Play Frisbee");
    private final StatBar hungerBar = new StatBar();
    private final StatBar happinessBar = new StatBar();
    private final StatBar healthBar = new StatBar();

    public InteractWithPetView(InteractWithPetViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        buildLayout();
        stateChanged();

        KeyShortcuts.bindEscape(this, backButton);
    }

    private void buildLayout() {
        // Top: back button, then the title.
        JLabel title = new JLabel("Interact with Your Pet");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.add(backButton, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);

        // The framed card: name, species, picture and condition.
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 16f));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        speciesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setPreferredSize(new Dimension(330, 230));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imagePanel.add(imageLabel, BorderLayout.CENTER);

        JPanel petCard = new Card();
        petCard.add(nameLabel);
        petCard.add(speciesLabel);
        petCard.add(imagePanel);
        petCard.add(statRow(hungerLabel, hungerBar));
        petCard.add(statRow(happinessLabel, happinessBar));
        petCard.add(statRow(healthLabel, healthBar));
        // The card draws its own background, so its contents are see-through.
        imagePanel.setOpaque(false);

        // Under the card: pet actions, including the frisbee game, and any error.
        JPanel actions = new JPanel(new GridLayout(1, 3, 10, 0));
        actions.add(feedButton);
        actions.add(medicineButton);
        actions.add(frisbeeButton);

        ThemeManager.setMessageColor(errorLabel, "App.error");
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 4));
        bottom.add(actions, BorderLayout.CENTER);
        bottom.add(errorLabel, BorderLayout.SOUTH);

        JPanel petColumn = new JPanel(new BorderLayout(0, 8));
        petColumn.add(petCard, BorderLayout.CENTER);
        petColumn.add(bottom, BorderLayout.SOUTH);

        setLayout(new BorderLayout(14, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));
        add(header, BorderLayout.NORTH);
        add(petColumn, BorderLayout.CENTER);
    }

    private JPanel statRow(JLabel label, StatBar bar) {
        label.setPreferredSize(new Dimension(130, 22));
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.add(label, BorderLayout.WEST);
        row.add(bar, BorderLayout.CENTER);
        return row;
    }

    /** Shows the AI chat to the right of the pet. */
    public void addChatPanel(JComponent chatPanel) {
        chatPanel.setPreferredSize(new Dimension(270, 300));
        add(chatPanel, BorderLayout.EAST);
    }

    /** A rounded frame around the pet, in the current theme's colours. */
    private static final class Card extends JPanel {

        private Card() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(UIManager.getColor("controlShadow"));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g.dispose();
        }
    }

    /** A rounded bar showing a value out of 10. */
    private static final class StatBar extends JComponent {

        private int value;

        private void setValue(int value) {
            this.value = Math.max(0, Math.min(10, value));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int top = (getHeight() - 10) / 2;
            boolean dark = ThemeManager.isDarkMode();
            g.setColor(new Color(dark ? 0x525C6B : 0xFFFFFF));
            g.fillRoundRect(0, top, getWidth(), 10, 10, 10);
            g.setColor(new Color(dark ? 0xA8CAFF : 0x4A5FA8));
            g.fillRoundRect(0, top, getWidth() * value / 10, 10, 10, 10);
            g.dispose();
        }
    }

    public void setFeedAction(Runnable action) { feedButton.addActionListener(event -> action.run()); }

    public void setMedicineAction(Runnable action) { medicineButton.addActionListener(event -> action.run()); }

    public void setBackAction(Runnable action) {
        backButton.addActionListener(evt -> action.run());
    }

    private void loadPicture(String imageUrl) {
        imageLabel.setIcon(null);
        imageLabel.setText("Loading your pet...");

        new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws IOException {
                URLConnection connection = new URL(imageUrl).openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);

                final BufferedImage image;

                try (InputStream input = connection.getInputStream()) {
                    image = ImageIO.read(input);
                }

                if (image == null) {
                    throw new IOException("Unsupported image format.");
                }

                double scale = Math.min(
                        320.0 / image.getWidth(),
                        220.0 / image.getHeight()
                );

                int width = Math.max(1, (int) (image.getWidth() * scale));
                int height = Math.max(1, (int) (image.getHeight() * scale));

                BufferedImage resized = new BufferedImage(
                        width, height, BufferedImage.TYPE_INT_ARGB
                );

                Graphics2D graphics = resized.createGraphics();

                try {
                    graphics.setRenderingHint(
                            RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR
                    );
                    graphics.drawImage(image, 0, 0, width, height, null);
                } finally {
                    graphics.dispose();
                }

                return new ImageIcon(resized);
            }

            @Override
            protected void done() {
                if (!imageUrl.equals(displayedImageUrl)) {
                    return;
                }

                try {
                    imageLabel.setIcon(get());
                    imageLabel.setText("");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    displayedImageUrl = "";
                    imageLabel.setText("Picture loading was interrupted.");
                } catch (ExecutionException e) {
                    displayedImageUrl = "";
                    imageLabel.setText("Could not load your pet's picture.");
                }
            }
        }.execute();
    }

    public void setFrisbeeAction(Runnable action) {
        frisbeeButton.addActionListener(event -> action.run());
    }

    public Image getPetImage() {
        Icon icon = imageLabel.getIcon();

        if (icon instanceof ImageIcon) {
            return ((ImageIcon) icon).getImage();
        }

        return null;
    }

    @Override
    public void stateChanged() {
        InteractWithPetState state = viewModel.getState();

        nameLabel.setText("Name: " + state.getPetName());
        speciesLabel.setText("Species: " + state.getSpecies());
        hungerLabel.setText("Hunger: " + state.getHunger() + "/10");
        happinessLabel.setText("Happiness: " + state.getHappiness() + "/10");
        healthLabel.setText("Health: " + state.getHealth() + "/10");
        hungerBar.setValue(state.getHunger());
        happinessBar.setValue(state.getHappiness());
        healthBar.setValue(state.getHealth());
        errorLabel.setText(state.getErrorMessage());

        String imageUrl = state.getImageUrl();

        if (imageUrl == null || imageUrl.isEmpty()) {
            displayedImageUrl = "";
            imageLabel.setIcon(null);
            imageLabel.setText("No pet picture.");
        } else if (!imageUrl.equals(displayedImageUrl)) {
            displayedImageUrl = imageUrl;
            loadPicture(imageUrl);
        }
    }
}
