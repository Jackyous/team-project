package use_case.view_budget_progress;

import java.math.BigDecimal;

/** One budget category's allocation and how much of it was spent today. */
public class CategorySpending {
  private final String name;
  private final BigDecimal allocation;
  private final BigDecimal spent;

  /** Creates a category summary with its allocation and spending. */
  public CategorySpending(String name, BigDecimal allocation, BigDecimal spent) {
    this.name = name;
    this.allocation = allocation;
    this.spent = spent;
  }

  public String getName() {
    return name;
  }

  public BigDecimal getAllocation() {
    return allocation;
  }

  public BigDecimal getSpent() {
    return spent;
  }
}
