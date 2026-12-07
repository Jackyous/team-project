package use_case.gamble;

import entity.GambleBet;
import entity.GambleResult;
import java.io.IOException;

public final class GambleInteractor implements GambleInputBoundary {
    private final GambleCoinDataAccessInterface coins;
    private final GambleOutcomeGateway outcomes;
    private final GambleOutputBoundary presenter;

    public GambleInteractor(GambleCoinDataAccessInterface coins, GambleOutcomeGateway outcomes,
            GambleOutputBoundary presenter) {
        this.coins = coins;
        this.outcomes = outcomes;
        this.presenter = presenter;
    }

    @Override public void load() {
        try {
            String username = requireUser();
            presenter.prepareBalanceView(coins.getCoinBalance(username));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            presenter.prepareFailView(exception.getMessage(), null);
        }
    }

    @Override public synchronized void execute(GambleInputData input) {
        Integer available = null;
        final GambleOutputData output;
        try {
            String username = requireUser();
            available = coins.getCoinBalance(username);
            if (input == null || input.getStake() == null || !input.getStake().strip().matches("[1-7]")) {
                throw new IllegalArgumentException("Bet must be a whole number from 1 to 7 coins.");
            }
            GambleBet bet = new GambleBet(input.getGame(), Integer.parseInt(input.getStake().strip()),
                    input.getFirstGuess(), input.getSecondGuess());
            // Reject invalid guesses, insufficient coins and overflow before requesting an outcome.
            bet.validateBalance(available);
            GambleDraw draw = outcomes.draw(bet.getGame());
            if (!username.equals(coins.getCurrentUsername())) {
                throw new IllegalStateException("Your account changed. Reopen Gamble with Coins.");
            }
            GambleResult result = bet.resolve(draw.getOutcome(), available);
            coins.saveRound(username, result);
            output = new GambleOutputData(result, draw.getImageUrl());
        } catch (IOException exception) {
            presenter.prepareFailView("Could not complete the round. Your coins were not changed. Please try again.", null);
            return;
        } catch (IllegalArgumentException exception) {
            presenter.prepareFailView(exception.getMessage(), available);
            return;
        } catch (IllegalStateException exception) {
            presenter.prepareFailView(exception.getMessage(), null);
            return;
        }
        // A result is shown only after its complete balance update has been saved.
        presenter.prepareSuccessView(output);
    }

    private String requireUser() {
        String username = coins.getCurrentUsername();
        if (username == null || username.isBlank()) {
            throw new IllegalStateException("Please sign in to gamble with coins.");
        }
        return username;
    }
}
