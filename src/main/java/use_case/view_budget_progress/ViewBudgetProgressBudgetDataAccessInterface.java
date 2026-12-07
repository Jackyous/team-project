package use_case.view_budget_progress;

import entity.BudgetCategory;
import java.math.BigDecimal;
import java.util.List;

/** Defines the data operations required for view budget progress budget. */
public interface ViewBudgetProgressBudgetDataAccessInterface {
  /** Returns this user's recurring daily limit, or null if unset. */
  BigDecimal getDailyLimit(String username);

  BigDecimal getDailyLimit(String username, java.time.LocalDate date);

  /** Returns the user's budget categories in the order they were set; empty if none. */
  default List<BudgetCategory> getCategories(String username) {
    return List.of();
  }
}
