package data_access;

import entity.Budget;
import entity.Transaction;
import entity.Wallet;
import entity.BudgetCategory;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.set_budget.SetBudgetDataAccessInterface;
import use_case.view_budget_progress.ViewBudgetProgressBudgetDataAccessInterface;
import use_case.purchase_pet_item.PurchasePetItemTransactionDataAccessInterface;
import use_case.open_pet_shop.OpenPetShopDataAccessInterface;
import entity.Pet;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.time.Instant;

/** One shared instance per application owns all financial state in this file. */
public class FileBudgetDataAccessObject implements SetBudgetDataAccessInterface,
        ViewBudgetProgressBudgetDataAccessInterface,
        PurchasePetItemTransactionDataAccessInterface,
        OpenPetShopDataAccessInterface {
    private final Path file;
    private JSONObject data;

    public FileBudgetDataAccessObject(String jsonPath) {
        file = Path.of(jsonPath).toAbsolutePath();
        try {
            data = Files.exists(file)
                    ? new JSONObject(Files.readString(file, StandardCharsets.UTF_8))
                    : new JSONObject();
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read financial data.", exception);
        }
        // Invalid JSON fails visibly; it must never be replaced with an empty account.
    }

    private JSONObject copy() {
        return new JSONObject(data.toString());
    }

    private static JSONObject account(JSONObject root, String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("A username is required.");
        }
        if (!root.has(username)) {
            root.put(username, new JSONObject());
        }
        return root.getJSONObject(username);
    }

    private JSONObject account(String username) {
        JSONObject entry = data.optJSONObject(username);
        return entry == null ? new JSONObject() : entry;
    }

    /**
     * Publish memory only after a complete replacement file has reached disk.
     */
    private void commit(JSONObject next) throws IOException {
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "financial-", ".tmp");
        boolean moved = false;
        try {
            byte[] bytes = next.toString(2).getBytes(StandardCharsets.UTF_8);
            try (FileChannel channel = FileChannel.open(temporary, StandardOpenOption.WRITE)) {
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) {
                    channel.write(buffer);
                }
                channel.force(true);
            }
            // Fail without publishing if this filesystem cannot replace atomically.
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
            moved = true;
            data = next;
        } finally {
            if (!moved) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                }
            }
        }
    }

    private void save(JSONObject next) {
        try {
            commit(next);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not save financial data.", exception);
        }
    }

    @Override
    public synchronized void saveBudget(String username, Budget budget) {
        // Compatibility for legacy callers. New setup uses dated history.
        JSONObject next = copy();
        account(next, username).put("dailyLimit", budget.getLimit().toPlainString());
        save(next);
    }

    @Override
    public synchronized void saveWallet(String username, Wallet wallet) {
        if (getWallet(username) != null) {
            throw new IllegalStateException("Starting balance has already been set.");
        }
        JSONObject next = copy();
        account(next, username).put("balance", wallet.getBalance().toPlainString());
        save(next);
    }

    @Override
    public synchronized Wallet getWallet(String username) {
        JSONObject entry = account(username);
        return entry.has("balance")
                ? new Wallet(new BigDecimal(entry.getString("balance"))) : null;
    }

    @Override
    public synchronized boolean hasBudget(String username) {
        JSONObject entry = account(username);
        JSONObject history = entry.optJSONObject("budgetHistory");
        return entry.has("dailyLimit") || (history != null && history.length() > 0);
    }

    @Override
    public synchronized void saveBudgetEffectiveOn(String username, Budget budget, LocalDate date) {
        Objects.requireNonNull(budget);
        Objects.requireNonNull(date);
        JSONObject next = copy();
        JSONObject entry = account(next, username);
        if (!entry.has("budgetHistory")) {
            entry.put("budgetHistory", new JSONObject());
        }
        entry.getJSONObject("budgetHistory").put(date.toString(), budget.getLimit().toPlainString());

        // Categories take effect immediately, so they live outside the dated history.
        // An array keeps the order the user typed them in (the dropdown will use it).
        JSONArray savedCategories = new JSONArray();
        for (BudgetCategory category : budget.getCategories()) {
            savedCategories.put(new JSONObject()
                    .put("name", category.getName())
                    .put("amount", category.getAllocation().toPlainString()));
        }
        entry.put("categories", savedCategories);
        save(next);
    }

    public synchronized List<BudgetCategory> getCategories(String username) {
        JSONArray saved = account(username).optJSONArray("categories");
        List<BudgetCategory> result = new ArrayList<>();
        if (saved == null) {
            return result;
        }
        try {
            for (int i = 0; i < saved.length(); i++) {
                JSONObject record = saved.getJSONObject(i);
                result.add(new BudgetCategory(record.getString("name"),
                        new BigDecimal(record.getString("amount"))));
            }
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Could not read the saved budget categories.", exception);
        }
        return result;
    }

    @Override
    public synchronized void migrateLegacyBudget(String username, LocalDate today) {
        JSONObject entry = account(username);
        JSONObject history = entry.optJSONObject("budgetHistory");
        if (entry.has("dailyLimit") && (history == null || history.length() == 0)) {
            saveBudgetEffectiveOn(username,
                    new Budget(new BigDecimal(entry.getString("dailyLimit"))), today);
        }
    }

    public synchronized Budget getBudget(String username, LocalDate date) {
        JSONObject history = account(username).optJSONObject("budgetHistory");
        if (history == null) {
            return null;
        }
        LocalDate selected = null;
        for (String key : history.keySet()) {
            LocalDate effective = LocalDate.parse(key);
            if (!effective.isAfter(date) && (selected == null || effective.isAfter(selected))) {
                selected = effective;
            }
        }
        return selected == null ? null
                : new Budget(new BigDecimal(history.getString(selected.toString())));
    }

    public synchronized Budget getBudget(String username) {
        return getBudget(username, LocalDate.now(ZoneOffset.UTC));
    }

    @Override
    public synchronized BigDecimal getDailyLimit(String username) {
        return getDailyLimit(username, LocalDate.now(ZoneOffset.UTC));
    }

    @Override
    public synchronized BigDecimal getDailyLimit(String username, LocalDate date) {
        try {
            Budget budget = getBudget(username, date);
            return budget == null ? null : budget.getLimit();
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Could not read the saved daily budget.", exception);
        }
    }

    /**
     * Wallet and transaction are committed together, never separately.
     */
    public synchronized void recordTransaction(String username, Transaction transaction) throws IOException {
        Objects.requireNonNull(transaction);
        Wallet wallet = getWallet(username);
        if (wallet == null) {
            throw new IOException("Set your starting balance before recording transactions.");
        }
        BigDecimal balance = transaction.getType() == Transaction.Type.INCOME
                ? wallet.getBalance().add(transaction.getAmount())
                : wallet.getBalance().subtract(transaction.getAmount());
        JSONObject next = copy();
        JSONObject entry = account(next, username);
        entry.put("balance", balance.toPlainString());
        if (!entry.has("transactions")) {
            entry.put("transactions", new JSONArray());
        }
        JSONObject record = new JSONObject()
            .put("amount", transaction.getAmount().toPlainString())
            .put("type", transaction.getType().name())
            .put("date", transaction.getDate().toString())
            .put("description", transaction.getDescription());
        if (!transaction.getCategory().isEmpty()) {
            record.put("category", transaction.getCategory());
        }
        entry.getJSONArray("transactions").put(record);
        commit(next);
    }

    public synchronized List<Transaction> getTransactions(String username) {
        JSONArray records = account(username).optJSONArray("transactions");
        List<Transaction> result = new ArrayList<>();
        if (records != null) {
            for (int i = 0; i < records.length(); i++) {
                JSONObject record = records.getJSONObject(i);
                            result.add(new Transaction(new BigDecimal(record.getString("amount")),
                        Transaction.Type.valueOf(record.getString("type")),
                        LocalDate.parse(record.getString("date")),
                        record.isNull("description") ? "" : record.getString("description"),
                        record.optString("category", "")));
            }
        }
        return result;
    }

    public synchronized int getCoinBalance(String username) {
        JSONObject entry = account(username);
        return entry.has("coinBalance") ? entry.getInt("coinBalance") : 0;
    }

    public synchronized boolean hasClaimedReward(String username, LocalDate date) {
        JSONObject claims = account(username).optJSONObject("rewardClaims");
        return claims != null && claims.has(date.toString());
    }

    public synchronized int claimReward(String username, LocalDate date, int coins) {
        if (coins <= 0) {
            throw new IllegalArgumentException("Coins must be positive.");
        }
        if (hasClaimedReward(username, date)) {
            throw new IllegalStateException("Reward already claimed.");
        }
        int balance = Math.addExact(getCoinBalance(username), coins);
        JSONObject next = copy();
        JSONObject entry = account(next, username);
        entry.put("coinBalance", balance);
        if (!entry.has("rewardClaims")) {
            entry.put("rewardClaims", new JSONObject());
        }
        entry.getJSONObject("rewardClaims").put(date.toString(), coins);
        save(next);
        return balance;
    }

    public synchronized int spendCoins(String userId, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Coins spent must be positive.");
        }

        int currentBalance = getCoinBalance(userId);

        if (currentBalance < amount) {
            throw new IllegalStateException(
                    "You don't have enough coins.");
        }

        int newBalance = currentBalance - amount;

        JSONObject next = copy();
        account(next, userId).put("coinBalance", newBalance);

        save(next);
        return newBalance;
    }

    @Override
    public synchronized int purchasePetItem(
            String username, String itemId, int price) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("A username is required.");
        }

        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("An item ID is required.");
        }

        if (price <= 0) {
            throw new IllegalArgumentException("Price must be positive.");
        }

        int currentBalance = getCoinBalance(username);

        if (currentBalance < price) {
            throw new IllegalStateException(
                    "You don't have enough coins.");
        }

        JSONObject next = copy();
        JSONObject entry = account(next, username);

        if (!entry.has("petInventory")) {
            entry.put("petInventory", new JSONObject());
        }

        JSONObject inventory = entry.getJSONObject("petInventory");

        int currentQuantity = inventory.has(itemId)
                ? inventory.getInt(itemId) : 0;

        if (currentQuantity < 0) {
            throw new IllegalStateException(
                    "The saved item quantity is invalid.");
        }

        if (currentQuantity == Integer.MAX_VALUE) {
            throw new IllegalStateException(
                    "You cannot carry any more of this item.");
        }

        int newBalance = currentBalance - price;

        inventory.put(itemId, currentQuantity + 1);
        entry.put("coinBalance", newBalance);

        save(next);

        return newBalance;
    }

    @Override
    public synchronized int getPetItemQuantity(
            String username, String itemId) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("A username is required.");
        }

        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("An item ID is required.");
        }

        JSONObject inventory =
                account(username).optJSONObject("petInventory");

        if (inventory == null || !inventory.has(itemId)) {
            return 0;
        }

        int quantity = inventory.getInt(itemId);

        if (quantity < 0) {
            throw new IllegalStateException(
                    "The saved item quantity is invalid.");
        }

        return quantity;
    }

    public synchronized Pet findPetByOwnerUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("A username is required.");
        }

        JSONObject petJson = account(username).optJSONObject("pet");

        if (petJson == null) {
            return null;
        }

        return PetJsonMapper.fromJson(petJson);
    }

    public synchronized void savePet(Pet pet) {
        Objects.requireNonNull(pet, "Pet is required.");

        JSONObject next = copy();

        account(next, pet.getOwnerUsername())
                .put("pet", PetJsonMapper.toJson(pet));

        save(next);
    }

    public synchronized int savePetAndConsumeItem(
            Pet updatedPet, String itemId) {

        Objects.requireNonNull(updatedPet, "Pet is required.");

        String username = updatedPet.getOwnerUsername();

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("A username is required.");
        }

        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("An item ID is required.");
        }

        if (findPetByOwnerUsername(username) == null) {
            throw new IllegalStateException("Please adopt a pet first.");
        }

        int quantity = getPetItemQuantity(username, itemId);

        if (quantity == 0) {
            throw new IllegalStateException("You do not own this item.");
        }

        JSONObject next = copy();
        JSONObject entry = account(next, username);
        JSONObject inventory = entry.getJSONObject("petInventory");

        int remainingQuantity = quantity - 1;

        if (remainingQuantity == 0) {
            inventory.remove(itemId);
        } else {
            inventory.put(itemId, remainingQuantity);
        }

        entry.put("pet", PetJsonMapper.toJson(updatedPet));

        save(next);

        return remainingQuantity;
    }

    public synchronized void migratePets(List<Pet> pets) {
        Objects.requireNonNull(pets, "Pets are required.");

        JSONObject next = copy();
        boolean changed = false;

        for (Pet pet : pets) {
            Objects.requireNonNull(pet, "Pet is required.");

            JSONObject entry = account(next, pet.getOwnerUsername());

            if (!entry.has("pet")) {
                entry.put("pet", PetJsonMapper.toJson(pet));
                changed = true;
            }
        }

        if (changed) {
            save(next);
        }
    }

    public synchronized void initializePetTimestamps(Instant now) {
        Objects.requireNonNull(now, "Current time is required.");

        JSONObject next = copy();
        boolean changed = false;

        for (String username : next.keySet()) {
            JSONObject entry = next.getJSONObject(username);
            JSONObject petJson = entry.optJSONObject("pet");

            if (petJson != null && !petJson.has("lastUpdated")) {
                petJson.put("lastUpdated", now.toString());
                changed = true;
            }
        }

        if (changed) {
            save(next);
        }
    }
    public synchronized Pet getUpdatedPet(
            String username, Instant now) {

        Objects.requireNonNull(now, "Current time is required.");

        Pet pet = findPetByOwnerUsername(username);

        if (pet == null) {
            return null;
        }

        if (pet.updateStats(now)) {
            savePet(pet);
        }

        return pet;
    }

    public synchronized void updateCoinBalance(String username, int expectedBalance, int newBalance)
            throws IOException {
        if (expectedBalance < 0 || newBalance < 0) {
            throw new IllegalArgumentException("Coin balance cannot be negative.");
        }
        if (getCoinBalance(username) != expectedBalance) {
            throw new IllegalStateException("Your coin balance changed. Please try again.");
        }
        JSONObject next = copy();
        account(next, username).put("coinBalance", newBalance);
        commit(next);
    }
}
