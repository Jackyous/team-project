package usecase.viewbudgetprogress;

import java.math.BigDecimal;

/** Defines the data operations required for view budget progress budget. */
public interface ViewBudgetProgressBudgetDataAccessInterface {
  /** Returns this user's recurring daily limit, or null if unset. */
  BigDecimal getDailyLimit(String username);

  BigDecimal getDailyLimit(String username, java.time.LocalDate date);
}
