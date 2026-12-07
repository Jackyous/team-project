package interface_adapter.load_categories;

import use_case.load_categories.LoadCategoriesInputBoundary;

/** Starts loading the signed-in user's budget categories. */
public class LoadCategoriesController {
  private final LoadCategoriesInputBoundary interactor;

  public LoadCategoriesController(LoadCategoriesInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute() {
    interactor.execute();
  }
}
