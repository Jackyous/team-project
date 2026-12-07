package data_access;

import entity.GambleGame;
import entity.GambleOutcome;
import use_case.gamble.GambleDraw;
import use_case.gamble.GambleOutcomeGateway;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Full 54-card reshuffle before every draw. Failed rounds never retry a draw automatically. */
public final class DeckOfCardsGateway implements GambleOutcomeGateway {
    private final HttpClient client;
    private final URI base;
    private String deckId;

    public DeckOfCardsGateway() {
        this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build(),
                URI.create("https://deckofcardsapi.com/"));
    }

    /** Injectable transport/base for deterministic HTTP tests without the public service. */
    public DeckOfCardsGateway(HttpClient client, URI base) {
        this.client = client;
        this.base = base;
    }

    @Override public synchronized GambleDraw draw(GambleGame game) throws IOException {
        if (game == null || !game.isCardGame()) {
            throw new IllegalArgumentException("Please select a card game.");
        }
        try {
            JSONObject shuffled;
            if (deckId == null) {
                shuffled = request("api/deck/new/shuffle/?deck_count=1&jokers_enabled=true");
                String id = shuffled.getString("deck_id");
                if (!id.matches("[a-zA-Z0-9]+")) { throw new IOException("Invalid deck ID."); }
                deckId = id;
            } else {
                shuffled = request("api/deck/" + deckId + "/shuffle/");
            }
            if (shuffled.getInt("remaining") != 54) {
                throw new IOException("Expected a complete deck with two jokers.");
            }
            JSONObject drawn = request("api/deck/" + deckId + "/draw/?count=1");
            JSONArray cards = drawn.getJSONArray("cards");
            if (cards.length() != 1 || drawn.getInt("remaining") != 53) {
                throw new IOException("Incomplete card response.");
            }
            JSONObject card = cards.getJSONObject(0);
            GambleOutcome outcome = GambleOutcome.fromCardCode(game, card.getString("code"));
            JSONObject images = card.optJSONObject("images");
            String image = images == null ? card.optString("image", "")
                    : images.optString("png", card.optString("image", ""));
            // The card code determines the outcome; an absent image is not a failed draw.
            return new GambleDraw(outcome, image);
        } catch (IOException exception) {
            deckId = null;
            throw exception;
        } catch (RuntimeException exception) {
            deckId = null;
            throw new IOException("Invalid card service response.", exception);
        }
    }

    private JSONObject request(String path) throws IOException {
        HttpRequest request = HttpRequest.newBuilder(base.resolve(path)).timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json").header("User-Agent", "VirtualPet-CSC207/1.0").GET().build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) { throw new IOException("Card service is unavailable."); }
            JSONObject body = new JSONObject(response.body());
            if (!body.getBoolean("success")) { throw new IOException("Card service could not complete the request."); }
            return body;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Card request interrupted.", exception);
        }
    }
}
