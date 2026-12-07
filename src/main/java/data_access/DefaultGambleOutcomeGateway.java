package data_access;

import entity.GambleGame;
import entity.GambleOutcome;
import use_case.gamble.GambleDraw;
import use_case.gamble.GambleOutcomeGateway;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Random;

/** Local uniform coin/die outcomes; only card games call the external API. */
public final class DefaultGambleOutcomeGateway implements GambleOutcomeGateway {
    private final Random random;
    private final GambleOutcomeGateway cards;

    public DefaultGambleOutcomeGateway() {
        this(new SecureRandom(), new DeckOfCardsGateway());
    }

    public DefaultGambleOutcomeGateway(Random random, GambleOutcomeGateway cards) {
        this.random = random;
        this.cards = cards;
    }

    @Override public GambleDraw draw(GambleGame game) throws IOException {
        if (game.isCardGame()) { return cards.draw(game); }
        return new GambleDraw(new GambleOutcome(game, random.nextInt(game.getOutcomeCount())), null);
    }
}
