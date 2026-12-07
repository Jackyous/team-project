package use_case.load_categories;

/** Presents loaded categories or a category-loading error. */
public interface LoadCategoriesOutputBoundary {
  void prepareSuccessView(LoadCategoriesOutputData outputData);

  void prepareFailView(String error);
}
