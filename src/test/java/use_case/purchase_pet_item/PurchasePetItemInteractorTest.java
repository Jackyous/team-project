package use_case.purchase_pet_item;

import entity.Inventory;
import entity.Item;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PurchasePetItemInteractorTest {
    private final Catalog catalog = new Catalog();
    private final PurchaseStore store = new PurchaseStore();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final PurchasePetItemInteractor interactor =
            new PurchasePetItemInteractor(catalog, store, presenter);

    @Test
    void buysSelectedItemUsingCatalogPriceAndPresentsUpdatedState() {
        interactor.execute(new PurchasePetItemInputData("Paul", "basic_food"));

        assertEquals(1, store.purchaseCalls);
        assertEquals("Paul", store.username);
        assertEquals("basic_food", store.itemId);
        assertEquals(10, store.price);
        assertEquals(40, store.balance);
        assertEquals(3, store.quantity);
        assertNotNull(presenter.output);
        assertEquals("basic_food", presenter.output.getItemId());
        assertEquals("Basic food", presenter.output.getItemName());
        assertEquals(40, presenter.output.getRemainingCoins());
        assertEquals(3, presenter.output.getQuantityOwned());
        assertEquals(1, presenter.successes);
        assertEquals(0, presenter.failures);
    }

    @Test
    void spendingExactlyAvailableCoinsSucceedsWithZeroRemaining() {
        store.balance = 10;

        interactor.execute(new PurchasePetItemInputData("Paul", "basic_food"));

        assertEquals(0, presenter.output.getRemainingCoins());
        assertEquals(3, presenter.output.getQuantityOwned());
        assertEquals(1, store.purchaseCalls);
        assertEquals(0, presenter.failures);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void missingUsernameDoesNotLookUpItemOrSpendCoins(String username) {
        interactor.execute(new PurchasePetItemInputData(username, "basic_food"));

        assertEquals("Please log in first.", presenter.error);
        assertEquals(0, catalog.lookups);
        assertNoPurchase();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void missingItemDoesNotLookUpItemOrSpendCoins(String itemId) {
        interactor.execute(new PurchasePetItemInputData("Paul", itemId));

        assertEquals("Please select an item.", presenter.error);
        assertEquals(0, catalog.lookups);
        assertNoPurchase();
    }

    @Test
    void unavailableItemDoesNotSpendCoins() {
        interactor.execute(new PurchasePetItemInputData("Paul", "removed_item"));

        assertEquals("This item is not available.", presenter.error);
        assertEquals(1, catalog.lookups);
        assertNoPurchase();
    }

    @Test
    void insufficientCoinsPreserveMoneyAndInventoryAndShowFailure() {
        store.balance = 9;

        interactor.execute(new PurchasePetItemInputData("Paul", "basic_food"));

        assertEquals("Not enough coins.", presenter.error);
        assertEquals(9, store.balance);
        assertEquals(2, store.quantity);
        assertEquals(1, store.purchaseCalls);
        assertEquals(0, store.quantityReads);
        assertEquals(0, presenter.successes);
        assertEquals(1, presenter.failures);
    }

    @Test
    void rejectedPurchaseShowsStorageValidationMessage() {
        store.failure = new IllegalArgumentException("Account is invalid.");

        interactor.execute(new PurchasePetItemInputData("Paul", "basic_food"));

        assertEquals("Account is invalid.", presenter.error);
        assertEquals(0, presenter.successes);
        assertEquals(1, presenter.failures);
        assertEquals(0, store.quantityReads);
    }

    @Test
    void failedWriteShowsRetryMessageAndDoesNotPresentSuccess() {
        store.failure = new UncheckedIOException(new IOException("disk unavailable"));

        interactor.execute(new PurchasePetItemInputData("Paul", "basic_food"));

        assertEquals("Could not save your purchase. Please try again.", presenter.error);
        assertEquals(50, store.balance);
        assertEquals(2, store.quantity);
        assertEquals(0, store.quantityReads);
        assertEquals(0, presenter.successes);
        assertEquals(1, presenter.failures);
    }

    private void assertNoPurchase() {
        assertEquals(0, store.purchaseCalls);
        assertEquals(50, store.balance);
        assertEquals(2, store.quantity);
        assertEquals(0, presenter.successes);
        assertEquals(1, presenter.failures);
    }

    private static final class Catalog implements PurchasePetItemDataAccessInterface {
        private final Item food = new Item("basic_food", "Basic food", Item.Type.FOOD, 10, 15);
        private int lookups;
        @Override public Item findItemById(String itemId) {
            lookups++;
            return food.getId().equals(itemId) ? food : null;
        }
        @Override public Inventory getOrCreateInventory(String username) {
            throw new AssertionError("Purchases must use the shared transaction operation");
        }
        @Override public void saveInventory(Inventory inventory) {
            throw new AssertionError("Purchase must not save inventory separately from coins");
        }
    }

    private static final class PurchaseStore implements PurchasePetItemTransactionDataAccessInterface {
        private int balance = 50;
        private int quantity = 2;
        private int purchaseCalls;
        private int quantityReads;
        private String username;
        private String itemId;
        private int price;
        private RuntimeException failure;
        @Override public int purchasePetItem(String user, String item, int cost) {
            purchaseCalls++;
            username = user;
            itemId = item;
            price = cost;
            if (failure != null) { throw failure; }
            if (balance < cost) { throw new IllegalStateException("Not enough coins."); }
            balance -= cost;
            quantity++;
            return balance;
        }
        @Override public int getPetItemQuantity(String user, String item) {
            quantityReads++;
            assertEquals(username, user);
            assertEquals(itemId, item);
            return quantity;
        }
    }

    private static final class RecordingPresenter implements PurchasePetItemOutputBoundary {
        private PurchasePetItemOutputData output;
        private String error;
        private int successes;
        private int failures;
        @Override public void prepareSuccessView(PurchasePetItemOutputData outputData) {
            output = outputData;
            successes++;
        }
        @Override public void prepareFailView(String message) {
            error = message;
            failures++;
        }
    }
}
