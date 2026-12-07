package use_case.record_transaction;

import entity.Transaction;
import entity.TransactionDescription;
import use_case.validation.MoneyInputValidator;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * The Record Transaction Interactor.
 */
public class RecordTransactionInteractor
        implements RecordTransactionInputBoundary {

    private final RecordTransactionDataAccessInterface transactionDataAccess;
    private final RecordTransactionOutputBoundary transactionPresenter;
    private final Clock clock;

    public RecordTransactionInteractor(
            RecordTransactionDataAccessInterface transactionDataAccess,
            RecordTransactionOutputBoundary transactionPresenter) {

        this(transactionDataAccess, transactionPresenter, Clock.systemUTC());
    }

    public RecordTransactionInteractor(
            RecordTransactionDataAccessInterface transactionDataAccess,
            RecordTransactionOutputBoundary transactionPresenter,
            Clock clock) {
        this.clock = clock.withZone(ZoneOffset.UTC);
        this.transactionDataAccess = transactionDataAccess;
        this.transactionPresenter = transactionPresenter;
    }

    @Override
    public void execute(RecordTransactionInputData inputData) {
        final String accountId = transactionDataAccess.getCurrentUsername();

        if (accountId == null || accountId.isBlank()) {
            transactionPresenter.prepareFailView(
                    "Please sign in before recording a transaction.");
            return;
        }

        if (inputData == null || inputData.getAmount() == null
                || inputData.getAmount().isBlank()) {
            transactionPresenter.prepareFailView("Please enter an amount.");
            return;
        }

        final BigDecimal amount;
        try {
            amount = MoneyInputValidator.parsePositive(inputData.getAmount(), "Amount");
        }
        catch (IllegalArgumentException exception) {
            transactionPresenter.prepareFailView(exception.getMessage());
            return;
        }

        final Transaction transaction;
        try {
            transaction = new Transaction(
                    amount,
                    inputData.getType(),
                    LocalDate.now(clock),
                    TransactionDescription.requireValid(inputData.getDescription()));
        }
        catch (IllegalArgumentException exception) {
            transactionPresenter.prepareFailView(exception.getMessage());
            return;
        }

        try {
            transactionDataAccess.save(accountId, transaction);
        }
        catch (IOException exception) {
            transactionPresenter.prepareFailView(
                    "Could not save the transaction. Please try again.");
            return;
        }

        transactionPresenter.prepareSuccessView();
    }
}
