package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import entity.GambleGame;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.gamble.GambleDraw;

class DeckOfCardsGatewayTest {
  private HttpServer server;
  private DeckOfCardsGateway gateway;
  private final Queue<String> responses = new ConcurrentLinkedQueue<>();
  private final List<String> requests = new ArrayList<>();

  @BeforeEach
  void start() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/",
        exchange -> {
          requests.add(exchange.getRequestURI().toString());
          String response = responses.poll();
          int status = response == null ? 503 : 200;
          byte[] bytes =
              (response == null ? "Unavailable" : response).getBytes(StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(status, bytes.length);
          try (java.io.OutputStream body = exchange.getResponseBody()) {
            body.write(bytes);
          }
        });
    server.start();
    gateway =
        new DeckOfCardsGateway(
            HttpClient.newHttpClient(),
            URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/"));
  }

  @AfterEach
  void stop() {
    server.stop(0);
  }

  private void shuffle() {
    responses.add("{\"success\":true,\"deck_id\":\"test123\",\"remaining\":54}");
  }

  private void draw(String code) {
    responses.add(
        "{\"success\":true,\"remaining\":53,\"cards\":[{\"code\":\""
            + code
            + "\",\"images\":{\"png\":\"https://deckofcardsapi.com/static/img/"
            + code
            + ".png\"}}]}");
  }

  @Test
  void createsWithJokersAndRestoresAll54CardsBeforeEachDraw() throws Exception {
    shuffle();
    draw("X1");
    shuffle();
    draw("X2");
    GambleDraw first = gateway.draw(GambleGame.CARD_EXACT);
    GambleDraw second = gateway.draw(GambleGame.CARD_SUIT);
    assertEquals(52, first.getOutcome().getIndex());
    assertEquals(53, second.getOutcome().getIndex());
    assertTrue(first.getImageUrl().endsWith("X1.png"));
    assertTrue(second.getImageUrl().endsWith("X2.png"));
    assertEquals(
        List.of(
            "/api/deck/new/shuffle/?deck_count=1&jokers_enabled=true",
            "/api/deck/test123/draw/?count=1",
            "/api/deck/test123/shuffle/",
            "/api/deck/test123/draw/?count=1"),
        requests);
  }

  @Test
  void missingImageIsStillValidDrawAndDoesNotRedraw() throws Exception {
    shuffle();
    responses.add("{\"success\":true,\"remaining\":53,\"cards\":[{\"code\":\"0H\"}]}");
    assertEquals("10 of Hearts", gateway.draw(GambleGame.CARD_RANK).getOutcome().getLabel());
    assertEquals(2, requests.size());
  }

  @Test
  void rejectsIncompleteDeckAndStartsFreshOnTheNextExplicitAttempt() throws Exception {
    responses.add("{\"success\":true,\"deck_id\":\"bad\",\"remaining\":52}");
    assertThrows(IOException.class, () -> gateway.draw(GambleGame.CARD_SUIT));
    assertEquals(1, requests.size());
    shuffle();
    draw("AS");
    assertEquals(0, gateway.draw(GambleGame.CARD_EXACT).getOutcome().getIndex());
    assertTrue(requests.get(1).contains("/new/shuffle/"));
  }

  @Test
  void rejectsMalformedOrUnsuccessfulResponsesWithoutRetrying() {
    for (String body :
        List.of(
            "not json",
            "{\"success\":false}",
            "{\"success\":true,\"deck_id\":\"../unsafe\",\"remaining\":54}")) {
      int before = requests.size();
      responses.add(body);
      assertThrows(IOException.class, () -> gateway.draw(GambleGame.CARD_RANK));
      assertEquals(before + 1, requests.size());
    }
    assertThrows(IOException.class, () -> gateway.draw(GambleGame.CARD_RANK));
  }

  @Test
  void rejectsInvalidDrawBeforeReportingAnOutcome() {
    for (String body :
        List.of(
            "{\"success\":true,\"remaining\":53,\"cards\":[]}",
            "{\"success\":true,\"remaining\":53,\"cards\":[{\"code\":\"X3\"}]}",
            "{\"success\":true,\"remaining\":52,\"cards\":[{\"code\":\"AS\"}]}")) {
      shuffle();
      responses.add(body);
      assertThrows(IOException.class, () -> gateway.draw(GambleGame.CARD_EXACT));
    }
    assertEquals(6, requests.size());
  }

  @Test
  void localGamesNeverUseTheCardService() throws Exception {
    DefaultGambleOutcomeGateway local =
        new DefaultGambleOutcomeGateway(
            new Random(1),
            game -> {
              throw new AssertionError("Local games must not contact the API");
            });
    for (GambleGame game :
        List.of(GambleGame.COIN_FLIP, GambleGame.DICE_ONE_FACE, GambleGame.DICE_TWO_FACES)) {
      boolean[] seen = new boolean[game.getOutcomeCount()];
      for (int i = 0; i < 100; i++) {
        int index = local.draw(game).getOutcome().getIndex();
        assertTrue(index >= 0 && index < seen.length);
        seen[index] = true;
      }
      for (boolean outcome : seen) {
        assertTrue(outcome);
      }
    }
  }
}
