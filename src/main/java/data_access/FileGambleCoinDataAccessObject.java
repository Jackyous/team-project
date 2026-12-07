package data_access;

import entity.GambleResult;
import use_case.gamble.GambleCoinDataAccessInterface;
import use_case.login.LoginUserDataAccessInterface;
import java.io.IOException;

/** Uses the same coinBalance as rewards and the pet shop, never the money wallet. */
public final class FileGambleCoinDataAccessObject implements GambleCoinDataAccessInterface {
    private final LoginUserDataAccessInterface users;
    private final FileBudgetDataAccessObject store;

    public FileGambleCoinDataAccessObject(LoginUserDataAccessInterface users, FileBudgetDataAccessObject store) {
        this.users = users;
        this.store = store;
    }

    @Override public String getCurrentUsername() { return users.getCurrentUsername(); }
    @Override public int getCoinBalance(String username) {
        try {
            int balance = store.getCoinBalance(username);
            if (balance < 0) { throw new IllegalStateException("Invalid coin balance."); }
            return balance;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Could not read your coin balance.", exception);
        }
    }

    @Override public void saveRound(String username, GambleResult result) throws IOException {
        if (!username.equals(getCurrentUsername())) {
            throw new IllegalStateException("Your account changed. Reopen Gamble with Coins.");
        }
        store.updateCoinBalance(username, result.getBefore(), result.getAfter());
    }
}
