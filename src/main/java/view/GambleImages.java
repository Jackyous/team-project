package view;

import entity.GambleGame;
import use_case.gamble.GambleOutputData;
import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;

/** Images are optional decoration; loading one must never request another game outcome. */
public final class GambleImages {
    private GambleImages() { }

    public static Icon load(GambleOutputData output) throws IOException {
        BufferedImage image;
        if (output.getGame().isCardGame()) {
            try {
                URI uri = URI.create(output.getImageUrl());
                if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getUserInfo() != null
                        || !("deckofcardsapi.com".equalsIgnoreCase(uri.getHost())
                        || "www.deckofcardsapi.com".equalsIgnoreCase(uri.getHost()))
                        || (uri.getPort() != -1 && uri.getPort() != 443)
                        || !uri.getPath().startsWith("/static/img/")) {
                    throw new IOException("Card image unavailable.");
                }
                URLConnection connection = uri.toURL().openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setRequestProperty("User-Agent", "VirtualPet-CSC207/1.0");
                try (InputStream input = connection.getInputStream()) {
                    byte[] bytes = input.readNBytes(2_000_001);
                    if (bytes.length > 2_000_000) { throw new IOException("Card image is too large."); }
                    image = ImageIO.read(new ByteArrayInputStream(bytes));
                }
            } catch (IllegalArgumentException | NullPointerException exception) {
                throw new IOException("Card image unavailable.", exception);
            }
        } else {
            String name = output.getGame() == GambleGame.COIN_FLIP
                    ? (output.getOutcomeIndex() == 0 ? "coin-heads.png" : "coin-tails.png")
                    : "dice-" + (output.getOutcomeIndex() + 1) + ".png";
            try (InputStream input = GambleImages.class.getResourceAsStream("/gamble/" + name)) {
                if (input == null) { throw new IOException("Game image missing."); }
                image = ImageIO.read(input);
            }
        }
        if (image == null) { throw new IOException("Unsupported image."); }
        double scale = Math.min(210.0 / image.getWidth(), 210.0 / image.getHeight());
        int width = Math.max(1, (int) Math.round(image.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(image.getHeight() * scale));
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = scaled.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.drawImage(image, 0, 0, width, height, null);
        graphics.dispose();
        return new ImageIcon(scaled, output.getOutcomeLabel());
    }
}
