package use_case.purchase_pet_item;

import entity.Item;
import java.io.UncheckedIOException;

public class PurchasePetItemInteractor
        implements PurchasePetItemInputBoundary {

    private final PurchasePetItemDataAccessInterface itemDataAccess;
    private final PurchasePetItemTransactionDataAccessInterface transactionDataAccess;
    private final PurchasePetItemOutputBoundary presenter;

    public PurchasePetItemInteractor(
            PurchasePetItemDataAccessInterface itemDataAccess,
            PurchasePetItemTransactionDataAccessInterface transactionDataAccess,
            PurchasePetItemOutputBoundary presenter) {
        this.itemDataAccess = itemDataAccess;
        this.transactionDataAccess = transactionDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(PurchasePetItemInputData inputData) {
        String username = inputData.getUsername();
        String itemId = inputData.getItemId();

        if (username == null || username.isBlank()) {
            presenter.prepareFailView("Please log in first.");
            return;
        }

        if (itemId == null || itemId.isBlank()) {
            presenter.prepareFailView("Please select an item.");
            return;
        }

        Item item = itemDataAccess.findItemById(itemId);

        if (item == null) {
            presenter.prepareFailView("This item is not available.");
            return;
        }

        int remainingCoins;
        int quantityOwned;

        try {
            remainingCoins = transactionDataAccess.purchasePetItem(
                    username, itemId, item.getPrice());

            quantityOwned = transactionDataAccess.getPetItemQuantity(
                    username, itemId);
        }
        catch (IllegalArgumentException | IllegalStateException exception) {
            presenter.prepareFailView(exception.getMessage());
            return;
        }
        catch (UncheckedIOException exception) {
            presenter.prepareFailView(
                    "Could not save your purchase. Please try again.");
            return;
        }

        PurchasePetItemOutputData outputData =
                new PurchasePetItemOutputData(
                        item.getId(),
                        item.getName(),
                        remainingCoins,
                        quantityOwned);

        presenter.prepareSuccessView(outputData);
    }
}