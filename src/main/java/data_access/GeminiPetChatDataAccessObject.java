package data_access;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.chat_with_pet.PetChatDataAccessInterface;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Talks to the Gemini API. Chat memory lasts until the application closes. */
public class GeminiPetChatDataAccessObject implements PetChatDataAccessInterface {

    private static final String BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/";

    // Tried in this order. The Lite model goes first because it allows many more
    // free requests; the second is the backup when the first one cannot answer.
    private static final String[] MODELS = {"gemini-3.5-flash-lite", "gemini-3.6-flash"};

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();
    private final String baseUrl;
    private final String apiKey;
    private final long retryDelayMillis;

    // Earlier turns of each conversation, so the model remembers the context.
    private final Map<String, List<JSONObject>> histories = new HashMap<>();

    public GeminiPetChatDataAccessObject(String apiKey) {
        this(BASE_URL, apiKey, 2000L);
    }

    // Public so that tests can point at a local fake server.
    public GeminiPetChatDataAccessObject(String baseUrl, String apiKey, long retryDelayMillis) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.retryDelayMillis = retryDelayMillis;
    }

    @Override
    public String reply(String conversationId, String persona, String message)
            throws IOException, InterruptedException {
        if (apiKey.isEmpty()) {
            throw new IOException("Set the GEMINI_API_KEY environment variable to chat.");
        }

        JSONObject userTurn = new JSONObject()
                .put("role", "user")
                .put("parts", new JSONArray().put(new JSONObject().put("text", message)));

        List<JSONObject> contents;
        synchronized (histories) {
            contents = new ArrayList<>(histories.getOrDefault(conversationId, List.of()));
        }
        contents.add(userTurn);

        JSONObject body = new JSONObject()
                .put("systemInstruction", new JSONObject()
                        .put("parts", new JSONArray().put(new JSONObject().put("text", persona))))
                .put("contents", new JSONArray(contents));

        HttpResponse<String> response = send(body.toString());

        if (response.statusCode() != 200) {
            System.err.println("Gemini error " + response.statusCode() + ": " + response.body());
            throw new IOException(describe(response.statusCode()));
        }

        final JSONObject content;
        final StringBuilder text = new StringBuilder();
        try {
            content = new JSONObject(response.body())
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content");
            JSONArray parts = content.getJSONArray("parts");
            for (int i = 0; i < parts.length(); i++) {
                JSONObject part = parts.getJSONObject(i);
                if (!part.optBoolean("thought")) {
                    text.append(part.optString("text"));
                }
            }
        } catch (JSONException e) {
            System.err.println("Unexpected Gemini response: " + response.body());
            throw new IOException("Your pet had nothing to say. Try again.", e);
        }

        if (text.toString().isBlank()) {
            throw new IOException("Your pet had nothing to say. Try again.");
        }

        // Remember the turn only after it succeeds. Only the text is kept, so the
        // history works with whichever model answers next.
        synchronized (histories) {
            List<JSONObject> history =
                    histories.computeIfAbsent(conversationId, key -> new ArrayList<>());
            history.add(userTurn);
            history.add(new JSONObject()
                    .put("role", "model")
                    .put("parts", new JSONArray()
                            .put(new JSONObject().put("text", text.toString()))));
        }
        return text.toString().trim();
    }

    @Override
    public void clear(String conversationId) {
        synchronized (histories) {
            histories.remove(conversationId);
        }
    }

    /** Tries each model once, then waits briefly and tries the first one again. */
    private HttpResponse<String> send(String body) throws IOException, InterruptedException {
        HttpResponse<String> response = null;

        for (int attempt = 0; attempt <= MODELS.length; attempt++) {
            if (attempt == MODELS.length) {
                Thread.sleep(retryDelayMillis);
            }
            String model = MODELS[attempt % MODELS.length];
            try {
                response = post(model, body);
            } catch (HttpTimeoutException e) {
                System.err.println(model + " timed out.");
                continue;
            } catch (IOException e) {
                throw new IOException("Network error. Check your connection and try again.", e);
            }

            if (!canTryAgain(response.statusCode())) {
                return response;
            }
            System.err.println(model + " returned " + response.statusCode() + ": " + response.body());
        }

        if (response == null) {
            throw new IOException("The model took too long to answer. Try again.");
        }
        return response;
    }

    private HttpResponse<String> post(String model, String body)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + model + ":generateContent"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    /** Busy, over the limit, missing model, or a server fault: another try may work. */
    private static boolean canTryAgain(int status) {
        return status == 404 || status == 429 || status == 500
                || status == 502 || status == 503 || status == 504;
    }

    private static String describe(int status) {
        if (status == 429) {
            return "Chat limit reached. Wait a bit and try again.";
        }
        if (status == 503) {
            return "The model is busy. Try again soon.";
        }
        if (status == 400 || status == 401 || status == 403) {
            return "Request rejected (" + status + "). Check your API key.";
        }
        return "Chat request failed (status " + status + ").";
    }
}
