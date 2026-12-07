package data_access;

import entity.Budget;
import entity.BudgetCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileBudgetCategoriesTest {
    @TempDir Path directory;
    private final LocalDate today = LocalDate.of(2026, 12, 6);

    private FileBudgetDataAccessObject open() {
        return new FileBudgetDataAccessObject(directory.resolve("budgets.json").toString());
    }

    private static BudgetCategory category(String name, String amount) {
        return new BudgetCategory(name, new BigDecimal(amount));
    }

    private static Budget budget(String limit, BudgetCategory... categories) {
        return new Budget(new BigDecimal(limit), List.of(categories));
    }

    @Test
    void categoriesSurviveReopeningTheFileInOrder() {
        open().saveBudgetEffectiveOn("paul",
                budget("50", category("Food", "30"), category("Fun", "20")), today);

        List<BudgetCategory> loaded = open().getCategories("paul");
        assertEquals(2, loaded.size());
        assertEquals("Food", loaded.get(0).getName());
        assertEquals(0, new BigDecimal("30").compareTo(loaded.get(0).getAllocation()));
        assertEquals("Fun", loaded.get(1).getName());
    }

    @Test
    void categoriesChangeNowButTheLimitWaitsForItsDate() {
        FileBudgetDataAccessObject store = open();
        store.saveBudgetEffectiveOn("paul", budget("50", category("Food", "30")), today);
        store.saveBudgetEffectiveOn("paul",
                budget("100", category("Food", "60"), category("Fun", "40")), today.plusDays(1));

        assertEquals(2, store.getCategories("paul").size());
        assertEquals(0, new BigDecimal("50").compareTo(store.getDailyLimit("paul", today)));
        assertEquals(0, new BigDecimal("100").compareTo(store.getDailyLimit("paul", today.plusDays(1))));
    }

    @Test
    void savingWithoutCategoriesClearsThem() {
        FileBudgetDataAccessObject store = open();
        store.saveBudgetEffectiveOn("paul", budget("50", category("Food", "30")), today);
        store.saveBudgetEffectiveOn("paul", budget("50"), today.plusDays(1));

        assertTrue(open().getCategories("paul").isEmpty());
    }

    @Test
    void oldFilesWithoutCategoriesReadAsEmpty() throws IOException {
        Files.writeString(directory.resolve("budgets.json"),
                "{\"paul\":{\"dailyLimit\":\"50\"}}");

        assertTrue(open().getCategories("paul").isEmpty());
    }
}