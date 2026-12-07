package use_case.transaction_history;

import entity.Transaction;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/** Read-only history of today plus the previous 60 UTC dates. */
public final class TransactionHistoryInteractor implements TransactionHistoryInputBoundary {
    private final TransactionHistoryDataAccessInterface dataAccess;
    private final TransactionHistoryOutputBoundary presenter;
    private final Clock clock;

    public TransactionHistoryInteractor(TransactionHistoryDataAccessInterface dataAccess,
            TransactionHistoryOutputBoundary presenter) {
        this(dataAccess, presenter, Clock.systemUTC());
    }

    public TransactionHistoryInteractor(TransactionHistoryDataAccessInterface dataAccess,
            TransactionHistoryOutputBoundary presenter, Clock clock) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.clock = clock.withZone(ZoneOffset.UTC);
    }

    @Override
    public void execute() {
        String username = dataAccess.getCurrentUsername();
        if (username == null || username.isBlank()) {
            presenter.prepareFailView("Please sign in to view transaction history.");
            return;
        }
        LocalDate today = LocalDate.now(clock);
        LocalDate firstDay = today.minusDays(60);
        final List<Transaction> records;
        try {
            records = dataAccess.getTransactions(username);
        } catch (IllegalStateException | UncheckedIOException exception) {
            presenter.prepareFailView("Could not load transaction history. Please try again.");
            return;
        }
        List<TransactionHistoryOutputData.Entry> entries = new ArrayList<>();
        // Reverse recording order, including same-day entries; do not modify the store.
        for (int i = records.size() - 1; i >= 0; i--) {
            Transaction record = records.get(i);
            if (!record.getDate().isBefore(firstDay) && !record.getDate().isAfter(today)) {
                entries.add(new TransactionHistoryOutputData.Entry(record.getDescription(),
                        record.getType().name(), record.getAmount()));
            }
        }
        presenter.prepareSuccessView(new TransactionHistoryOutputData(firstDay, today, entries));
    }
}
