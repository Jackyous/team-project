package use_case.load_categories;

public interface LoadCategoriesOutputBoundary {
    void prepareSuccessView(LoadCategoriesOutputData outputData);

    void prepareFailView(String error);
}